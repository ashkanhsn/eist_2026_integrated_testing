package de.tum.in.ase.eist;

import de.tum.in.ase.eist.model.Order;
import de.tum.in.ase.eist.resource.OrderResource;
import de.tum.in.ase.eist.service.OrderService;
import de.tum.in.ase.eist.service.OrderServiceStub;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.util.*;

import static de.tum.in.ase.eist.TestUtils.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = RestaurantApplication.class)
@AutoConfigureMockMvc
public class FirstIterationIntegrationTests {

    @Autowired
    private MockMvc mockMvc;
    private MockWebServer mockWebServer;
    private OrderService orderService;
    private OrderResource orderResource;
    @Autowired
    private OrderServiceStub orderServiceStub;

    @BeforeEach
    void setup() throws IOException {
        mockWebServer = new MockWebServer();
        orderService = new OrderServiceStub();
        orderResource = new OrderResource(orderService);
        mockMvc = MockMvcBuilders.standaloneSetup(orderResource).build();
        mockWebServer.enqueue(new MockResponse().setResponseCode(200));
        mockWebServer.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    @DisplayName("Test: Create Order without customer ID")
    void testCreateOrderWithoutCustomerId() throws Exception {
        UUID customerId = null;
        UUID restaurantId = UUID.randomUUID();
        Order.MenuItem menuItem = Order.MenuItem.Curry;
        String orderRequestJson = generateOrderRequestJSON(customerId, restaurantId, menuItem.toString());
        MvcResult result = postOrder(orderRequestJson, mockMvc);
        int resultStatus = result.getResponse().getStatus();
        int expectedStatus = 400; // Bad Request
        assertEquals(expectedStatus, resultStatus, "Expected status code 400 for missing customer ID");
    }

    @Test
    @DisplayName("Test: Create Order without restaurant ID")
    void testCreateOrderWithoutRestaurantId() throws Exception {
        // TODO: 1.2
        UUID customerID = UUID.randomUUID();
        UUID restaurantID = null;
        Order.MenuItem menuItem = Order.MenuItem.Pasta;
        String orderRequestJson = generateOrderRequestJSON(customerID, restaurantID, menuItem.toString());
        MvcResult result = postOrder(orderRequestJson, mockMvc);
        int resultStatus = result.getResponse().getStatus();
        int expectedStatus = 400;
        assertEquals(expectedStatus, resultStatus, "Expected status code 400 for missing Restaurant ID");
    }

    @Test
    @DisplayName("Test: Create Order with invalid menu item")
    void testCreateOrderWithInvalidMenuItem() throws Exception {
        // TODO: 1.2
        UUID customerID = UUID.randomUUID();
        UUID restaurantID = null;
        String menuItem = "Kir palaw";
        String orderRequestJson = generateOrderRequestJSON(customerID, restaurantID, menuItem);
        MvcResult result = postOrder(orderRequestJson, mockMvc);
        int resultStatus = result.getResponse().getStatus();
        int expectedStatus = 400;
        assertEquals(expectedStatus, resultStatus, "Expected status code 400 for invalid menu item");

    }

    @Test
    @DisplayName("Test: Create Order with valid data")
    void testCreateOrderWithValidData() throws Exception {
        // TODO: 1.2
        UUID customerID = UUID.randomUUID();
        UUID restaurantID = UUID.randomUUID();
        Order.MenuItem menuItem = Order.MenuItem.Pasta;
        String orderRequestJson = generateOrderRequestJSON(customerID, restaurantID, menuItem.toString());
        MvcResult result = postOrder(orderRequestJson, mockMvc);
        int resultStatus = result.getResponse().getStatus();
        int expectedStatus = 200;
        assertEquals(expectedStatus, resultStatus, "Expected status code 200 for valid data");
    }

    @Test
    @DisplayName("Test: Get Orders without creating any")
    void testGetOrdersWithoutCreatingAny() throws Exception {
        ArrayList<Order> orders = getOrders(mockMvc);
        int expectedLength = 0;
        int actualLength = orders.size();
        assertEquals(expectedLength, actualLength, "Expected no orders when none have been created");
    }

    @Test
    @DisplayName("Test: Process Order after creating")
    void testProcessOrders() throws Exception {
        // TODO: 1.3
        String orderRequest = generateOrderRequestJSON();
        MvcResult buildingOrder = postOrder(orderRequest, this.mockMvc);
        Order order = fromJsonString(buildingOrder.getResponse().getContentAsString(), Order.class);

        MvcResult processOrder = processOrder(order.getId(), null, this.mockMvc);
        assertEquals(200, processOrder.getResponse().getStatus());
    }

    @Test
    @DisplayName("Test: Get Orders after creating several and removing one")
    void testGetOrdersAfterCreatingSeveral() throws Exception {
        // TODO: 1.4
        List<Order> inProgress = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            String orderRequest = generateOrderRequestJSON();
            MvcResult buildingOrder = postOrder(orderRequest, this.mockMvc);
            Order order = fromJsonString(buildingOrder.getResponse().getContentAsString(), Order.class);
            assertEquals(Order.OrderStatus.IN_PROGRESS, order.getStatus());
            inProgress.add(order);
        }

        assertEquals(inProgress, getOrders(this.mockMvc));

        String queuedOrderRequest = generateOrderRequestJSON();
        MvcResult makeQueuedOrder = postOrder(queuedOrderRequest, this.mockMvc);
        Order queuedOrder = fromJsonString(makeQueuedOrder.getResponse().getContentAsString(), Order.class);
        assertEquals(Order.OrderStatus.IN_QUEUE, queuedOrder.getStatus());

        MvcResult rejectedResult = postOrder(generateOrderRequestJSON(), mockMvc);
        assertEquals(400, rejectedResult.getResponse().getStatus());

        Order toBeDeleted = inProgress.get(0);
        deleteOrder(toBeDeleted.getId(), this.mockMvc);
        ArrayList<Order> ordersAfterDelete = getOrders(this.mockMvc);
        assertFalse(ordersAfterDelete.contains(toBeDeleted));

        Order promoted = ordersAfterDelete.stream().filter(o -> o.getId().equals(queuedOrder.getId())).findFirst().orElseThrow();
        assertEquals(Order.OrderStatus.IN_PROGRESS, promoted.getStatus());
    }

    @Test
    @DisplayName("Test: Delete existing Order")
    void testDeleteExistingOrder() throws Exception {
        // TODO: 1.5
        String orderRequest = generateOrderRequestJSON();
        MvcResult makeOrder = postOrder(orderRequest, this.mockMvc);
        Order order = fromJsonString(makeOrder.getResponse().getContentAsString(), Order.class);
        assertEquals(204, deleteOrder(order.getId(), this.mockMvc).getResponse().getStatus());
    }

    @Test
    @DisplayName("Test: Delete non-existing Order")
    void testDeleteNonExistingOrder() throws Exception {
        // TODO: 1.5
        UUID random = UUID.randomUUID();
        MvcResult result = deleteOrder(random, this.mockMvc);
        assertEquals(404, result.getResponse().getStatus());
    }
}
