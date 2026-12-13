package fr.insa.ms.order.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import fr.insa.ms.order.dao.OrderDao;
import fr.insa.ms.order.model.Order;
import fr.insa.ms.order.model.OrderStatus;

@RestController
@RequestMapping("/orders")
public class OrderResource {

    @Autowired
    private OrderDao orderDao;

    // Liste de toutes les commandes
    @GetMapping
    public List<Order> getAllOrders() {
        return orderDao.findAll();
    }

    // Une commande par son id
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable("id") Long id) {
        Order order = orderDao.findById(id).orElse(null);
        if (order == null) {
            return ResponseEntity.notFound().build();      // 404
        }
        return ResponseEntity.ok(order);                   // 200
    }

    // Commandes ayant un statut donné (appelé par inventory-service)
    @GetMapping("/status/{status}")
    public List<Order> getOrdersByStatus(@PathVariable("status") OrderStatus status) {
        return orderDao.findByStatus(status);
    }

    // Création d'une commande
    @PostMapping
    public ResponseEntity<Order> addOrder(@RequestBody Order order) {
        if (order.getQuantity() <= 0) {
            return ResponseEntity.badRequest().build();    // 400
        }
        order.setId(null);                                  
        order.setStatus(OrderStatus.VALIDEE);              
        Order saved = orderDao.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);   // 201
    }

    // Modification d'une commande
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable("id") Long id, @RequestBody Order newOrder) {
        Order order = orderDao.findById(id).orElse(null);
        if (order == null) {
            return ResponseEntity.notFound().build();      // 404
        }
        // on garde le statut actuel, on change seulement ces champs
        order.setCustomerId(newOrder.getCustomerId());
        order.setArticleId(newOrder.getArticleId());
        order.setQuantity(newOrder.getQuantity());
        Order saved = orderDao.save(order);
        return ResponseEntity.ok(saved);                   // 200
    }

    // Suppression d'une commande
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable("id") Long id) {
        if (!orderDao.existsById(id)) {
            return ResponseEntity.notFound().build();      // 404
        }
        orderDao.deleteById(id);
        return ResponseEntity.noContent().build();         // 204
    }
}