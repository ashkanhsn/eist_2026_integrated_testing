package de.tum.in.ase.eist.service;

import de.tum.in.ase.eist.model.Order;
import de.tum.in.ase.eist.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private OrderRepository orderRepository;
    private int maxCapacity = 3; // Maximum size of orders that can be attended at the same time
    private int maxQueueSize = 1; // Maximum size of the queue
    public OrderService() {
        this.orderRepository = new OrderRepository();
    }

    public OrderService(int maxCapacity, int maxQueueSize) {
        this.orderRepository = new OrderRepository();
        this.maxCapacity = maxCapacity;
        this.maxQueueSize = maxQueueSize;
    }

    public Order createOrder(Order order){
        if (orderRepository.getOrderById(order.getId()).isPresent()) {
            throw new IllegalArgumentException("Order already exists");
        }
        if (orderRepository.inProgressCount() >= maxCapacity) {
            if (orderRepository.inQueueCount() >= maxQueueSize) {
                throw new IllegalArgumentException("Queue is full, cannot add more orders");
            }
            order.setStatus(Order.OrderStatus.IN_QUEUE);
        }else{
            order.setStatus(Order.OrderStatus.IN_PROGRESS);
        }

        orderRepository.save(order);
        return order;
    }
    public Order processOrder(Order order){
        switch(order.getStatus()){
            case IN_QUEUE:
                order.setStatus(Order.OrderStatus.IN_PROGRESS);
                orderRepository.save(order);
                break;
            case IN_PROGRESS:
                order.setStatus(Order.OrderStatus.COMPLETED);
                orderRepository.save(order);
                break;
            case COMPLETED:
                orderRepository.archiveOrder(order);
                break;
            case PENDING:
                order.setStatus(Order.OrderStatus.IN_QUEUE);
                orderRepository.save(order);
                break;
            default:
                return null;
        }
        return order;
    }

    public void deleteOrder(UUID orderId){
        Order order = getOrderById(orderId);
        if (order != null) {
            orderRepository.deleteOrder(order);
            if (order.getStatus() == Order.OrderStatus.IN_PROGRESS) {
                orderRepository.getActiveOrders().stream().filter(
                        o -> o.getStatus() == Order.OrderStatus.IN_QUEUE
                ).findFirst().ifPresent(o -> o.setStatus(Order.OrderStatus.IN_PROGRESS));
            }
        } else {
            throw new IllegalArgumentException("Order not found");
        }
    }

    public List<Order>getAllOrders(){
        return orderRepository.getActiveOrders();
    }


    public Order getOrderById(UUID uuid) {
        return orderRepository.getOrderById(uuid).orElse(null);
    }

    public void setOrderRepository(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderRepository getOrderRepository() {
        return orderRepository;
    }
}
