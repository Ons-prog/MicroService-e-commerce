package fr.insa.ms.order.model;

public class Order {
    private int id;
    private int customerId;
    private int articleId;
    private int quantity;
    private OrderStatus status;
    
    public Order() {
    }

    public Order(int id, int customerId, int articleId, int quantity, OrderStatus status) {
        this.id = id;
        this.customerId = customerId;
        this.articleId = articleId;
        this.quantity = quantity;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustumerId(int customerId) {
        this.customerId = customerId;
    }

    public int getArticleId() {
        return articleId;
    }

    public void setArticleId(int articleId) {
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
