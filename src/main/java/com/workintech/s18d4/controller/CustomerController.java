package com.workintech.s18d4.controller;

import com.workintech.s18d4.dto.CustomerResponse;
import com.workintech.s18d4.entity.Customer;
import com.workintech.s18d4.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.support.CustomSQLExceptionTranslatorRegistrar;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping({"/customer", "/customers"})
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getEmail(), customer.getSalary());
    }

    private Customer findOrThrow(long id) {
        Customer customer =customerService.find(id);
        if(customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer bulunamadı: " + id);
        }
        return customer;
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return customerService.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse find(@PathVariable long id) {
        return toResponse(findOrThrow(id));
    }

    @PostMapping
    public CustomerResponse save(@RequestBody Customer customer) {
        return toResponse(customerService.save(customer));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable long id, @RequestBody Customer customer) {
        Customer existing = findOrThrow(id);
        existing.setFirstName(customer.getFirstName());
        existing.setLastName(customer.getLastName());
        existing.setEmail(customer.getEmail());
        existing.setSalary(customer.getSalary());
        if (customer.getAddress() != null) {
            existing.setAddress(customer.getAddress());
        }
        return toResponse(customerService.save(existing));
    }

    @DeleteMapping("/{id}")
    public CustomerResponse delete(@PathVariable long id) {
        findOrThrow(id);
        return toResponse(customerService.delete(id));
    }
}
