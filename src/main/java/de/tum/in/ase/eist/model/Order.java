package de.tum.in.ase.eist.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;

import java.time.LocalDate;
import java.util.UUID;

public class Order {

    private UUID id;

    private UUID customerId;

    private UUID restaurantID;

    private MenuItem item;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate orderedOn;

    private OrderStatus status = OrderStatus.PENDING;

    public Order() {}

    public Order(UUID id, UUID customerId, UUID restaurantID, MenuItem item, LocalDate orderedOn) {
        this.id = id;
        this.customerId = customerId;
        this.restaurantID = restaurantID;
        this.item = item;
        this.orderedOn = orderedOn;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getRestaurantID() {
        return restaurantID;
    }

    public void setRestaurantID(UUID restaurantID) {
        this.restaurantID = restaurantID;
    }

    public MenuItem getItem() {
        return item;
    }

    public void setItem(MenuItem item) {
        this.item = item;
    }

    public LocalDate getOrderedOn() {
        return orderedOn;
    }

    public void setOrderedOn(LocalDate orderedOn) {
        this.orderedOn = orderedOn;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public enum MenuItem {
        Curry, Pasta, Burger
    }

    public enum OrderStatus {
        IN_QUEUE, IN_PROGRESS, COMPLETED, PENDING;
    }

    public static class OrderRequest {
        private UUID customerId;
        private UUID restaurantId;
        private String item;

        public OrderRequest() {}

        public OrderRequest(UUID customerId, UUID restaurantId, String menuItem) {
            this.customerId = customerId;
            this.restaurantId = restaurantId;
            this.item = menuItem;
        }

        public UUID getCustomerId() {
            return customerId;
        }

        public void setCustomerId(UUID customerId) {
            this.customerId = customerId;
        }

        public UUID getRestaurantId() {
            return restaurantId;
        }

        public void setRestaurantId(UUID restaurantId) {
            this.restaurantId = restaurantId;
        }

        public String getItem() {
            return item;
        }

        public void setItem(String item) {
            this.item = item;
        }
    }
}
