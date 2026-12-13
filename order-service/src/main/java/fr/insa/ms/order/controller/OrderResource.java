package fr.insa.ms.order.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import fr.insa.ms.order.dao.OrderDao;
import fr.insa.ms.order.model.Order;
import fr.insa.ms.order.model.OrderStatus;

import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import org.springframework.beans.factory.annotation.Value;
import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/orders")
public class OrderResource {

    @Autowired
    private OrderDao orderDao;

    @Autowired
    @SuppressWarnings("removal")
    private RestTemplate restTemplate;  

    // paramètres BDD reçus du config-service
    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUser;

    @PostConstruct
    public void showDbConfig() {
        System.out.println("[order-service] BDD : " + dbUrl + " | utilisateur : " + dbUser);
    }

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

    // Vérification du stock : on pose la question à inventory-service
    @GetMapping("/check-stock/{articleId}/{qty}")
    public Boolean checkStock(@PathVariable("articleId") Long articleId, @PathVariable("qty") int qty) {
        String url = "http://inventory-service/inventory/articles/" + articleId + "/check/" + qty;
        return restTemplate.getForObject(url, Boolean.class);
    }


    // Création d'une commande : on demande à inventory-service de réserver le stock
    @PostMapping
    public ResponseEntity<Order> addOrder(@RequestBody Order order) {
        if (order.getQuantity() <= 0) {
            return ResponseEntity.badRequest().build();    // 400
        }

        // le client existe-t-il ? (appel à customer-service)
        try {
            restTemplate.getForObject("http://customer-service/customers/" + order.getCustomerId(), String.class);
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.badRequest().build();    // 400 : client inconnu
        }

        // l'article existe-t-il ? (appel à inventory-service)
        try {
            restTemplate.getForObject("http://inventory-service/inventory/articles/" + order.getArticleId(), String.class);
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.badRequest().build();    // 400 : article inconnu
        }

        // appel à inventory-service (par son nom Eureka)
        String url = "http://inventory-service/inventory/articles/"
                + order.getArticleId() + "/reserve/" + order.getQuantity();
        Boolean reserved = restTemplate.exchange(url, HttpMethod.PUT, null, Boolean.class).getBody();

        // stock réservé -> VALIDEE, sinon -> EN_ATTENTE_APPRO
        if (reserved != null && reserved) {
            order.setStatus(OrderStatus.VALIDEE);
        } else {
            order.setStatus(OrderStatus.EN_ATTENTE_APPRO);
        }

        order.setId(null);
        Order saved = orderDao.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);   // 201
    }


    // Modification d'une commande (seulement si elle est encore en attente)
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable("id") Long id, @RequestBody Order newOrder) {
        Order order = orderDao.findById(id).orElse(null);
        if (order == null) {
            return ResponseEntity.notFound().build();                   // 404
        }
        if (order.getStatus() == OrderStatus.VALIDEE) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();  // 409 : stock déjà réservé
        }
        if (newOrder.getQuantity() <= 0) {
            return ResponseEntity.badRequest().build();                 // 400
        }
        // on garde le statut actuel, on change seulement ces champs
        order.setCustomerId(newOrder.getCustomerId());
        order.setArticleId(newOrder.getArticleId());
        order.setQuantity(newOrder.getQuantity());
        Order saved = orderDao.save(order);
        return ResponseEntity.ok(saved);                                // 200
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