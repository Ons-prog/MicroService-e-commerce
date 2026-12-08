package fr.insa.ms.order.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity                        // cette classe correspond à une table
@Table(name = "orders")  


public class Order {

    @Id                                                   // c'est la clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // MySQL choisit le numéro (1, 2, 3...)

   
    private Long id;
    private Long customerId;
    private Long articleId;
    private int quantity;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    
    public Order() {
    }

    public Order(Long id, Long customerId, Long articleId, int quantity, OrderStatus status) {
        this.id = id;
        this.customerId = customerId;
        this.articleId = articleId;
        this.quantity = quantity;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    

}
