package com.food.menu;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Queries : GET  /menu, GET /menu/{id}
 * Actions : POST /menu, PATCH /menu/{id}/availability
 * (Derived from the Jobs-To-Be-Done in docs/02-seeds-actors-jtbd.md)
 */
@RestController
@RequestMapping("/menu")
@CrossOrigin
public class MenuController {

    private final MenuItemRepository repository;

    public MenuController(MenuItemRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MenuItem> getMenu() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuItem> getItem(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem addItem(@RequestBody MenuItem item) {
        item.setId(null);
        return repository.save(item);
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<MenuItem> setAvailability(@PathVariable Long id, @RequestParam boolean available) {
        return repository.findById(id)
                .map(item -> {
                    item.setAvailable(available);
                    return ResponseEntity.ok(repository.save(item));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
