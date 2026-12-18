package tr.edu.sakarya.bil002.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * TDD ile geliştirilen özellik: STANDARD → PREMIUM hesap yükseltme (POST /api/accounts/{no}/upgrade).
 * Kurallar: yalnızca ACTIVE ve STANDARD hesap, bakiye en az 1.000 TL.
 */
@SpringBootTest
@AutoConfigureMockMvc
class HesapYukseltmeTddTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Elif", tur, bakiye).getAccountNumber();
    }

    private ResultActions yukselt(String no) throws Exception {
        return mockMvc.perform(post("/api/accounts/{no}/upgrade", no));
    }

    @Test
    @DisplayName("TDD-01 | ACTIVE, STANDARD, tam 1.000 TL | 200, PREMIUM, bakiye aynı")
    void upgrade_sinirBakiyeyle_premiumOlur() throws Exception {
        yukselt(hesapAc("STANDARD", 1000.0)).andExpect(status().isOk())
                .andExpect(jsonPath("$.accountType").value("PREMIUM"))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }

    @Test
    @DisplayName("TDD-02 | Bakiye 999,99 TL | 422, tür STANDARD kalır")
    void upgrade_yetersizBakiye_422() throws Exception {
        String no = hesapAc("STANDARD", 999.99);
        yukselt(no).andExpect(status().isUnprocessableEntity());
        assertEquals("STANDARD", accountService.getAccount(no).getAccountType());
    }

    @Test
    @DisplayName("TDD-03 | FROZEN hesap | 409, tür STANDARD kalır")
    void upgrade_dondurulmusHesap_409() throws Exception {
        String no = hesapAc("STANDARD", 5000.0);
        accountService.freezeAccount(no);
        yukselt(no).andExpect(status().isConflict());
        assertEquals("STANDARD", accountService.getAccount(no).getAccountType());
    }

    @Test
    @DisplayName("TDD-04 | Zaten PREMIUM hesap | 409")
    void upgrade_premiumHesap_409() throws Exception {
        yukselt(hesapAc("PREMIUM", 5000.0)).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("TDD-05 | Olmayan hesap | 404, hata gövdesinde hesap numarası")
    void upgrade_olmayanHesap_404() throws Exception {
        yukselt("0000000000").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("0000000000")));
    }
}
