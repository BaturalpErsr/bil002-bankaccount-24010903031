package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Transfer kuralları (R-4.x) ve limit kuralları (Bölüm 3) için karar tablosunun kalan sütunları.
 */
@SpringBootTest
class KararTablosuBlackBoxTest {

    @Autowired
    private AccountService accountService;

    private String aktif(String tur, double bakiye) {
        return accountService.createAccount("Karar Tablosu", tur, bakiye).getAccountNumber();
    }

    private String kapali() {
        String no = aktif("STANDARD", 0.0);
        accountService.closeAccount(no);
        return no;
    }

    private double bakiye(String no) {
        return accountService.getAccount(no).getBalance();
    }

    @Test
    @DisplayName("KT-03 | Kaynak CLOSED, hedef ACTIVE | Reddedilir | R-4.3")
    void transfer_kaynakKapali_reddedilir() {
        String kaynak = kapali();
        String hedef = aktif("STANDARD", 0.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 10.0));
        assertEquals(0.0, bakiye(hedef), 0.001);
    }

    @Tag("hata")
    @Test
    @DisplayName("KT-05 | Kaynak ACTIVE, hedef CLOSED | Reddedilir | R-4.3")
    void transfer_hedefKapali_reddedilir() {
        String kaynak = aktif("STANDARD", 1000.0);
        String hedef = kapali();
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 100.0));
    }

    @Test
    @DisplayName("KT-07 | İkisi ACTIVE, bakiye yetersiz (100 < 100,01) | Reddedilir, bakiyeler aynı | R-4.5, G-5")
    void transfer_yetersizBakiye_reddedilir() {
        String kaynak = aktif("STANDARD", 100.0);
        String hedef = aktif("STANDARD", 50.0);
        assertThrows(InsufficientBalanceException.class, () -> accountService.transfer(kaynak, hedef, 100.01));
        assertEquals(100.0, bakiye(kaynak), 0.001);
        assertEquals(50.0, bakiye(hedef), 0.001);
    }

    @Test
    @DisplayName("KT-08 | İkisi ACTIVE, tutar = kaynak bakiyesi | Başarılı, kaynak 0 | R-4.5")
    void transfer_tamBakiye_basarili() {
        String kaynak = aktif("STANDARD", 100.0);
        String hedef = aktif("STANDARD", 50.0);
        accountService.transfer(kaynak, hedef, 100.0);
        assertEquals(0.0, bakiye(kaynak), 0.001);
        assertEquals(150.0, bakiye(hedef), 0.001);
    }

    @Test
    @DisplayName("KT-09 | Kaynak veya hedef hesap yok | Hesap bulunamadı | R-4.2")
    void transfer_olmayanHesap_reddedilir() {
        String no = aktif("STANDARD", 100.0);
        assertThrows(AccountNotFoundException.class, () -> accountService.transfer("0000000000", no, 10.0));
        assertThrows(AccountNotFoundException.class, () -> accountService.transfer(no, "0000000000", 10.0));
        assertEquals(100.0, bakiye(no), 0.001);
    }

    @Test
    @DisplayName("KT-10 | Tutar 0 veya negatif | Reddedilir | R-4.1")
    void transfer_gecersizTutar_reddedilir() {
        String kaynak = aktif("STANDARD", 100.0);
        String hedef = aktif("STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(kaynak, hedef, 0.0));
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(kaynak, hedef, -1.0));
        assertEquals(100.0, bakiye(kaynak), 0.001);
    }

    @Test
    @DisplayName("KT-11 | Transfer 6.000 TL, ardından 5.000 TL çekim (STANDARD) | İkisi de başarılı | R-4.8")
    void transfer_gunlukCekimLimitineDahilDegil() {
        String kaynak = aktif("STANDARD", 12000.0);
        String hedef = aktif("STANDARD", 0.0);
        accountService.transfer(kaynak, hedef, 6000.0);
        accountService.withdraw(kaynak, 5000.0);
        assertEquals(1000.0, bakiye(kaynak), 0.001);
    }

    @Test
    @DisplayName("KT-12 | Yatırma 30.000 TL: STANDARD / PREMIUM | STANDARD ret, PREMIUM kabul | R-2.4")
    void yatirmaLimiti_hesapTurune_gore() {
        String standart = aktif("STANDARD", 0.0);
        String premium = aktif("PREMIUM", 0.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(standart, 30000.0));
        accountService.deposit(premium, 30000.0);
        assertEquals(0.0, bakiye(standart), 0.001);
        assertEquals(30000.0, bakiye(premium), 0.001);
    }

    @Test
    @DisplayName("KT-13 | Çekim 10.000 TL: STANDARD / PREMIUM | STANDARD ret, PREMIUM kabul | R-3.5")
    void cekimLimiti_hesapTurune_gore() {
        String standart = aktif("STANDARD", 15000.0);
        String premium = aktif("PREMIUM", 15000.0);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(standart, 10000.0));
        accountService.withdraw(premium, 10000.0);
        assertEquals(15000.0, bakiye(standart), 0.001);
        assertEquals(5000.0, bakiye(premium), 0.001);
    }
}
