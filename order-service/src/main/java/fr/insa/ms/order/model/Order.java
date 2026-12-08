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

   
    private long id;
    private long customerId;
    private long articleId;
    private int quantity;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    
    public Order() {
    }

    public Order(long id, long customerId, long articleId, int quantity, OrderStatus status) {
        this.id = id;
        this.customerId = customerId;
        this.articleId = articleId;
        this.quantity = quantity;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getArticleId() {
        return articleId;
    }

    public void setArticleId(long articleId) {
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
