package com.library.library.controller;

import com.library.library.dto.LoanRequest;
import com.library.library.dto.LoanResponse;
import com.library.library.service.LoanService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanService loans;

    public LoanController(LoanService loans) {
        this.loans = loans;
    }

    @GetMapping
    public List<LoanResponse> findAll() {
        return loans.findAll();
    }

    @GetMapping("/{id}")
    public LoanResponse findById(@PathVariable("id") Long id) {
        return loans.findById(id);
    }

    @PostMapping
    public ResponseEntity<LoanResponse> create(@Valid @RequestBody LoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loans.create(request));
    }

    @PutMapping("/{id}/return")
    public LoanResponse returnLoan(@PathVariable("id") Long id) {
        return loans.returnLoan(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        loans.delete(id);
        return ResponseEntity.noContent().build();
    }
}
