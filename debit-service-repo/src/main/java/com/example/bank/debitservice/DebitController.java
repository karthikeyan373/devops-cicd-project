package com.example.bank.debitservice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debit")
public class DebitController {
    @GetMapping("/card")
    public Map<String, Object> card() {
        return Map.of(
            "cardLabel", "Demo Debit",
            "last4", "4242",
            "status", "ACTIVE",
            "availableBalance", new BigDecimal("4200.00"),
            "currency", "INR"
        );
    }

    @GetMapping("/transactions")
    public Map<String, Object> transactions() {
        return Map.of("items", List.of(
            Map.of("id", "DB-DEMO-001", "description", "Demo debit transaction",
                   "amount", new BigDecimal("250.00"), "currency", "INR")
        ));
    }
}
