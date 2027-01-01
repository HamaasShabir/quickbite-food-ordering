package com.food.order.query;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.food.order.domain.OrderEvent;
import com.food.order.domain.OrderEventRepository;

/** QUERY side of CQRS: only reads, never changes state (except rebuilding the projection). */
@Service
public class OrderQueryService {

    private final OrderViewRepository views;
    private final OrderEventRepository events;
    private final OrderProjector projector;

    public OrderQueryService(OrderViewRepository views, OrderEventRepository events, OrderProjector projector) {
        this.views = views;
        this.events = events;
        this.projector = projector;
    }

    public List<OrderView> allOrders() {
        return views.findAll();
    }

    public OrderView getOrder(String orderId) {
        return views.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));
    }

    public List<OrderEvent> history(String orderId) {
        List<OrderEvent> list = events.findByOrderIdOrderByIdAsc(orderId);
        if (list.isEmpty()) {
            throw new NoSuchElementException("Order not found: " + orderId);
        }
        return list;
    }

    /** Proof of event sourcing: delete the read model and rebuild it purely from events. */
    @Transactional
    public int rebuildReadModel() {
        views.deleteAll();
        views.flush();
        List<OrderEvent> all = events.findAllByOrderByIdAsc();
        all.forEach(projector::apply);
        return all.size();
    }
}
