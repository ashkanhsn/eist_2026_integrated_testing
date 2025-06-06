package de.tum.in.ase.eist.repository;

import de.tum.in.ase.eist.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OrderRepository {

    protected List<Order> activeOrders = new ArrayList<>();
    protected List<Order> orderArchive = new ArrayList<>();

    public void save(Order order) {
        if (activeOrders == null) {
            activeOrders = new ArrayList<>();
        }
        if (activeOrders.stream().filter(order1 -> order1.getId().equals(order.getId())).findFirst().isEmpty()) {
            activeOrders.add(order);
        } else {
            activeOrders.replaceAll(order1 -> (order1.getId().equals(order.getId()) ? order : order1));
        }
    }

    public List<Order> getActiveOrders() {
        return activeOrders;
    }
    public List<Order>getOrderArchive(){
        return orderArchive;
    }

    public Optional<Order> getOrderById(UUID orderId) {
        return activeOrders.stream().filter(order -> order.getId().equals(orderId)).findFirst();
    }

    public void archiveOrder(Order order) {
        activeOrders.remove(order);
        orderArchive.add(order);
    }

    public long inQueueCount() {
        return activeOrders.size();
    }

    public long inProgressCount() {
        return activeOrders.size();
    }

    public long completedCount() {
        return activeOrders.size();
    }

    public long totalCount() {
        return activeOrders.size();
    }

    public void deleteOrderById(UUID id) {
        activeOrders.removeIf(order -> order.getId().equals(id));
    }

    public void deleteOrder(Order order) {
        activeOrders.remove(order);
    }

}
