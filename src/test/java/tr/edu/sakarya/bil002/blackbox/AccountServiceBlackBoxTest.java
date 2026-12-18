package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: beklenen değerlerin tamamı docs/GEREKSINIMLER.md belgesinden alınmıştır.
 * DisplayName biçimi: "Test ID | giriş | beklenen | kural".
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    private static final double TOLERANS = 0.001;

    @Autowired
    private AccountService accountService;

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Kara Kutu", tur, bakiye).getAccountNumber();
    }

    private String dondurulmusHesap(double bakiye) {
        String no = hesapAc("STANDARD", bakiye);
        accountService.freezeAccount(no);
        return no;
    }

    private String kapaliHesap() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        return no;
    }

    private void bakiyeDogrula(double beklenen, String no) {
        assertEquals(beklenen, accountService.getAccount(no).getBalance(), TOLERANS);
    }

    private void durumDogrula(AccountStatus beklenen, String no) {
        assertEquals(beklenen, accountService.getAccount(no).getStatus());
    }

    private void failedKaydiDogrula(String no, TransactionType tip, double tutar, double bakiye) {
        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size(), "Reddedilen deneme için bir FAILED kaydı bekleniyordu");
        assertEquals(tip, gecmis.get(0).getType());
        assertEquals(TransactionStatus.FAILED, gecmis.get(0).getStatus());
        assertEquals(tutar, gecmis.get(0).getAmount(), TOLERANS);
        assertEquals(bakiye, gecmis.get(0).getBalanceAfter(), TOLERANS);
    }

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    @DisplayName("EP-01 | Yatırma: 500 TL, ACTIVE hesap (1.000 TL) | Bakiye 1.500 TL | R-2.5")
    void deposit_gecerliMiktar_basarili() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.deposit(no, 500.0);
        bakiyeDogrula(1500.0, no);
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-02 | Yatırma: 0 TL | Reddedilir | R-2.2")
    void deposit_sifirMiktar_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.0));
    }

    @Test
    @DisplayName("EP-03 | Yatırma: -100 TL | Reddedilir, bakiye aynı | R-2.2, G-4")
    void deposit_negatifMiktar_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, -100.0));
        bakiyeDogrula(1000.0, no);
    }

    @Test
    @DisplayName("EP-04 | Yatırma: FROZEN hesap | Reddedilir, bakiye aynı | R-2.3")
    void deposit_dondurulmusHesap_reddedilmeli() {
        String no = dondurulmusHesap(250.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 100.0));
        bakiyeDogrula(250.0, no);
    }

    @Test
    @DisplayName("EP-05 | Yatırma: CLOSED hesap | Reddedilir | R-2.3")
    void deposit_kapaliHesap_reddedilmeli() {
        String no = kapaliHesap();
        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 100.0));
        bakiyeDogrula(0.0, no);
    }

    @Test
    @DisplayName("EP-06 | Yatırma: olmayan hesap | Hesap bulunamadı | R-2.1")
    void deposit_olmayanHesap_reddedilmeli() {
        assertThrows(AccountNotFoundException.class, () -> accountService.deposit("0000000000", 100.0));
    }

    @Test
    @DisplayName("EP-07 | Açılış: STANDARD, 100 TL | ACTIVE hesap, 10 haneli numara | R-1.5, R-1.6")
    void createAccount_gecerliStandart_aktifHesapOlusur() {
        Account hesap = accountService.createAccount("Ayşe Yılmaz", "STANDARD", 100.0);
        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
        assertEquals(100.0, hesap.getBalance(), TOLERANS);
        assertTrue(hesap.getAccountNumber().matches("[1-9][0-9]{9}"));
    }

    @Test
    @DisplayName("EP-08 | Açılış: ad null, boş, yalnızca boşluk | Üçü de reddedilir | R-1.1")
    void createAccount_gecersizAd_reddedilmeli() {
        for (String ad : new String[] {null, "", "   "}) {
            assertThrows(IllegalArgumentException.class,
                    () -> accountService.createAccount(ad, "STANDARD", 100.0));
        }
    }

    @Test
    @DisplayName("EP-09 | Açılış: tür GOLD, standard, null | Üçü de reddedilir | R-1.2")
    void createAccount_gecersizTur_reddedilmeli() {
        for (String tur : new String[] {"GOLD", "standard", null}) {
            assertThrows(IllegalArgumentException.class,
                    () -> accountService.createAccount("Ali", tur, 100.0));
        }
    }

    @Test
    @DisplayName("EP-10 | Açılış: başlangıç bakiyesi null | Bakiye 0 | R-1.3")
    void createAccount_bakiyeNull_sifirKabulEdilir() {
        assertEquals(0.0, accountService.createAccount("Ali", "PREMIUM", null).getBalance(), TOLERANS);
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-11 | Açılış: başlangıç bakiyesi -500 TL | Reddedilir | R-1.4")
    void createAccount_negatifBakiye_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", "STANDARD", -500.0));
    }

    @Test
    @DisplayName("EP-12 | Çekim: 200 TL, bakiye 1.000 TL | Bakiye 800 TL | R-3.6")
    void withdraw_gecerliMiktar_basarili() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 200.0);
        bakiyeDogrula(800.0, no);
    }

    @Test
    @DisplayName("EP-13 | Çekim: 0 ve -50 TL | İkisi de reddedilir | R-3.2")
    void withdraw_sifirVeNegatif_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, 0.0));
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, -50.0));
        bakiyeDogrula(1000.0, no);
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-14 | Çekim: FROZEN hesap | Reddedilir | R-3.3")
    void withdraw_dondurulmusHesap_reddedilmeli() {
        String no = dondurulmusHesap(1000.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.withdraw(no, 100.0));
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-15 | Çekim: CLOSED hesap | Hesap durumu hatası | R-3.3")
    void withdraw_kapaliHesap_durumHatasiVermeli() {
        String no = kapaliHesap();
        assertThrows(InvalidAccountStateException.class, () -> accountService.withdraw(no, 100.0));
    }

    @Test
    @DisplayName("EP-16 | Çekim: olmayan hesap | Hesap bulunamadı | R-3.1")
    void withdraw_olmayanHesap_reddedilmeli() {
        assertThrows(AccountNotFoundException.class, () -> accountService.withdraw("0000000000", 10.0));
    }

    @Test
    @DisplayName("EP-17 | Geçmiş: 2 başarılı işlem | En yeni ilk sırada, SUCCESS | R-2.6, R-3.7, R-9.3")
    void gecmis_basariliIslemler_azalanSirada() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.deposit(no, 500.0);
        accountService.withdraw(no, 200.0);
        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(2, gecmis.size());
        assertEquals(TransactionType.WITHDRAWAL, gecmis.get(0).getType());
        assertEquals(TransactionStatus.SUCCESS, gecmis.get(0).getStatus());
        assertEquals(1300.0, gecmis.get(0).getBalanceAfter(), TOLERANS);
        assertEquals(TransactionType.DEPOSIT, gecmis.get(1).getType());
    }

    @Test
    @DisplayName("EP-18 | Geçmiş: yeni açılmış hesap | Boş liste | R-1.7, R-9.4")
    void gecmis_yeniHesap_bosListe() {
        assertTrue(accountService.getTransactionHistory(hesapAc("STANDARD", 1000.0)).isEmpty());
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-19 | Geçmiş: reddedilen yatırma | DEPOSIT/FAILED kaydı oluşur | R-2.7")
    void gecmis_reddedilenYatirma_failedKaydiOlusur() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 20000.0));
        failedKaydiDogrula(no, TransactionType.DEPOSIT, 20000.0, 1000.0);
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-20 | Geçmiş: reddedilen çekim | WITHDRAWAL/FAILED kaydı oluşur | R-3.8")
    void gecmis_reddedilenCekim_failedKaydiOlusur() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 1500.0));
        failedKaydiDogrula(no, TransactionType.WITHDRAWAL, 1500.0, 1000.0);
    }

    @Test
    @DisplayName("EP-21 | Faiz: STANDARD 12.000 TL | Faiz 30,00, bakiye 12.030 TL | R-8.2, R-8.4")
    void faiz_standart12000_30TL() {
        String no = hesapAc("STANDARD", 12000.0);
        accountService.calculateInterest(no);
        bakiyeDogrula(12030.0, no);
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-22 | Faiz: STANDARD 1.000 TL | Faiz 2,50, bakiye 1.002,50 TL | R-8.3")
    void faiz_standart1000_ikiBucukTL() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.calculateInterest(no);
        bakiyeDogrula(1002.50, no);
    }

    @Tag("hata")
    @Test
    @DisplayName("EP-23 | Faiz: PREMIUM 2.500,50 TL | Faiz 10,42, bakiye 2.510,92 TL | R-8.3")
    void faiz_premiumKurusluBakiye_kurusaYuvarlanir() {
        String no = hesapAc("PREMIUM", 2500.50);
        accountService.calculateInterest(no);
        bakiyeDogrula(2510.92, no);
    }

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Tag("hata")
    @Test
    @DisplayName("BVA-01 | Yatırma alt sınırı (0): 0,00 TL | Reddedilir, SUCCESS kaydı oluşmaz | R-2.2")
    void deposit_sifirTL_sinirDegeri() {
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.0));
        assertTrue(accountService.getTransactionHistory(no).stream()
                .noneMatch(t -> t.getStatus() == TransactionStatus.SUCCESS));
    }

    @Test
    @DisplayName("BVA-02 | Yatırma alt sınırı (0): 0,01 TL | Kabul, bakiye 100,01 TL | R-2.2")
    void deposit_birKurus_minimumGecerli() {
        String no = hesapAc("STANDARD", 100.0);
        accountService.deposit(no, 0.01);
        bakiyeDogrula(100.01, no);
    }

    @Test
    @DisplayName("BVA-03 | Yatırma alt sınırı (0): -0,01 TL | Reddedilir | R-2.2")
    void deposit_eksiBirKurus_reddedilmeli() {
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, -0.01));
        bakiyeDogrula(100.0, no);
    }

    @Test
    @DisplayName("BVA-04 | STANDARD yatırma limiti (10.000): 10.000,00 TL | Kabul | R-2.4")
    void deposit_standartMaksimum_10000TL() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.deposit(no, 10000.0);
        bakiyeDogrula(10000.0, no);
    }

    @Test
    @DisplayName("BVA-05 | STANDARD yatırma limiti (10.000): 10.000,01 ve 10.001 TL | Reddedilir | R-2.4")
    void deposit_standartMaksimumuAsan_10001TL() {
        String no = hesapAc("STANDARD", 0.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 10000.01));
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 10001.0));
        bakiyeDogrula(0.0, no);
    }

    @Test
    @DisplayName("BVA-06 | PREMIUM yatırma limiti (50.000): 50.000,00 TL | Kabul | R-2.4")
    void deposit_premiumMaksimum_50000TL() {
        String no = hesapAc("PREMIUM", 0.0);
        accountService.deposit(no, 50000.0);
        bakiyeDogrula(50000.0, no);
    }

    @Test
    @DisplayName("BVA-07 | PREMIUM yatırma limiti (50.000): 50.000,01 TL | Reddedilir | R-2.4")
    void deposit_premiumMaksimumuAsan_reddedilmeli() {
        String no = hesapAc("PREMIUM", 0.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 50000.01));
        bakiyeDogrula(0.0, no);
    }

    @Tag("hata")
    @Test
    @DisplayName("BVA-08 | Bakiye sınırı (1.000): 1.000,00 TL çekim | Kabul, bakiye 0 | R-3.4")
    void withdraw_tamBakiye_cekilebilmeli() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 1000.0);
        bakiyeDogrula(0.0, no);
    }

    @Test
    @DisplayName("BVA-09 | Bakiye sınırı (1.000): 1.000,01 TL çekim | Reddedilir | R-3.4")
    void withdraw_bakiyedenFazla_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 1000.01));
        bakiyeDogrula(1000.0, no);
    }

    @Test
    @DisplayName("BVA-10 | Bakiye sınırı (1.000): 999,99 TL çekim | Kabul, bakiye 0,01 TL | R-3.4")
    void withdraw_bakiyeninBirKurusAlti_basarili() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 999.99);
        bakiyeDogrula(0.01, no);
    }

    @Test
    @DisplayName("BVA-11 | STANDARD günlük limit (5.000): 5.000,00 TL | Kabul | R-3.5")
    void withdraw_standartGunlukLimitTam_basarili() {
        String no = hesapAc("STANDARD", 8000.0);
        accountService.withdraw(no, 5000.0);
        bakiyeDogrula(3000.0, no);
    }

    @Test
    @DisplayName("BVA-12 | STANDARD günlük limit (5.000): 5.000,01 TL | Reddedilir | R-3.5")
    void withdraw_standartGunlukLimitUstu_reddedilmeli() {
        String no = hesapAc("STANDARD", 8000.0);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 5000.01));
        bakiyeDogrula(8000.0, no);
    }

    @Test
    @DisplayName("BVA-13 | STANDARD günlük limit: 3.000 + 2.000 + 0,01 TL | İlk ikisi kabul, üçüncü ret | R-3.5")
    void withdraw_standartParcaliCekim_toplamLimiteUyar() {
        String no = hesapAc("STANDARD", 8000.0);
        accountService.withdraw(no, 3000.0);
        accountService.withdraw(no, 2000.0);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 0.01));
        bakiyeDogrula(3000.0, no);
    }

    @Test
    @DisplayName("BVA-14 | PREMIUM günlük limit (20.000): 19.999,99 TL | Kabul | R-3.5")
    void withdraw_premiumGunlukLimitAlti_basarili() {
        String no = hesapAc("PREMIUM", 30000.0);
        accountService.withdraw(no, 19999.99);
        bakiyeDogrula(10000.01, no);
    }

    @Tag("hata")
    @Test
    @DisplayName("BVA-15 | PREMIUM günlük limit (20.000): 20.000,00 TL | Kabul | Bölüm 3, R-3.5")
    void withdraw_premiumGunlukLimitTam_kabulEdilmeli() {
        String no = hesapAc("PREMIUM", 30000.0);
        accountService.withdraw(no, 20000.0);
        bakiyeDogrula(10000.0, no);
    }

    @Test
    @DisplayName("BVA-16 | PREMIUM günlük limit (20.000): 20.000,01 TL | Reddedilir | R-3.5")
    void withdraw_premiumGunlukLimitUstu_reddedilmeli() {
        String no = hesapAc("PREMIUM", 30000.0);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 20000.01));
        bakiyeDogrula(30000.0, no);
    }

    @Test
    @DisplayName("BVA-17 | Başlangıç bakiyesi alt sınırı (0): 0,00 TL | Kabul | R-1.4")
    void createAccount_sifirBakiye_kabulEdilir() {
        assertEquals(0.0, accountService.createAccount("Ali", "STANDARD", 0.0).getBalance(), TOLERANS);
    }

    @Tag("hata")
    @Test
    @DisplayName("BVA-18 | Başlangıç bakiyesi alt sınırı (0): -0,01 TL | Reddedilir | R-1.4")
    void createAccount_eksiBirKurus_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", "STANDARD", -0.01));
    }

    // ============ DURUM GEÇİŞ TESTLERİ (tablonun kalanı: DurumGecisBlackBoxTest) ============

    @Test
    @DisplayName("ST-01 | ACTIVE + freezeAccount | FROZEN, bakiye korunur | R-5.2")
    void hesap_aktiftenDonduruldu() {
        String no = hesapAc("STANDARD", 750.0);
        accountService.freezeAccount(no);
        durumDogrula(AccountStatus.FROZEN, no);
        bakiyeDogrula(750.0, no);
    }

    @Test
    @DisplayName("ST-06 | FROZEN + unfreezeAccount | ACTIVE, bakiye korunur | R-6.2")
    void hesap_donduruldutanAktife() {
        String no = dondurulmusHesap(750.0);
        accountService.unfreezeAccount(no);
        durumDogrula(AccountStatus.ACTIVE, no);
        bakiyeDogrula(750.0, no);
    }

    @Test
    @DisplayName("ST-03 | ACTIVE + closeAccount (bakiye = 0) | CLOSED | R-7.3")
    void hesap_aktiftenKapali() {
        durumDogrula(AccountStatus.CLOSED, kapaliHesap());
    }

    @Test
    @DisplayName("ST-10 | CLOSED + unfreezeAccount | Reddedilir, CLOSED kalır | R-6.1, R-7.4")
    void hesap_kapaliHesapYenidenAcilamaz() {
        String no = kapaliHesap();
        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no));
        durumDogrula(AccountStatus.CLOSED, no);
    }

    @Test
    @DisplayName("ST-07 | FROZEN + closeAccount (bakiye = 0) | CLOSED | R-7.1")
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        String no = dondurulmusHesap(0.0);
        accountService.closeAccount(no);
        durumDogrula(AccountStatus.CLOSED, no);
    }

    // ============ KARAR TABLOSU — Transfer (tablonun kalanı: KararTablosuBlackBoxTest) ============

    @Test
    @DisplayName("KT-01 | İkisi ACTIVE, farklı hesap, bakiye yeterli | Başarılı, 2 kayıt | R-4.6, R-4.7")
    void transfer_ikisiDeAktif_basarili() {
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("PREMIUM", 200.0);
        accountService.transfer(kaynak, hedef, 300.0);
        bakiyeDogrula(700.0, kaynak);
        bakiyeDogrula(500.0, hedef);
        for (String no : List.of(kaynak, hedef)) {
            List<Transaction> gecmis = accountService.getTransactionHistory(no);
            assertEquals(1, gecmis.size());
            assertEquals(TransactionType.TRANSFER, gecmis.get(0).getType());
            assertEquals(TransactionStatus.SUCCESS, gecmis.get(0).getStatus());
        }
    }

    @Test
    @DisplayName("KT-02 | Kaynak FROZEN, hedef ACTIVE | Reddedilir | R-4.3")
    void transfer_kaynakDondurulmus_reddedilmeli() {
        String kaynak = dondurulmusHesap(1000.0);
        String hedef = hesapAc("STANDARD", 0.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 100.0));
        bakiyeDogrula(1000.0, kaynak);
        bakiyeDogrula(0.0, hedef);
    }

    @Tag("hata")
    @Test
    @DisplayName("KT-04 | Kaynak ACTIVE, hedef FROZEN | Reddedilir | R-4.3")
    void transfer_hedefDondurulmus_reddedilmeli() {
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = dondurulmusHesap(0.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 100.0));
    }

    @Tag("hata")
    @Test
    @DisplayName("KT-06 | Kaynak = hedef, ACTIVE, bakiye yeterli | Reddedilir | R-4.4")
    void transfer_ayniHesap_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(no, no, 100.0));
    }
}
