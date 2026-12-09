package com.verification.coupons;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.verification.coupons.repository.DeviseRepository;
import com.verification.coupons.repository.PaysRepository;
import com.verification.coupons.repository.TypeRechargeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VerificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PaysRepository paysRepository;

    @Autowired
    private DeviseRepository deviseRepository;

    @Autowired
    private TypeRechargeRepository typeRechargeRepository;

    @Test
    void rootAndSwaggerEndpoints_areAccessible() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/swagger-ui.html"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths", notNullValue()));
    }

    @Test
    void getReferentiels_returnsSeededData() throws Exception {
        mockMvc.perform(get("/api/referentiels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pays", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.devises", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.typesRecharge", hasSize(greaterThan(0))));
    }

    @Test
    void verificationLifecycle_createListGetAndUpdateResultat() throws Exception {
        Long paysId = paysRepository.findAll().getFirst().getId();
        Long deviseId = deviseRepository.findAll().getFirst().getId();
        Long typeRechargeId = typeRechargeRepository.findAll().getFirst().getId();

        String payload = """
                {
                  "email": "acheteur@example.com",
                  "captchaToken": "",
                  "coupon": {
                    "montant": 50.0,
                    "code1": "TC-9988-7766",
                    "code2": "TC-1122-3344",
                    "typeRechargeId": %d,
                    "paysId": %d,
                    "deviseId": %d
                  }
                }
                """.formatted(typeRechargeId, paysId, deviseId);

        MvcResult createResult = mockMvc.perform(post("/api/verifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.demandeId", notNullValue()))
                .andExpect(jsonPath("$.valide", is(false)))
                .andExpect(jsonPath("$.statut", is("EN_ATTENTE")))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long demandeId = createdJson.get("demandeId").asLong();

        mockMvc.perform(get("/api/verifications/{id}", demandeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.demandeId", is((int) demandeId)))
                .andExpect(jsonPath("$.valide", is(false)))
                .andExpect(jsonPath("$.statut", is("EN_ATTENTE")));

        mockMvc.perform(get("/api/verifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.content[0].nombreCodes", is(2)));

        String updatePayload = """
                {
                  "valide": false,
                  "message": "Coupon invalide selon le fournisseur"
                }
                """;

        mockMvc.perform(patch("/api/verifications/{id}/resultat", demandeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valide", is(false)))
                .andExpect(jsonPath("$.message", is("Coupon invalide selon le fournisseur")));
    }

    @Test
    void soumettreVerification_returns400WhenPayloadInvalid() throws Exception {
        String invalidPayload = """
                {
                  "email": "pas-un-email",
                  "coupon": {
                    "montant": -10,
                    "code1": "",
                    "typeRechargeId": 1,
                    "paysId": 1,
                    "deviseId": 1
                  }
                }
                """;

        mockMvc.perform(post("/api/verifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email", notNullValue()))
                .andExpect(jsonPath("$.errors['coupon.montant']", notNullValue()))
                .andExpect(jsonPath("$.errors['coupon.code1']", notNullValue()));
    }
}
