package fr.insa.ms.customer_service.controller;

import fr.insa.ms.customer_service.dao.CustomerDao;
import fr.insa.ms.customer_service.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerResource {

    @Autowired
    private CustomerDao customerDao;

    @GetMapping
    public List<Customer> getAll() {
        return customerDao.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getOne(@PathVariable("id") Long id) {
        return customerDao.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Customer add(@RequestBody Customer customer) {
        customer.setId(null);
        return customerDao.save(customer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable("id") Long id, @RequestBody Customer customer) {
        if (!customerDao.existsById(id)) {
            return ResponseEntity.notFound().build();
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
        return ResponseEntity.noContent().build();
    }
}