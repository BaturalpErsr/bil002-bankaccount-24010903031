package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * /api/transactions uç noktalarının entegrasyon testleri. Hesaplar servis üzerinden hazırlanır.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    private String hesapAc(double bakiye) {
        return accountService.createAccount("Deniz", "STANDARD", bakiye).getAccountNumber();
    }

    private ResultActions transfer(String kaynak, String hedef, double tutar) throws Exception {
        String json = String.format(java.util.Locale.ROOT,
                "{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":%.2f}", kaynak, hedef, tutar);
        return mockMvc.perform(post("/api/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    @DisplayName("API-23 | POST | /api/transactions/transfer, geçerli istek | 200")
    void transfer_gecerli_200Donmeli() throws Exception {
        String kaynak = hesapAc(500);
        String hedef = hesapAc(0);
        transfer(kaynak, hedef, 200).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transfer başarılı"))
                .andExpect(jsonPath("$.amount").value(200.0));
        mockMvc.perform(get("/api/accounts/{no}", hedef)).andExpect(jsonPath("$.balance").value(200.0));
    }

    @Test
    @DisplayName("API-24 | POST | /transfer, tutar 0 ve eksik alan | 400")
    void transfer_gecersizGirdi_400Donmeli() throws Exception {
        transfer(hesapAc(500), hesapAc(0), 0).andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/transactions/transfer").contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":10}")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("API-25 | POST | /transfer, olmayan hesap | 404")
    void transfer_olmayanHesap_404Donmeli() throws Exception {
        transfer(hesapAc(500), "0000000000", 10).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("API-26 | POST | /transfer, yetersiz bakiye | 422")
    void transfer_yetersizBakiye_422Donmeli() throws Exception {
        transfer(hesapAc(5), hesapAc(0), 10).andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("API-27 | POST | /transfer, kaynak dondurulmuş | 409")
    void transfer_kaynakDondurulmus_409Donmeli() throws Exception {
        String kaynak = hesapAc(500);
        accountService.freezeAccount(kaynak);
        transfer(kaynak, hesapAc(0), 10).andExpect(status().isConflict());
    }

    @Tag("hata")
    @Test
    @DisplayName("API-28 | POST | /transfer, hedef dondurulmuş | 409")
    void transfer_hedefDondurulmus_409Donmeli() throws Exception {
        String hedef = hesapAc(0);
        accountService.freezeAccount(hedef);
        transfer(hesapAc(500), hedef, 10).andExpect(status().isConflict());
    }

    @Tag("hata")
    @Test
    @DisplayName("API-29 | POST | /transfer, aynı hesaba | 400")
    void transfer_ayniHesap_400Donmeli() throws Exception {
        String no = hesapAc(500);
        transfer(no, no, 10).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("API-30 | GET | /api/transactions/{no}, mevcut / olmayan hesap | 200 / 404")
    void gecmis_200Ve404Donmeli() throws Exception {
        String no = hesapAc(500);
        accountService.withdraw(no, 20.0);
        mockMvc.perform(get("/api/transactions/{no}", no)).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL"));
        mockMvc.perform(get("/api/transactions/{no}", "0000000000")).andExpect(status().isNotFound());
    }
}
