package fr.insa.ms.order.dao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import fr.insa.ms.order.model.Order;
import fr.insa.ms.order.model.OrderStatus;

public interface OrderDao extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);
}