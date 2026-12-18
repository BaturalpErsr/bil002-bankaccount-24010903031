package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Müşterilerin adlarıyla anıldığı senaryoların ortak adımları.
 * Cucumber her senaryo için bu sınıftan yeni bir nesne üretir; senaryolar birbirini etkilemez.
 */
public class HesapAdimlari {

    private static final double TOLERANS = 0.001;

    private static final Map<String, Class<? extends Exception>> RET_NEDENLERI = Map.of(
            "geçersiz bilgi", IllegalArgumentException.class,
            "hesap durumu", InvalidAccountStateException.class,
            "yetersiz bakiye", InsufficientBalanceException.class,
            "limit aşımı", LimitExceededException.class,
            "hesap bulunamadı", AccountNotFoundException.class);

    @Autowired
    private AccountService accountService;

    private final Map<String, String> hesapNumaralari = new HashMap<>();
    private Exception hata;

    private interface Islem {
        void calistir();
    }

    private void dene(Islem islem) {
        hata = null;
        try {
            islem.calistir();
        } catch (RuntimeException e) {
            hata = e;
        }
    }

    private String no(String musteri) {
        return hesapNumaralari.getOrDefault(musteri, "0000000000");
    }

    @Given("{string} adına {double} TL bakiyeli {word} hesap açılmış")
    public void hesapAcilmis(String musteri, double bakiye, String tur) {
        hesapNumaralari.put(musteri, accountService.createAccount(musteri, tur, bakiye).getAccountNumber());
    }

    @Given("{string} hesabı dondurulmuş")
    public void hesapDondurulmus(String musteri) {
        accountService.freezeAccount(no(musteri));
    }

    @Given("{string} hesabı kapatılmış")
    public void hesapKapatilmis(String musteri) {
        accountService.closeAccount(no(musteri));
    }

    @When("{string} adına {double} TL ile {word} hesap açılmak istenir")
    public void hesapAcilmakIstenir(String musteri, double bakiye, String tur) {
        dene(() -> hesapAcilmis(musteri, bakiye, tur));
    }

    @When("{string} hesabına {double} TL yatırmak ister")
    public void yatirmakIster(String musteri, double tutar) {
        dene(() -> accountService.deposit(no(musteri), tutar));
    }

    @When("{string} hesabından {double} TL çekmek ister")
    public void cekmekIster(String musteri, double tutar) {
        dene(() -> accountService.withdraw(no(musteri), tutar));
    }

    @When("{string} hesabından {string} hesabına {double} TL göndermek ister")
    public void gondermekIster(String gonderen, String alici, double tutar) {
        dene(() -> accountService.transfer(no(gonderen), no(alici), tutar));
    }

    @When("{string} hesabı için {word} işlemi istenir")
    public void durumIslemiIstenir(String musteri, String islem) {
        String no = no(musteri);
        switch (islem) {
            case "dondurma" -> dene(() -> accountService.freezeAccount(no));
            case "çözme" -> dene(() -> accountService.unfreezeAccount(no));
            case "kapatma" -> dene(() -> accountService.closeAccount(no));
            case "faiz" -> dene(() -> accountService.calculateInterest(no));
            default -> throw new IllegalStateException("Bilinmeyen işlem: " + islem);
        }
    }

    @Then("istek kabul edilir")
    public void istekKabulEdilir() {
        assertNull(hata, () -> "İstek kabul edilmeliydi ama reddedildi: " + hata);
    }

    @Then("istek {string} nedeniyle reddedilir")
    public void istekReddedilir(String neden) {
        assertNotNull(hata, "İstek '" + neden + "' nedeniyle reddedilmeliydi ama kabul edildi");
        assertEquals(RET_NEDENLERI.get(neden), hata.getClass());
    }

    @Then("{string} hesabının bakiyesi {double} TL olur")
    public void bakiyeOlur(String musteri, double beklenen) {
        assertEquals(beklenen, accountService.getAccount(no(musteri)).getBalance(), TOLERANS);
    }

    @Then("{string} hesabı {word} durumundadır")
    public void durumundadir(String musteri, String durum) {
        assertEquals(AccountStatus.valueOf(durum), accountService.getAccount(no(musteri)).getStatus());
    }

    @Then("{string} işlem geçmişinde {int} kayıt vardır")
    public void kayitSayisi(String musteri, int adet) {
        assertEquals(adet, accountService.getTransactionHistory(no(musteri)).size());
    }

    @Then("{string} hesabının son işlemi {double} TL tutarında {word} {word} kaydıdır")
    public void sonIslem(String musteri, double tutar, String durum, String tip) {
        List<Transaction> gecmis = accountService.getTransactionHistory(no(musteri));
        assertEquals(false, gecmis.isEmpty(), "İşlem geçmişi boş");
        Transaction son = gecmis.get(0);
        assertEquals(TransactionType.valueOf(tip), son.getType());
        assertEquals(TransactionStatus.valueOf(durum), son.getStatus());
        assertEquals(tutar, son.getAmount(), TOLERANS);
    }
}
