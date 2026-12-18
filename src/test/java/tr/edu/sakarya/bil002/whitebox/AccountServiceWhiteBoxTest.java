package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.AccountRepository;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Beyaz kutu testleri: AccountService ve TransactionService kaynak koduna bakılarak dal kapsama hedeflenir.
 * DisplayName biçimi: "Test ID | metot | dal (koşul) | beklenen | kural".
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    private static final double TOLERANS = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Beyaz Kutu", tur, bakiye).getAccountNumber();
    }

    private double bakiye(String no) {
        return accountService.getAccount(no).getBalance();
    }

    private void cekimKaydiEkle(String no, double tutar, TransactionStatus durum, LocalDateTime zaman) {
        Transaction kayit = new Transaction(no, TransactionType.WITHDRAWAL, tutar, 0.0, "Test verisi", durum);
        kayit.setTimestamp(zaman);
        transactionRepository.save(kayit);
    }

    @Test
    @DisplayName("WB-01 | calculateInterest | PREMIUM değil → oran 3 | 12.000 TL için 30,00 | R-8.2")
    void calculateInterest_standartHesap_dogruFaiz() {
        String no = hesapAc("STANDARD", 12000.0);
        assertEquals(12030.0, accountService.calculateInterest(no).getBalance(), TOLERANS);
        Transaction kayit = accountService.getTransactionHistory(no).get(0);
        assertEquals(TransactionType.INTEREST, kayit.getType());
        assertEquals(30.0, kayit.getAmount(), TOLERANS);
    }

    @Test
    @DisplayName("WB-02 | calculateInterest | PREMIUM → oran 5 | 2.400 TL için 10,00 | R-8.2")
    void calculateInterest_premiumHesap_dogruFaiz() {
        String no = hesapAc("PREMIUM", 2400.0);
        assertEquals(2410.0, accountService.calculateInterest(no).getBalance(), TOLERANS);
    }

    @Tag("hata")
    @Test
    @DisplayName("WB-03 | calculateInterest | longValue() ve tam sayı bölmesi | PREMIUM 1.000 TL için 4,17 | R-8.3")
    void calculateInterest_tamSayiBolmesi_kurusKaybi() {
        String no = hesapAc("PREMIUM", 1000.0);
        assertEquals(1004.17, accountService.calculateInterest(no).getBalance(), TOLERANS);
    }

    @Test
    @DisplayName("WB-04 | calculateInterest | requireActive: ACTIVE değil | İstisna | R-8.1")
    void calculateInterest_dondurulmusHesap_reddedilir() {
        String no = hesapAc("STANDARD", 1200.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.calculateInterest(no));
    }

    @Test
    @DisplayName("WB-05 | checkDailyWithdrawalLimit | STANDARD: total > 5.000 doğru ve yanlış | Kabul, sonra ret | R-3.5")
    void withdraw_gunlukLimitKontrol_standart() {
        String no = hesapAc("STANDARD", 9000.0);
        accountService.withdraw(no, 5000.0);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 1.0));
        assertEquals(4000.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-06 | checkDailyWithdrawalLimit | PREMIUM: total >= 20.000 doğru ve yanlış | Kabul, sonra ret | R-3.5")
    void withdraw_gunlukLimitKontrol_premium() {
        String no = hesapAc("PREMIUM", 30000.0);
        accountService.withdraw(no, 15000.0);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 6000.0));
        assertEquals(15000.0, bakiye(no), TOLERANS);
    }

    @Tag("hata")
    @Test
    @DisplayName("WB-07 | getDailyWithdrawalTotal | Tarih filtresi yok | Dünkü çekim bugünkü limiti etkilemez | Bölüm 3, R-3.5")
    void withdraw_dunkuCekim_bugunkuLimitiEtkilememeli() {
        String no = hesapAc("STANDARD", 9000.0);
        cekimKaydiEkle(no, 5000.0, TransactionStatus.SUCCESS, LocalDate.now().minusDays(1).atTime(12, 0));
        assertEquals(0.0, transactionService.getDailyWithdrawalTotal(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-08 | getDailyWithdrawalTotal | Durum filtresi | FAILED kayıt toplama girmez | Bölüm 3")
    void gunlukToplam_failedKayit_dahilEdilmez() {
        String no = hesapAc("STANDARD", 9000.0);
        cekimKaydiEkle(no, 4000.0, TransactionStatus.FAILED, LocalDateTime.now());
        cekimKaydiEkle(no, 100.0, TransactionStatus.SUCCESS, LocalDateTime.now());
        assertEquals(100.0, transactionService.getDailyWithdrawalTotal(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-09 | createAccount | ownerName: null / boşluk / geçerli | Ret, ret, kırpılmış ad | R-1.1")
    void createAccount_adDallari() {
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(null, "STANDARD", 0.0));
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("  ", "STANDARD", 0.0));
        assertEquals("Ali", accountService.createAccount(" Ali ", "STANDARD", 0.0).getOwnerName());
    }

    @Test
    @DisplayName("WB-10 | createAccount | accountType: STANDARD / PREMIUM / diğer | Kabul, kabul, ret | R-1.2")
    void createAccount_turDallari() {
        assertEquals("STANDARD", accountService.createAccount("Ali", "STANDARD", 0.0).getAccountType());
        assertEquals("PREMIUM", accountService.createAccount("Ali", "PREMIUM", 0.0).getAccountType());
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("Ali", "VIP", 0.0));
    }

    @Test
    @DisplayName("WB-11 | createAccount | initialBalance null / dolu | 0 ve verilen değer | R-1.3")
    void createAccount_bakiyeDallari() {
        assertEquals(0.0, accountService.createAccount("Ali", "STANDARD", null).getBalance(), TOLERANS);
        assertEquals(5.0, accountService.createAccount("Ali", "STANDARD", 5.0).getBalance(), TOLERANS);
    }

    @Test
    @DisplayName("WB-12 | deposit, withdraw, transfer | amount == null | Üçü de ret | R-2.2, R-3.2, R-4.1")
    void nullTutar_reddedilir() {
        String no = hesapAc("STANDARD", 100.0);
        String diger = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, null));
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, null));
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(no, diger, null));
        assertEquals(100.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-13 | checkDepositLimit | STANDARD ve PREMIUM için limit aşımı | İkisi de ret | R-2.4")
    void deposit_limitDallari() {
        String standart = hesapAc("STANDARD", 0.0);
        String premium = hesapAc("PREMIUM", 0.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(standart, 10000.5));
        assertThrows(LimitExceededException.class, () -> accountService.deposit(premium, 50000.5));
        assertEquals(10000.5, accountService.deposit(premium, 10000.5).getBalance(), TOLERANS);
    }

    @Test
    @DisplayName("WB-14 | ensureSufficientBalance | amount > bakiye / amount < bakiye | Ret, kabul | R-3.4")
    void withdraw_bakiyeDallari() {
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 101.0));
        assertEquals(1.0, accountService.withdraw(no, 99.0).getBalance(), TOLERANS);
    }

    @Test
    @DisplayName("WB-15 | transfer | Kaynak ACTIVE değil / bakiye yetersiz / başarılı | Ret, ret, kabul | R-4.3, R-4.5")
    void transfer_dallari() {
        String kaynak = hesapAc("STANDARD", 100.0);
        String hedef = hesapAc("STANDARD", 0.0);
        assertThrows(InsufficientBalanceException.class, () -> accountService.transfer(kaynak, hedef, 100.5));
        accountService.freezeAccount(kaynak);
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 50.0));
        accountService.unfreezeAccount(kaynak);
        accountService.transfer(kaynak, hedef, 50.0);
        assertEquals(50.0, bakiye(hedef), TOLERANS);
    }

    @Test
    @DisplayName("WB-16 | freeze, unfreeze, close | CLOSED dalları | Üçü de ret | R-5.1, R-6.1, R-7.1")
    void kapaliHesap_durumDallari() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no));
        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no));
        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));
    }

    @Test
    @DisplayName("WB-17 | getAccount, findAccount, getAllAccounts | Var / yok dalları | Hesap, boş Optional, istisna | R-9.1")
    void hesapSorgulama_dallari() {
        String no = hesapAc("STANDARD", 10.0);
        assertTrue(accountService.findAccount(no).isPresent());
        assertTrue(accountService.findAccount("0000000000").isEmpty());
        assertThrows(AccountNotFoundException.class, () -> accountService.getTransactionHistory("0000000000"));
        assertTrue(accountService.getAllAccounts().stream().anyMatch(h -> no.equals(h.getAccountNumber())));
    }

    @Tag("hata")
    @Test
    @DisplayName("WB-18 | generateAccountNumber | Benzersizlik denetimi yok | Aynı numaralı ikinci kayıt engellenir | R-1.5")
    void hesapNumarasi_veritabaniTekrariEngellemeli() {
        Account ilk = accountService.createAccount("Ali", "STANDARD", 0.0);
        Account kopya = new Account(ilk.getAccountNumber(), "Veli", "STANDARD", 0.0);
        try {
            assertThrows(DataIntegrityViolationException.class, () -> accountRepository.saveAndFlush(kopya));
        } finally {
            if (kopya.getId() != null) {
                accountRepository.deleteById(kopya.getId());
            }
        }
    }

    @Tag("hata")
    @Test
    @DisplayName("WB-19 | deposit | Kilit / @Version yok | 100 eşzamanlı 10 TL yatırma sonrası 1.000 TL | R-2.5")
    void deposit_eszamanli_bakiyeTutarliOlmali() throws Exception {
        String no = hesapAc("STANDARD", 0.0);
        int basarili = eszamanliCalistir(100, () -> accountService.deposit(no, 10.0));
        assertEquals(basarili * 10.0, bakiye(no), TOLERANS, "Başarılı yatırma sayısı: " + basarili);
    }

    private int eszamanliCalistir(int adet, Callable<Account> islem) throws Exception {
        ExecutorService havuz = Executors.newFixedThreadPool(20);
        try {
            List<Callable<Account>> gorevler = new ArrayList<>();
            for (int i = 0; i < adet; i++) {
                gorevler.add(islem);
            }
            int basarili = 0;
            for (Future<Account> sonuc : havuz.invokeAll(gorevler)) {
                try {
                    sonuc.get();
                    basarili++;
                } catch (java.util.concurrent.ExecutionException e) {
                    // Reddedilen istek bakiyeyi etkilememelidir; yalnızca başarılı olanlar sayılır.
                }
            }
            return basarili;
        } finally {
            havuz.shutdown();
        }
    }
}
