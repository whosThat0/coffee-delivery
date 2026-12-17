package ch.kapselkreis;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    static final String COFFEE = """
        {"name":"Test","origin":"Kenia","intensity":5,"flavorNotes":"Zitrus","brewTip":"Als Espresso."}""";
    static final String PLAN = """
        {"name":"Mini","description":"Klein","capsulesPerMonth":10,"monthlyPrice":9.90,"machineIncluded":false}""";

    private MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder b, String content) {
        return b.contentType(MediaType.APPLICATION_JSON).content(content);
    }

    private MockHttpServletRequestBuilder admin(MockHttpServletRequestBuilder b) {
        return b.header("X-Admin-Key", "test-key");
    }

    private long firstId(String path) throws Exception {
        return json.readTree(mvc.perform(get(path)).andReturn().getResponse().getContentAsString())
                .get(0).get("id").asLong();
    }

    private String orderJson(long planId, long coffeeId, String email) {
        return """
            {"customerName":"Mia Muster","email":"%s","address":"Musterweg 1, 8400 Winterthur",
             "planId":%d,"coffeeId":%d}""".formatted(email, planId, coffeeId);
    }

    private String order() throws Exception {
        String content = orderJson(firstId("/api/plans"), firstId("/api/coffees"), "mia@example.com");
        JsonNode node = json.readTree(mvc.perform(body(post("/api/subscriptions"), content))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
        return node.get("accessCode").asText();
    }

    @Test @DisplayName("T01 Katalog ist öffentlich lesbar und vorbefüllt")
    void catalog() throws Exception {
        mvc.perform(get("/api/plans")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get("/api/coffees")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(6));
    }

    @Test @DisplayName("T02 Bestellung legt Abo mit erster Lieferung an")
    void orderCreatesSubscription() throws Exception {
        String code = order();
        mvc.perform(get("/api/subscriptions/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.deliveredCapsules").value(30))
                .andExpect(jsonPath("$.openCapsules").value(30));
    }

    @Test @DisplayName("T03 Ungültige E-Mail wird abgelehnt")
    void invalidEmail() throws Exception {
        mvc.perform(body(post("/api/subscriptions"), orderJson(1, 1, "keine-mail")))
                .andExpect(status().isBadRequest());
    }

    @Test @DisplayName("T04 Unbekanntes Abo-Modell wird abgelehnt")
    void unknownPlan() throws Exception {
        mvc.perform(body(post("/api/subscriptions"), orderJson(9999, firstId("/api/coffees"), "a@b.ch")))
                .andExpect(status().isBadRequest());
    }

    @Test @DisplayName("T05 Abo ändern und pausieren")
    void update() throws Exception {
        String code = order();
        String content = """
            {"address":"Neue Gasse 2","planId":%d,"coffeeId":%d,"status":"PAUSED"}"""
                .formatted(firstId("/api/plans"), firstId("/api/coffees"));
        mvc.perform(body(put("/api/subscriptions/" + code), content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.address").value("Neue Gasse 2"))
                .andExpect(jsonPath("$.status").value("PAUSED"));
    }

    @Test @DisplayName("T06 Gekündigtes Abo ist nicht mehr änderbar")
    void cancelledIsFinal() throws Exception {
        String code = order();
        String content = """
            {"address":"x","planId":%d,"coffeeId":%d,"status":"CANCELLED"}"""
                .formatted(firstId("/api/plans"), firstId("/api/coffees"));
        mvc.perform(body(put("/api/subscriptions/" + code), content)).andExpect(status().isOk());
        mvc.perform(body(put("/api/subscriptions/" + code), content)).andExpect(status().isConflict());
    }

    @Test @DisplayName("T07 Rückgabe erhöht Zähler, Bonus und Verlauf")
    void returnCapsules() throws Exception {
        String code = order();
        mvc.perform(body(post("/api/subscriptions/" + code + "/returns"), "{\"quantity\":21}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.returnedCapsules").value(21))
                .andExpect(jsonPath("$.openCapsules").value(9))
                .andExpect(jsonPath("$.bonusChf").value(1.05));
        mvc.perform(get("/api/subscriptions/" + code + "/returns"))
                .andExpect(jsonPath("$[0].quantity").value(21));
        mvc.perform(get("/api/stats"))
                .andExpect(jsonPath("$.returnRatePercent").value(70))
                .andExpect(jsonPath("$.targetPercent").value(70));
    }

    @Test @DisplayName("T08 Mehr zurückgeben als geliefert ist nicht möglich")
    void tooManyReturns() throws Exception {
        String code = order();
        mvc.perform(body(post("/api/subscriptions/" + code + "/returns"), "{\"quantity\":31}"))
                .andExpect(status().isConflict());
    }

    @Test @DisplayName("T09 Menge 0 wird abgelehnt")
    void zeroReturn() throws Exception {
        String code = order();
        mvc.perform(body(post("/api/subscriptions/" + code + "/returns"), "{\"quantity\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test @DisplayName("T10 Löschen entfernt Abo und Rückgaben")
    void deleteSubscription() throws Exception {
        String code = order();
        mvc.perform(body(post("/api/subscriptions/" + code + "/returns"), "{\"quantity\":5}"))
                .andExpect(status().isCreated());
        mvc.perform(delete("/api/subscriptions/" + code)).andExpect(status().isNoContent());
        mvc.perform(get("/api/subscriptions/" + code)).andExpect(status().isNotFound());
    }

    @Test @DisplayName("T11 Admin-Funktionen ohne oder mit falschem Schlüssel gesperrt")
    void adminProtected() throws Exception {
        mvc.perform(get("/api/admin/subscriptions")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/subscriptions").header("X-Admin-Key", "falsch"))
                .andExpect(status().isUnauthorized());
        mvc.perform(body(post("/api/coffees"), COFFEE)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/plans/1")).andExpect(status().isUnauthorized());
        mvc.perform(body(put("/api/coffees/1"), COFFEE)).andExpect(status().isUnauthorized());
    }

    @Test @DisplayName("T12 Kaffee: erstellen, lesen, ändern, löschen")
    void coffeeCrud() throws Exception {
        long id = json.readTree(mvc.perform(admin(body(post("/api/coffees"), COFFEE)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString())
                .get("id").asLong();
        mvc.perform(get("/api/coffees/" + id)).andExpect(jsonPath("$.name").value("Test"));
        mvc.perform(admin(body(put("/api/coffees/" + id), COFFEE.replace("Test", "Neu"))))
                .andExpect(jsonPath("$.name").value("Neu"));
        mvc.perform(admin(delete("/api/coffees/" + id))).andExpect(status().isNoContent());
        mvc.perform(get("/api/coffees/" + id)).andExpect(status().isNotFound());
    }

    @Test @DisplayName("T13 Abo-Modell: erstellen, ändern, löschen")
    void planCrud() throws Exception {
        long id = json.readTree(mvc.perform(admin(body(post("/api/plans"), PLAN)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString())
                .get("id").asLong();
        mvc.perform(admin(body(put("/api/plans/" + id), PLAN.replace("Mini", "Midi"))))
                .andExpect(jsonPath("$.name").value("Midi"));
        mvc.perform(admin(delete("/api/plans/" + id))).andExpect(status().isNoContent());
    }

    @Test @DisplayName("T14 Verwendeter Kaffee kann nicht gelöscht werden")
    void usedCoffee() throws Exception {
        order();
        mvc.perform(admin(delete("/api/coffees/" + firstId("/api/coffees"))))
                .andExpect(status().isConflict());
    }

    @Test @DisplayName("T15 Lieferung durch Admin erhöht offene Kapseln, nicht bei Pause")
    void delivery() throws Exception {
        String code = order();
        mvc.perform(admin(post("/api/admin/subscriptions/" + code + "/deliveries")))
                .andExpect(jsonPath("$.deliveredCapsules").value(60));
        String paused = """
            {"address":"x","planId":%d,"coffeeId":%d,"status":"PAUSED"}"""
                .formatted(firstId("/api/plans"), firstId("/api/coffees"));
        mvc.perform(body(put("/api/subscriptions/" + code), paused)).andExpect(status().isOk());
        mvc.perform(admin(post("/api/admin/subscriptions/" + code + "/deliveries")))
                .andExpect(status().isConflict());
    }
}
