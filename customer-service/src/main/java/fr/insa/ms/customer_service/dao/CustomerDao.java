package fr.insa.ms.customer_service.dao;

import fr.insa.ms.customer_service.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerDao extends JpaRepository<Customer, Long> {

    // Spring génère la requête tout seul à partir du nom de la méthode
    Optional<Customer> findByEmail(String email);
}