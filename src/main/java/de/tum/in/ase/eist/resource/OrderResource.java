package de.tum.in.ase.eist.resource;

import de.tum.in.ase.eist.model.Order;
import de.tum.in.ase.eist.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderResource {

    private final OrderService orderService;

    public OrderResource(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order.OrderRequest orderRequest) {

        try {
            var customer = orderRequest.getCustomerId();
            if (customer == null) {
                return ResponseEntity.badRequest().build();
            }

            var restaurantId = orderRequest.getRestaurantId();
            if (restaurantId == null) {
                return ResponseEntity.badRequest().build();
            }
            Order.MenuItem item = Order.MenuItem.valueOf(orderRequest.getItem());

            Order order = new Order(
                    UUID.randomUUID(),
                    orderRequest.getCustomerId(),
                    orderRequest.getRestaurantId(),
                    item,
                    LocalDate.now()
            );

            return ResponseEntity.ok(orderService.createOrder(order));

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/process/{id}")
    public ResponseEntity<Order>processOrder(@PathVariable("id") UUID id){
        Order order = orderService.getOrderById(id);
        if (order == null){
            return ResponseEntity.notFound().build();
        }
        Order response = orderService.processOrder(order);
        if (response == null){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(response);
    }




    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
        Order existingOrder = orderService.getOrderById(id);
        if (existingOrder == null) {
            return ResponseEntity.notFound().build();
        }
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }


}
