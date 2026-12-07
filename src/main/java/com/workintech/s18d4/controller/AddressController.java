package com.workintech.s18d4.controller;

import com.workintech.s18d4.entity.Address;
import com.workintech.s18d4.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/address")
public class AddressController {

    private final AddressService addressService;

    @Autowired
    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }


    private Address findOrThrow(long id) {
        Address address = addressService.find(id);
        if (address == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Address bulunamadı: " + id);
        }
        return address;
    }


    @GetMapping
    public List<Address> findAll() {
        return addressService.findAll();
    }


    @GetMapping("/{id}")
    public Address find(@PathVariable long id) {
        return findOrThrow(id);
    }


    @PostMapping
    public Address save(@RequestBody Address address) {
        return addressService.save(address);
    }


    @PutMapping("/{id}")
    public Address update(@PathVariable long id, @RequestBody Address address) {
        findOrThrow(id);
        address.setId(id);
        return addressService.save(address);
    }


    @DeleteMapping("/{id}")
    public Address delete(@PathVariable long id) {
        findOrThrow(id);
        return addressService.delete(id);
    }
}