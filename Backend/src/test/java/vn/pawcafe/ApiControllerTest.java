package vn.pawcafe;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Y3 — Controller/API tests (JUnit 5 + MockMvc) derived from the Y2 test cases.
 * Every method runs inside a rolled-back transaction so tests are isolated and
 * the seeded H2 data stays untouched.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiControllerTest {

    private static final String SLOT_A = "09:00 - 11:00";
    private static final String SLOT_B = "14:00 - 16:00";
    private static final long PRICE = 79000L;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String futureDate(int days) { return LocalDate.now().plusDays(days).toString(); }

    private Map<String,Object> bookingBody(String date, String slot, int guests) {
        Map<String,Object> b = new LinkedHashMap<>();
        b.put("customerName", "Khách Kiểm Thử");
        b.put("email", "test@pawcafe.vn");
        b.put("phone", "0900000000");
        b.put("visitDate", date);
        b.put("slot", slot);
        b.put("guests", guests);
        return b;
    }

    private long createBooking(String date, String slot, int guests) throws Exception {
        String response = mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bookingBody(date, slot, guests))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return json.readTree(response).get("id").asLong();
    }

    private long createPet(String name) throws Exception {
        Map<String,Object> p = new LinkedHashMap<>();
        p.put("name", name); p.put("species", "Mèo"); p.put("breed", "Mèo ta");
        p.put("personality", "Thân thiện"); p.put("imageUrl", "https://example.com/pet.png");
        p.put("health", "Khỏe mạnh"); p.put("status", "Sẵn sàng"); p.put("availableForAdoption", true);
        String response = mvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(p)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return json.readTree(response).get("id").asLong();
    }

    // ================= PETS =================

    @Test @Tag("smoke")
    void getPets_returnsSeededPets() throws Exception {
        mvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))))
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].species").exists());
    }

    @Test
    void adoptablePets_onlyReturnAvailableOnes() throws Exception {
        mvc.perform(get("/api/pets/adoptable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].availableForAdoption", everyItem(is(true))));
    }

    @Test @Tag("smoke")
    void petCrud_fullLifecycle() throws Exception {
        long id = createPet("AutoPet");

        mvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("AutoPet")));

        Map<String,Object> update = new LinkedHashMap<>();
        update.put("name", "AutoPet Updated"); update.put("species", "Chó"); update.put("breed", "Corgi");
        update.put("personality", "Vui vẻ"); update.put("imageUrl", "https://example.com/pet.png");
        update.put("health", "Khỏe mạnh"); update.put("status", "Sẵn sàng"); update.put("availableForAdoption", false);
        mvc.perform(put("/api/pets/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("AutoPet Updated"))
                .andExpect(jsonPath("$.species").value("Chó"));

        mvc.perform(delete("/api/pets/{id}", id)).andExpect(status().isOk());
        mvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", not(hasItem("AutoPet Updated"))));
    }

    // ================= MENU =================

    @Test
    void menu_onlyAvailableOnPublicEndpoint_butAllOnAdminEndpoint() throws Exception {
        Map<String,Object> hidden = new LinkedHashMap<>();
        hidden.put("name", "Món Ẩn"); hidden.put("category", "Đồ uống"); hidden.put("description", "Tạm ngưng");
        hidden.put("imageUrl", "☕"); hidden.put("price", 10000); hidden.put("available", false);
        mvc.perform(post("/api/menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(hidden)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", not(hasItem("Món Ẩn"))));
        mvc.perform(get("/api/menu/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Món Ẩn")));
    }

    @Test
    void menuCrud_fullLifecycle() throws Exception {
        Map<String,Object> item = new LinkedHashMap<>();
        item.put("name", "AutoDrink"); item.put("category", "Cà phê"); item.put("description", "Test");
        item.put("imageUrl", "☕"); item.put("price", 45000); item.put("available", true);
        String response = mvc.perform(post("/api/menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(item)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        long id = json.readTree(response).get("id").asLong();

        mvc.perform(get("/api/menu")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("AutoDrink")));

        item.put("name", "AutoDrink Updated"); item.put("price", 50000);
        mvc.perform(put("/api/menu/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(item)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("AutoDrink Updated"))
                .andExpect(jsonPath("$.price").value(50000));

        mvc.perform(delete("/api/menu/{id}", id)).andExpect(status().isOk());
        mvc.perform(get("/api/menu/all")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", not(hasItem("AutoDrink Updated"))));
    }

    // ================= SLOTS =================

    @Test @Tag("smoke")
    void slots_returnsFiveSlotsWithCapacity20() throws Exception {
        mvc.perform(get("/api/slots").param("date", futureDate(10)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[*].capacity", everyItem(is(20))))
                .andExpect(jsonPath("$[*].reserved", everyItem(is(0))))
                .andExpect(jsonPath("$[*].available", everyItem(is(20))));
    }

    @Test
    void slots_invalidDate_returns400() throws Exception {
        mvc.perform(get("/api/slots").param("date", "not-a-date"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void slots_reservedReflectsBookings() throws Exception {
        String date = futureDate(11);
        createBooking(date, SLOT_B, 3);
        mvc.perform(get("/api/slots").param("date", date))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.slot == '14:00 - 16:00')].reserved", contains(3)))
                .andExpect(jsonPath("$[?(@.slot == '14:00 - 16:00')].available", contains(17)));
    }

    // ================= BOOKINGS =================

    @Test @Tag("smoke")
    void createBooking_valid_computesPriceAndStatus() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bookingBody(futureDate(10), SLOT_A, 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.total").value(2 * PRICE));
    }

    @Test
    void createBooking_pastDate_returns400() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bookingBody(futureDate(-1), SLOT_A, 2))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ngày đặt không hợp lệ"));
    }

    @Test
    void createBooking_guestCountOutOfRange_returns400() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bookingBody(futureDate(10), SLOT_A, 0))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bookingBody(futureDate(10), SLOT_A, 9))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBooking_invalidSlot_returns400() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bookingBody(futureDate(10), "10:00 - 12:00", 2))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Khung giờ không hợp lệ"));
    }

    @Test
    void createBooking_overCapacity_returns409() throws Exception {
        String date = futureDate(12);
        createBooking(date, SLOT_A, 8);
        createBooking(date, SLOT_A, 8);
        createBooking(date, SLOT_A, 2); // 18 guests
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(bookingBody(date, SLOT_A, 3)))) // 21 > 20
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Khung giờ đã hết chỗ"));
    }

    @Test
    void cancelBooking_farEnoughInFuture_succeeds() throws Exception {
        long id = createBooking(futureDate(10), SLOT_A, 2);
        mvc.perform(patch("/api/bookings/{id}/cancel", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelBooking_twice_returns409() throws Exception {
        long id = createBooking(futureDate(10), SLOT_A, 2);
        mvc.perform(patch("/api/bookings/{id}/cancel", id)).andExpect(status().isOk());
        mvc.perform(patch("/api/bookings/{id}/cancel", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Đặt chỗ đã được hủy"));
    }

    @Test
    void cancelBooking_notFound_returns404() throws Exception {
        mvc.perform(patch("/api/bookings/{id}/cancel", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkinThenCheckout_updatesStatus() throws Exception {
        long id = createBooking(futureDate(10), SLOT_A, 2);
        mvc.perform(patch("/api/bookings/{id}/checkin", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CHECKED_IN"));
        mvc.perform(patch("/api/bookings/{id}/checkout", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    // ================= ADOPTIONS =================

    private long firstAdoptablePetId() throws Exception {
        String body = mvc.perform(get("/api/pets/adoptable"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode arr = json.readTree(body);
        return arr.get(0).get("id").asLong();
    }

    private long createAdoption(long petId) throws Exception {
        Map<String,Object> a = new LinkedHashMap<>();
        a.put("applicantName", "Người Nhận Nuôi"); a.put("email", "adopt@pawcafe.vn");
        a.put("phone", "0911111111"); a.put("experience", "Đã nuôi mèo 3 năm"); a.put("petId", petId);
        String response = mvc.perform(post("/api/adoptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(a)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return json.readTree(response).get("id").asLong();
    }

    @Test @Tag("smoke")
    void createAndApproveAdoption_marksPetUnavailable() throws Exception {
        long petId = firstAdoptablePetId();
        long adoptionId = createAdoption(petId);

        mvc.perform(patch("/api/adoptions/{id}/status", adoptionId).param("value", "APPROVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + petId + ")].availableForAdoption", contains(false)));
    }

    @Test
    void createAdoption_unknownPet_returns404() throws Exception {
        Map<String,Object> a = new LinkedHashMap<>();
        a.put("applicantName", "X"); a.put("email", "x@x.vn"); a.put("phone", "0900"); a.put("petId", 999999);
        mvc.perform(post("/api/adoptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(a)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Không tìm thấy thú cưng"));
    }

    @Test
    void updateAdoption_invalidStatus_returns400() throws Exception {
        long adoptionId = createAdoption(firstAdoptablePetId());
        mvc.perform(patch("/api/adoptions/{id}/status", adoptionId).param("value", "UNKNOWN"))
                .andExpect(status().isBadRequest());
    }

    // ================= DASHBOARD =================

    @Test @Tag("smoke")
    void dashboard_revenueCountsConfirmedBookingsOnly() throws Exception {
        mvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookings").isNumber())
                .andExpect(jsonPath("$.pets").isNumber())
                .andExpect(jsonPath("$.adoptionsPending").isNumber())
                .andExpect(jsonPath("$.revenue").isNumber());

        createBooking(futureDate(10), SLOT_A, 2);
        mvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenue").value(2 * PRICE));
    }
}
