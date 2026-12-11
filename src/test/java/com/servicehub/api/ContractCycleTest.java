package com.servicehub.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContractCycleTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void cicloCompletoDoContrato() throws Exception {
        String suffix = Long.toString(System.nanoTime(), 36);
        String providerEmail = "prestador." + suffix + "@bancada.servicehub";
        String clientEmail = "cliente." + suffix + "@bancada.servicehub";

        mvc.perform(get("/api/v1/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"));

        MvcResult provider = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "fullName", "João Prestador",
                                "email", providerEmail,
                                "password", "Senha123",
                                "role", "PROVIDER"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("PROVIDER"))
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString("senha"))))
                .andReturn();
        long providerId = json.readTree(provider.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "fullName", "Maria Cliente",
                                "email", clientEmail,
                                "password", "Senha123",
                                "role", "CLIENT"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        String providerToken = token(providerEmail);
        String clientToken = token(clientEmail);

        MvcResult service = mvc.perform(post("/api/v1/services")
                        .header("Authorization", "Bearer " + providerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "title", "Instalação elétrica residencial",
                                "description", "Tomadas, disjuntores e fiação",
                                "price", 150.0,
                                "category", "ELETRICA"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.providerId").value(providerId))
                .andReturn();
        long serviceId = json.readTree(service.getResponse().getContentAsString()).get("id").asLong();

        String when = LocalDate.now().plusDays(7) + "T09:00:00";
        MvcResult order = mvc.perform(post("/api/v1/service-requests")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "serviceId", serviceId,
                                "scheduledAt", when,
                                "notes", "Apartamento 302"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalPrice").value(150.0))
                .andReturn();
        long orderId = json.readTree(order.getResponse().getContentAsString()).get("id").asLong();

        move(providerToken, orderId, "ACCEPTED");
        move(providerToken, orderId, "IN_PROGRESS");
        move(providerToken, orderId, "COMPLETED");

        mvc.perform(post("/api/v1/service-requests/" + orderId + "/reviews")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "rating", 5,
                                "comment", "Pontual e caprichoso."))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mvc.perform(get("/api/v1/services/" + serviceId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));

        mvc.perform(post("/api/v1/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "title", "Teste",
                                "price", 10,
                                "category", "OUTROS"))))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type", endsWith("unauthorized")));

        mvc.perform(post("/api/v1/services")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "title", "Teste",
                                "price", 10,
                                "category", "OUTROS"))))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type", endsWith("forbidden")));

        mvc.perform(patch("/api/v1/service-requests/" + orderId + "/status")
                        .header("Authorization", "Bearer " + providerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("status", "PENDING"))))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type", endsWith("invalid-transition")));
    }

    private void move(String token, long orderId, String status) throws Exception {
        mvc.perform(patch("/api/v1/service-requests/" + orderId + "/status")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("status", status))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(status));
    }

    private String token(String email) throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", "Senha123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        JsonNode body = json.readTree(login.getResponse().getContentAsString());
        return body.get("accessToken").asText();
    }
}
