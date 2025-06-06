package de.tum.in.ase.eist;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import de.tum.in.ase.eist.model.Order;
import jdk.jshell.spi.ExecutionControl;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

public class TestUtils {

    @NotNull
    public static MvcResult deleteOrder(UUID createdOrder, MockMvc mockMvc) throws Exception {
        //TODO: 1.1
        throw new ExecutionControl.NotImplementedException("Delete order functionality is not implemented yet.");
    }

    @NotNull
    public static MvcResult postOrder(String orderRequestJson, MockMvc mockMvc) throws Exception {
        return mockMvc.perform(
                        post("/orders").content(orderRequestJson)
                                .contentType(MediaType.APPLICATION_JSON))
                .andReturn();
    }

    @NotNull
    public static MvcResult processOrder(UUID id, String orderRequestJson, MockMvc mockMvc) throws Exception {
        MockHttpServletRequestBuilder request = post("/orders/process/"+ id).contentType(MediaType.APPLICATION_JSON);
        if (orderRequestJson != null){
            request = request.content(orderRequestJson);
        }
        return mockMvc.perform(request).andReturn();
    }

    public static ArrayList<Order> getOrders(MockMvc mockMvc) throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/orders"))
                .andReturn();
        return new ObjectMapper().readValue(result.getResponse().getContentAsString(), new TypeReference<ArrayList<Order>>() {
        });
    }

    public static String generateOrderRequestJSON() {
        Order.OrderRequest orderRequest = new Order.OrderRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                Order.MenuItem.Curry.toString()
        );
        return toJsonString(orderRequest);
    }

    public static String generateOrderRequestJSON(UUID customerId, UUID restaurantId, String menuItem) {
        Order.OrderRequest orderRequest = new Order.OrderRequest(
                customerId,
                restaurantId,
                menuItem
        );
        return toJsonString(orderRequest);
    }

    // Deserialize an object from JSON string
    public static <T> T fromJsonString(String jsonString, Class<T> valueType) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            // LocalDate to JSON
            objectMapper.registerModule(new JavaTimeModule());
            return objectMapper.readValue(jsonString, valueType);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert JSON to Object: " + e.getMessage(), e);
        }
    }

    public static String toJsonString(Object object) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            // LocalDate to JSON
            objectMapper.registerModule(new JavaTimeModule());
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert Object to JSON: " + e.getMessage(), e);
        }
    }
}
