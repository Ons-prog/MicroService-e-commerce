package fr.insa.ms.customer_service.dao;

import fr.insa.ms.customer_service.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerDao extends JpaRepository<Customer, Long> {
}