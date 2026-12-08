package fr.insa.ms.customer_service.controller;

import fr.insa.ms.customer_service.dao.CustomerDao;
import fr.insa.ms.customer_service.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/customers")
public class CustomerResource {

    @Autowired
    private CustomerDao customerDao;

    @GetMapping
    public List<Customer> getAll() {
        return customerDao.findAll();
    }

    // Utilisé par order-service pour vérifier qu'un client existe (200 ou 404)
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getOne(@PathVariable("id") Long id) {
        return customerDao.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Customer> add(@RequestBody Customer customer) {
        if (customer.getEmail() == null || customer.getEmail().isBlank()) {
            return ResponseEntity.badRequest().build();                  // 400
        }
        if (customerDao.findByEmail(customer.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();   // 409
        }
        customer.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(customerDao.save(customer)); // 201
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable("id") Long id, @RequestBody Customer customer) {
        if (!customerDao.existsById(id)) {
            return ResponseEntity.notFound().build();                    // 404
        }
        if (customer.getEmail() == null || customer.getEmail().isBlank()) {
            return ResponseEntity.badRequest().build();                  // 400
        }
        Optional<Customer> other = customerDao.findByEmail(customer.getEmail());
        if (other.isPresent() && !other.get().getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();   // 409 : email pris par un autre client
        }
        customer.setId(id);
        return ResponseEntity.ok(customerDao.save(customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        if (!customerDao.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        customerDao.deleteById(id);
        return ResponseEntity.noContent().build();                       // 204
    }
}