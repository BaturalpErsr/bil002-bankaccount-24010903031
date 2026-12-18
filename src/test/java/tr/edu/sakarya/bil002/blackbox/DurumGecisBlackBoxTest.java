package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * GEREKSINIMLER.md §4.2 durum geçiş tablosunun kalan satırları ve §4.3 (duruma göre izinler).
 */
@SpringBootTest
class DurumGecisBlackBoxTest {

    @Autowired
    private AccountService accountService;

    private String aktif(double bakiye) {
        return accountService.createAccount("Durum Testi", "STANDARD", bakiye).getAccountNumber();
    }

    private String dondurulmus(double bakiye) {
        String no = aktif(bakiye);
        accountService.freezeAccount(no);
        return no;
    }

    private String kapali() {
        String no = aktif(0.0);
        accountService.closeAccount(no);
        return no;
    }

    private void reddedilirVeDurumKalir(Executable olay, String no, AccountStatus durum) {
        assertThrows(InvalidAccountStateException.class, olay);
        assertEquals(durum, accountService.getAccount(no).getStatus());
    }

    @Test
    @DisplayName("ST-02 | ACTIVE + unfreezeAccount | Reddedilir, ACTIVE kalır | R-6.1")
    void aktif_dondurmaKaldirma_reddedilir() {
        String no = aktif(100.0);
        reddedilirVeDurumKalir(() -> accountService.unfreezeAccount(no), no, AccountStatus.ACTIVE);
    }

    @Tag("hata")
    @Test
    @DisplayName("ST-04 | ACTIVE + closeAccount (bakiye = 100) | Reddedilir, ACTIVE kalır | R-7.2")
    void aktif_bakiyeliKapatma_reddedilir() {
        String no = aktif(100.0);
        reddedilirVeDurumKalir(() -> accountService.closeAccount(no), no, AccountStatus.ACTIVE);
    }

    @Tag("hata")
    @Test
    @DisplayName("ST-05 | FROZEN + freezeAccount | Reddedilir, FROZEN kalır | R-5.1")
    void dondurulmus_tekrarDondurma_reddedilir() {
        String no = dondurulmus(100.0);
        reddedilirVeDurumKalir(() -> accountService.freezeAccount(no), no, AccountStatus.FROZEN);
    }

    @Tag("hata")
    @Test
    @DisplayName("ST-08 | FROZEN + closeAccount (bakiye = 100) | Reddedilir, FROZEN kalır | R-7.2")
    void dondurulmus_bakiyeliKapatma_reddedilir() {
        String no = dondurulmus(100.0);
        reddedilirVeDurumKalir(() -> accountService.closeAccount(no), no, AccountStatus.FROZEN);
    }

    @Test
    @DisplayName("ST-09 | CLOSED + freezeAccount | Reddedilir, CLOSED kalır | R-5.1")
    void kapali_dondurma_reddedilir() {
        String no = kapali();
        reddedilirVeDurumKalir(() -> accountService.freezeAccount(no), no, AccountStatus.CLOSED);
    }

    @Test
    @DisplayName("ST-11 | CLOSED + closeAccount | Reddedilir, CLOSED kalır | R-7.1")
    void kapali_tekrarKapatma_reddedilir() {
        String no = kapali();
        reddedilirVeDurumKalir(() -> accountService.closeAccount(no), no, AccountStatus.CLOSED);
    }

    @Test
    @DisplayName("ST-12 | FROZEN ve CLOSED + calculateInterest | Reddedilir, durum aynı | R-8.1")
    void aktifOlmayan_faiz_reddedilir() {
        String donuk = dondurulmus(1200.0);
        reddedilirVeDurumKalir(() -> accountService.calculateInterest(donuk), donuk, AccountStatus.FROZEN);
        assertEquals(1200.0, accountService.getAccount(donuk).getBalance(), 0.001);
        String kapali = kapali();
        reddedilirVeDurumKalir(() -> accountService.calculateInterest(kapali), kapali, AccountStatus.CLOSED);
    }

    @Test
    @DisplayName("ST-13 | FROZEN ve CLOSED + işlem geçmişi sorgulama | İzin verilir | R-9.4")
    void aktifOlmayan_gecmisSorgulama_izinVerilir() {
        assertEquals(0, accountService.getTransactionHistory(dondurulmus(10.0)).size());
        assertEquals(0, accountService.getTransactionHistory(kapali()).size());
    }
}
