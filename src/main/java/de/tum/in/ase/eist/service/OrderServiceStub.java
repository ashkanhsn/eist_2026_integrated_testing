package de.tum.in.ase.eist.service;

import de.tum.in.ase.eist.model.Order;
import de.tum.in.ase.eist.repository.OrderRepositoryStub;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceStub extends OrderService {
    
    public OrderServiceStub() {
        super();
        setOrderRepository(new OrderRepositoryStub());
    }

    @Override
    public Order createOrder(Order order) {
        getOrderRepository().save(order);
        return order;
    }

    @Override
    public void deleteOrder(UUID orderId) {
        getOrderRepository().deleteOrderById(orderId);

    }

    @Override
    public List<Order> getAllOrders() {
        return getOrderRepository().getActiveOrders();
    }

    @Override
    public Order getOrderById(UUID uuid) {
        return getOrderRepository().getOrderById(uuid).orElse(null);
    }

}
