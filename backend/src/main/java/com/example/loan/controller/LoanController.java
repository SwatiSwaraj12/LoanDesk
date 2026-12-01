package com.example.loan.controller;

import com.example.loan.dto.LoanRequest;
import com.example.loan.dto.LoanResponse;
import com.example.loan.dto.LoanStats;
import com.example.loan.enums.LoanStatus;
import com.example.loan.service.LoanService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {
    private final LoanService service;

    @PostMapping
    public ResponseEntity<LoanResponse> submit(@Valid @RequestBody LoanRequest request) {
        LoanResponse response = service.submit(request);
        return ResponseEntity.created(URI.create("/api/loans/" + response.id())).body(response);
    }

    @GetMapping
    public List<LoanResponse> list(@RequestParam(required = false) LoanStatus status) {
        return service.list(status);
    }

    @GetMapping("/{id}")
    public LoanResponse get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @GetMapping("/stats")
    public LoanStats stats() {
        return service.stats();
    }
}
