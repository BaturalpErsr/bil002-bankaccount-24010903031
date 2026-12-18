package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Entegrasyon testleri: HTTP katmanından veritabanına kadar tüm akış.
 * DisplayName biçimi: "Test ID | metot | endpoint ve durum | beklenen kod".
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    private static final String YOK = "0000000000";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions gonder(String yol, String json) throws Exception {
        return mockMvc.perform(post(yol).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions islem(String no, String islem) throws Exception {
        return mockMvc.perform(post("/api/accounts/{no}/{islem}", no, islem));
    }

    private ResultActions tutarla(String no, String islem, String tutar) throws Exception {
        return gonder("/api/accounts/" + no + "/" + islem, "{\"amount\":" + tutar + "}");
    }

    private String hesapAc(String tur, double bakiye) throws Exception {
        String yanit = gonder("/api/accounts", "{\"ownerName\":\"Deniz\",\"accountType\":\"" + tur
                + "\",\"initialBalance\":" + bakiye + "}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(yanit, "$.accountNumber");
    }

    @Tag("hata")
    @Test
    @DisplayName("API-01 | GET | /api/accounts/{no}, olmayan hesap | 404")
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/{no}", YOK)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("API-02 | GET | /api/accounts/{no}, var olan hesap | 200")
    void getAccount_mevcut_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 125.5);
        mockMvc.perform(get("/api/accounts/{no}", no)).andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.balance").value(125.5));
    }

    @Test
    @DisplayName("API-03 | POST | /api/accounts, geçerli istek | 201")
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        gonder("/api/accounts", "{\"ownerName\":\"Deniz\",\"accountType\":\"PREMIUM\",\"initialBalance\":1000}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value(matchesPattern("[1-9][0-9]{9}")))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }

    @Test
    @DisplayName("API-04 | POST | /api/accounts, geçersiz tür ve bozuk JSON | 400")
    void createAccount_gecersizIstek_400Donmeli() throws Exception {
        gonder("/api/accounts", "{\"ownerName\":\"Deniz\",\"accountType\":\"GOLD\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/accounts"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        gonder("/api/accounts", "{bozuk").andExpect(status().isBadRequest());
    }

    @Tag("hata")
    @Test
    @DisplayName("API-05 | POST | /api/accounts, negatif başlangıç bakiyesi | 400")
    void createAccount_negatifBakiye_400Donmeli() throws Exception {
        gonder("/api/accounts", "{\"ownerName\":\"Deniz\",\"accountType\":\"STANDARD\",\"initialBalance\":-1}")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("API-06 | GET | /api/accounts | 200")
    void getAllAccounts_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 0);
        mockMvc.perform(get("/api/accounts")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].accountNumber", hasItem(no)));
    }

    @Test
    @DisplayName("API-07 | POST | /deposit, aktif hesap | 200")
    void deposit_aktifHesap_200Donmeli() throws Exception {
        tutarla(hesapAc("STANDARD", 100), "deposit", "50.25").andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(150.25));
    }

    @Test
    @DisplayName("API-08 | POST | /deposit, eksik ve negatif tutar | 400")
    void deposit_gecersizTutar_400Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100);
        gonder("/api/accounts/" + no + "/deposit", "{}").andExpect(status().isBadRequest());
        tutarla(no, "deposit", "-5").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("API-09 | POST | /deposit, olmayan hesap | 404")
    void deposit_olmayanHesap_404Donmeli() throws Exception {
        tutarla(YOK, "deposit", "10").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("API-10 | POST | /deposit, dondurulmuş hesap | 409")
    void deposit_dondurulmusHesap_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100);
        islem(no, "freeze").andExpect(status().isOk());
        tutarla(no, "deposit", "10").andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    @DisplayName("API-11 | POST | /deposit, limit aşımı | 422")
    void deposit_limitAsimi_422Donmeli() throws Exception {
        tutarla(hesapAc("STANDARD", 0), "deposit", "10000.01").andExpect(status().isUnprocessableEntity());
    }

    @Tag("hata")
    @Test
    @DisplayName("API-12 | POST | /deposit, tutar 0 | 400")
    void deposit_sifirTutar_400Donmeli() throws Exception {
        tutarla(hesapAc("STANDARD", 100), "deposit", "0").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("API-13 | POST | /withdraw, yeterli bakiye | 200")
    void withdraw_gecerli_200Donmeli() throws Exception {
        tutarla(hesapAc("STANDARD", 100), "withdraw", "40").andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(60.0));
    }

    @Test
    @DisplayName("API-14 | POST | /withdraw, yetersiz bakiye ve günlük limit aşımı | 422")
    void withdraw_yetersizBakiyeVeLimit_422Donmeli() throws Exception {
        tutarla(hesapAc("STANDARD", 100), "withdraw", "101").andExpect(status().isUnprocessableEntity());
        tutarla(hesapAc("STANDARD", 9000), "withdraw", "5001").andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("API-15 | POST | /withdraw, tutar 0 / olmayan hesap | 400 / 404")
    void withdraw_gecersiz_400Ve404Donmeli() throws Exception {
        tutarla(hesapAc("STANDARD", 100), "withdraw", "0").andExpect(status().isBadRequest());
        tutarla(YOK, "withdraw", "10").andExpect(status().isNotFound());
    }

    @Tag("hata")
    @Test
    @DisplayName("API-16 | POST | /withdraw, dondurulmuş hesap | 409")
    void withdraw_dondurulmusHesap_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100);
        islem(no, "freeze").andExpect(status().isOk());
        tutarla(no, "withdraw", "10").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("API-17 | POST | /freeze ve /unfreeze, geçerli geçiş | 200")
    void freezeUnfreeze_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100);
        islem(no, "freeze").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("FROZEN"));
        islem(no, "unfreeze").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("API-18 | POST | /unfreeze aktif hesap, /freeze ve /close kapalı hesap | 409")
    void gecersizDurumGecisi_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 0);
        islem(no, "unfreeze").andExpect(status().isConflict());
        islem(no, "close").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CLOSED"));
        islem(no, "close").andExpect(status().isConflict());
        islem(no, "freeze").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("API-19 | POST | /freeze, /unfreeze, /close, /interest, olmayan hesap | 404")
    void durumIslemleri_olmayanHesap_404Donmeli() throws Exception {
        for (String ad : new String[] {"freeze", "unfreeze", "close", "interest"}) {
            islem(YOK, ad).andExpect(status().isNotFound());
        }
    }

    @Tag("hata")
    @Test
    @DisplayName("API-20 | POST | /close, bakiyesi olan hesap | 409")
    void close_bakiyeliHesap_409Donmeli() throws Exception {
        islem(hesapAc("STANDARD", 100), "close").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("API-21 | POST | /interest, aktif / dondurulmuş hesap | 200 / 409")
    void interest_200Ve409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 12000);
        islem(no, "interest").andExpect(status().isOk()).andExpect(jsonPath("$.balance").value(12030.0));
        islem(no, "freeze").andExpect(status().isOk());
        islem(no, "interest").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("API-22 | GET | /transactions, mevcut / olmayan hesap | 200 / 404")
    void transactions_200Ve404Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100);
        tutarla(no, "deposit", "5").andExpect(status().isOk());
        mockMvc.perform(get("/api/accounts/{no}/transactions", no)).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$[0].balanceAfter").value(105.0));
        mockMvc.perform(get("/api/accounts/{no}/transactions", YOK)).andExpect(status().isNotFound());
    }
}
