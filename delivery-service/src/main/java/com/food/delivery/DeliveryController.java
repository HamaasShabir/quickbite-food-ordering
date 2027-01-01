package com.food.delivery;

import java.time.Instant;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/deliveries")
@CrossOrigin
public class DeliveryController {

    private static final Logger log = LoggerFactory.getLogger(DeliveryController.class);
    private static final List<String> DRIVERS = List.of("Ravi", "Aman", "Priya", "Sneha", "Karan");

    private final DeliveryRepository repository;
    private final OrderClient orderClient;
    private final Random random = new Random();

    public DeliveryController(DeliveryRepository repository, OrderClient orderClient) {
        this.repository = repository;
        this.orderClient = orderClient;
    }

    /** ACTION: assign a driver to an order (called by order-service). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Delivery assign(@RequestBody DeliveryRequest request) {
        Delivery d = new Delivery();
        d.setOrderId(request.orderId());
        d.setAddress(request.address());
        d.setDriver(DRIVERS.get(random.nextInt(DRIVERS.size())));
        d.setStatus("ASSIGNED");
        d.setAssignedAt(Instant.now());
        return repository.save(d);
    }

    /** QUERY: list all deliveries. */
    @GetMapping
    public List<Delivery> all() {
        return repository.findAll();
    }

    /** ACTION: driver marks the delivery complete; order-service is informed. */
    @PostMapping("/{id}/complete")
    public ResponseEntity<Delivery> complete(@PathVariable Long id) {
        return repository.findById(id).map(d -> {
            d.setStatus("DELIVERED");
            d.setDeliveredAt(Instant.now());
            repository.save(d);
            try {
                orderClient.notifyDelivered(d.getOrderId());
            } catch (Exception e) {
                log.warn("Could not notify order-service for {}: {}", d.getOrderId(), e.getMessage());
            }
            return ResponseEntity.ok(d);
        }).orElse(ResponseEntity.notFound().build());
    }
}
