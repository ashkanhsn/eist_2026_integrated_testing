package de.tum.in.ase.eist;

import de.tum.in.ase.eist.model.Order;
import de.tum.in.ase.eist.repository.OrderRepository;
import de.tum.in.ase.eist.repository.OrderRepositoryStub;
import de.tum.in.ase.eist.resource.OrderResource;
import de.tum.in.ase.eist.service.OrderService;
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
import java.util.ArrayList;
import java.util.Random;
import java.util.UUID;

import static de.tum.in.ase.eist.TestUtils.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = RestaurantApplication.class)
@AutoConfigureMockMvc
public class SecondIterationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    private MockWebServer mockWebServer;
    private OrderService orderService;
    private OrderResource orderResource;
    private OrderRepository orderRepository;
    private int capacity = 2;
    private int queue = 1;

    @BeforeEach
    public void setUp() throws IOException {
        // TODO: 2.1
    }

    @AfterEach
    public void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    @DisplayName("Test: Get Orders after creating several and removing various")
    public void testGetOrdersAfterCreatingAndRemoving() {
        try {
            ArrayList<Order> orders = new ArrayList<>();
            // Create a few valid orders
            for (int i = 0; i < capacity + queue; i++) {
                String orderRequestJson = generateOrderRequestJSON();
                MvcResult result = postOrder(orderRequestJson, mockMvc);
                Order createdOrder = fromJsonString(result.getResponse().getContentAsString(), Order.class);
                orders.add(createdOrder);
            }
            ArrayList<Order> ordersStored = getOrders(mockMvc);
            // Verify that there is the same orders in both
            for (Order order : orders) {
                boolean orderExists = ordersStored.stream().anyMatch(o -> o.getId().equals(order.getId()));
                assertTrue(orderExists, "Expected the created order to exist in the list of orders");
            }
            // Delete the same as the queue size
            for (int i = 0; i < queue; i++) {
                deleteOrder(orders.get(new Random().nextInt(orders.size())).getId(), mockMvc);
            }
            // Verify that there is no orders in the queue
            ordersStored = getOrders(mockMvc);
            long queueSize = ordersStored.stream()
                    .filter(o -> o.getStatus().equals(Order.OrderStatus.IN_QUEUE))
                    .count();
            assertEquals(0, queueSize, "There should be no in-queue orders after deletion");
        } catch (Exception e) {
            fail("Failed to create or delete orders: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test: Create more data than in capacity")
    public void testCreateMoreDataThanCapacity() {
        // TODO: 2.2
    }

    @Test
    @DisplayName("Test: Delete Order in-progress when queue is not empty")
    public void testDeleteInProgressOrderWhenQueueIsNotEmpty() {
        // TODO: 2.3
    }

    @Test
    @DisplayName("Test: Process Order in progress until completed and archived")
    void testProcessOrders() throws Exception {
        // TODO: 2.4
    }

    @Test
    @DisplayName("Test: Process queued order until archived")
    void testProcessQueuedOrderUntilArchived() throws Exception {
        // TODO: 2.4
    }
}
