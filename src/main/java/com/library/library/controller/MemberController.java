package com.library.library.controller;

import com.library.library.dto.LoanResponse;
import com.library.library.dto.MemberRequest;
import com.library.library.dto.MemberResponse;
import com.library.library.service.LoanService;
import com.library.library.service.MemberService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService members;
    private final LoanService loans;

    public MemberController(MemberService members, LoanService loans) {
        this.members = members;
        this.loans = loans;
    }

    @GetMapping
    public List<MemberResponse> findAll() {
        return members.findAll();
    }

    @GetMapping("/{id}")
    public MemberResponse findById(@PathVariable("id") Long id) {
        return members.findById(id);
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(members.create(request));
    }

    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable("id") Long id, @Valid @RequestBody MemberRequest request) {
        return members.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        members.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/loans")
    public List<LoanResponse> findLoans(@PathVariable("id") Long id) {
        return loans.findByMember(id);
    }
}
