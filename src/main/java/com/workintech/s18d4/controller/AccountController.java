package com.workintech.s18d4.controller;

import com.workintech.s18d4.dto.AccountResponse;
import com.workintech.s18d4.dto.CustomerResponse;
import com.workintech.s18d4.entity.Account;
import com.workintech.s18d4.entity.Customer;
import com.workintech.s18d4.service.AccountService;
import com.workintech.s18d4.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping({"/account", "/accounts"})
public class AccountController {

    private final AccountService accountService;
    private final CustomerService customerService;

    @Autowired
    public AccountController(AccountService accountService, CustomerService customerService) {
        this.accountService = accountService;
        this.customerService = customerService;
    }

    private AccountResponse toResponse(Account account) {
        Customer customer = account.getCustomer();
        CustomerResponse customerResponse = (customer == null) ? null
                : new CustomerResponse(customer.getId(), customer.getEmail(), customer.getSalary());
        return new AccountResponse(account.getId(), account.getAccountName(),
                account.getMoneyAmount(), customerResponse);
    }

    private Customer findCustomerOrThrow(long customerId) {
        Customer customer = customerService.find(customerId);
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer bulunamadı: " + customerId);
        }
        return customer;
    }

    private Account findAccountOrThrow(long id) {
        Account account = accountService.find(id);
        if (account == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account bulunamadı: " + id);
        }
        return account;
    }

    @GetMapping
    public List<AccountResponse> findAll() {
        return accountService.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public AccountResponse find(@PathVariable long id) {
        return toResponse(findAccountOrThrow(id));
    }

    @PostMapping("/{customerId}")
    public AccountResponse save(@PathVariable long customerId, @RequestBody Account account) {
        Customer customer = findCustomerOrThrow(customerId);
        account.setCustomer(customer);
        return toResponse(accountService.save(account));
    }

    @PutMapping("/{customerId}")
    public AccountResponse update(@PathVariable long customerId, @RequestBody Account account) {
        Customer customer = findCustomerOrThrow(customerId);
        account.setCustomer(customer);
        return toResponse(accountService.save(account));
    }

    @DeleteMapping("/{id}")
    public AccountResponse delete(@PathVariable long id) {
        Account account = findAccountOrThrow(id);
        accountService.delete(id);
        return toResponse(account);
    }
}
