package com.gpsolutions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gpsolutions.dto.CreateHotelRequest;
import com.gpsolutions.entity.Address;
import com.gpsolutions.entity.ArrivalTime;
import com.gpsolutions.entity.Contact;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HotelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllHotels_returnsOkWithList() throws Exception {
        mockMvc.perform(get("/hotels"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").exists())
            .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    void getHotelById_existingId_returnsDetailedHotel() throws Exception {
        mockMvc.perform(get("/hotels/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("DoubleTree by Hilton Minsk"))
            .andExpect(jsonPath("$.brand").value("Hilton"))
            .andExpect(jsonPath("$.address.city").value("Minsk"))
            .andExpect(jsonPath("$.contacts.phone").value("+375 17 309-80-00"))
            .andExpect(jsonPath("$.amenities").isArray());
    }

    @Test
    void getHotelById_nonExistingId_returns404() throws Exception {
        mockMvc.perform(get("/hotels/9999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void searchHotels_byCity_returnsMatchingHotels() throws Exception {
        mockMvc.perform(get("/search").param("city", "Minsk"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    void searchHotels_byBrand_returnsMatchingHotels() throws Exception {
        mockMvc.perform(get("/search").param("brand", "Hilton"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void searchHotels_noParams_returnsAll() throws Exception {
        mockMvc.perform(get("/search"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void createHotel_validRequest_returnsCreatedSummary() throws Exception {
        CreateHotelRequest request = buildCreateRequest("New Test Hotel", "TestBrand");

        mockMvc.perform(post("/hotels")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value("New Test Hotel"))
            .andExpect(jsonPath("$.address").exists())
            .andExpect(jsonPath("$.phone").exists());
    }

    @Test
    void addAmenities_existingHotel_returnsUpdatedHotel() throws Exception {
        List<String> amenities = List.of("Pool", "Spa", "Gym");

        mockMvc.perform(post("/hotels/1/amenities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(amenities)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.amenities").isArray());
    }

    @Test
    void addAmenities_nonExistingHotel_returns404() throws Exception {
        mockMvc.perform(post("/hotels/9999/amenities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of("Pool"))))
            .andExpect(status().isNotFound());
    }

    @Test
    void getHistogram_byBrand_returnsGroupedCount() throws Exception {
        mockMvc.perform(get("/histogram/brand"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Hilton").value(1));
    }

    @Test
    void getHistogram_byCity_returnsGroupedCount() throws Exception {
        mockMvc.perform(get("/histogram/city"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Minsk").value(1));
    }

    @Test
    void getHistogram_byCountry_returnsGroupedCount() throws Exception {
        mockMvc.perform(get("/histogram/country"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Belarus").value(1));
    }

    @Test
    void getHistogram_byAmenities_returnsEachAmenityCount() throws Exception {
        mockMvc.perform(get("/histogram/amenities"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$['Free parking']").value(1))
            .andExpect(jsonPath("$['Free WiFi']").value(1));
    }

    @Test
    void getHistogram_invalidParam_returns400() throws Exception {
        mockMvc.perform(get("/histogram/invalid"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
    }

    private CreateHotelRequest buildCreateRequest(String name, String brand) {
        CreateHotelRequest request = new CreateHotelRequest();
        request.setName(name);
        request.setDescription("A fine establishment.");
        request.setBrand(brand);

        Address address = new Address();
        address.setHouseNumber(1);
        address.setStreet("Main Street");
        address.setCity("TestCity");
        address.setCountry("TestCountry");
        address.setPostCode("00001");
        request.setAddress(address);

        Contact contact = new Contact();
        contact.setPhone("+1 000 000-00-00");
        contact.setEmail("info@testhotel.com");
        request.setContacts(contact);

        ArrivalTime arrivalTime = new ArrivalTime();
        arrivalTime.setCheckIn("14:00");
        arrivalTime.setCheckOut("12:00");
        request.setArrivalTime(arrivalTime);

        return request;
    }
}
