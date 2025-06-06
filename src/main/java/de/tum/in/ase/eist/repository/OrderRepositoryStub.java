package de.tum.in.ase.eist.repository;

import de.tum.in.ase.eist.model.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OrderRepositoryStub extends OrderRepository {

    @Override
    public List<Order> getActiveOrders(){
        return activeOrders;
    }

    @Override
    public Optional<Order> getOrderById(UUID orderId){
        return activeOrders.stream().filter(order -> order.getId().equals(orderId)).findFirst();
    }

    @Override
    public void deleteOrderById(UUID id){
        activeOrders.removeIf(order -> order.getId().equals(id));
    }

    @Override
    public void deleteOrder(Order order){
        activeOrders.remove(order);
    }

    @Override
    public long inQueueCount() {
        return activeOrders.stream().filter(order -> order.getStatus() == Order.OrderStatus.IN_QUEUE).count();
    }

    @Override
    public long inProgressCount() {
        return activeOrders.stream().filter(order -> order.getStatus() == Order.OrderStatus.IN_PROGRESS).count();
    }

    @Override
    public long completedCount() {
        return activeOrders.stream().filter(order -> order.getStatus() == Order.OrderStatus.COMPLETED).count();
    }

    @Override
    public long totalCount() {
        return activeOrders.size();
    }
}
