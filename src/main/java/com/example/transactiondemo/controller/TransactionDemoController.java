package com.example.transactiondemo.controller;

import com.example.transactiondemo.entity.Account;
import com.example.transactiondemo.service.TransactionDemoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionDemoController {

    private final TransactionDemoService transactionDemoService;

    @PostMapping("/setup")
    public ResponseEntity<String> setupTestData() {
        transactionDemoService.createTestAccounts();
        return ResponseEntity.ok("Test accounts created successfully");
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<Account>> getAllAccounts() {
        List<Account> accounts = transactionDemoService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<Account> getAccount(@PathVariable String accountNumber) {
        Account account = transactionDemoService.readCommittedDemo(accountNumber);
        if (account != null) {
            return ResponseEntity.ok(account);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/isolation/read-uncommitted/{accountNumber}")
    public ResponseEntity<Account> readUncommitted(@PathVariable String accountNumber) {
        Account account = transactionDemoService.readUncommittedDemo(accountNumber);
        if (account != null) {
            return ResponseEntity.ok(account);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/isolation/read-committed/{accountNumber}")
    public ResponseEntity<Account> readCommitted(@PathVariable String accountNumber) {
        Account account = transactionDemoService.readCommittedDemo(accountNumber);
        if (account != null) {
            return ResponseEntity.ok(account);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/isolation/repeatable-read/{accountNumber}")
    public ResponseEntity<Account> repeatableRead(@PathVariable String accountNumber) {
        Account account = transactionDemoService.repeatableReadDemo(accountNumber);
        if (account != null) {
            return ResponseEntity.ok(account);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/isolation/serializable/{accountNumber}")
    public ResponseEntity<Account> serializable(@PathVariable String accountNumber) {
        Account account = transactionDemoService.serializableDemo(accountNumber);
        if (account != null) {
            return ResponseEntity.ok(account);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/transfer/pessimistic")
    public ResponseEntity<Account> transferWithPessimisticLock(@RequestBody Map<String, Object> request) {
        try {
            String fromAccount = (String) request.get("fromAccount");
            String toAccount = (String) request.get("toAccount");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            
            Account result = transactionDemoService.transferWithPessimisticLock(fromAccount, toAccount, amount);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error in pessimistic lock transfer: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/transfer/optimistic")
    public ResponseEntity<Account> transferWithOptimisticLock(@RequestBody Map<String, Object> request) {
        try {
            String fromAccount = (String) request.get("fromAccount");
            String toAccount = (String) request.get("toAccount");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            
            Account result = transactionDemoService.transferWithOptimisticLock(fromAccount, toAccount, amount);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error in optimistic lock transfer: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/demo/dirty-read/{accountNumber}")
    public ResponseEntity<String> dirtyReadDemo(@PathVariable String accountNumber) {
        try {
            // Start the demo in a separate thread to allow concurrent access
            new Thread(() -> {
                try {
                    transactionDemoService.dirtyReadDemo(accountNumber);
                } catch (Exception e) {
                    log.error("Error in dirty read demo: {}", e.getMessage());
                }
            }).start();
            
            return ResponseEntity.ok("Dirty read demo started. Check logs for details.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error starting dirty read demo: " + e.getMessage());
        }
    }

    @PostMapping("/demo/non-repeatable-read/{accountNumber}")
    public ResponseEntity<String> nonRepeatableReadDemo(@PathVariable String accountNumber) {
        try {
            new Thread(() -> {
                try {
                    transactionDemoService.nonRepeatableReadDemo(accountNumber);
                } catch (Exception e) {
                    log.error("Error in non-repeatable read demo: {}", e.getMessage());
                }
            }).start();
            
            return ResponseEntity.ok("Non-repeatable read demo started. Check logs for details.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error starting non-repeatable read demo: " + e.getMessage());
        }
    }

    @PostMapping("/demo/phantom-read")
    public ResponseEntity<String> phantomReadDemo() {
        try {
            new Thread(() -> {
                try {
                    transactionDemoService.phantomReadDemo();
                } catch (Exception e) {
                    log.error("Error in phantom read demo: {}", e.getMessage());
                }
            }).start();
            
            return ResponseEntity.ok("Phantom read demo started. Check logs for details.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error starting phantom read demo: " + e.getMessage());
        }
    }

    @PutMapping("/accounts/{accountNumber}/balance")
    public ResponseEntity<Account> updateBalance(@PathVariable String accountNumber, 
                                               @RequestBody Map<String, Object> request) {
        try {
            BigDecimal newBalance = new BigDecimal(request.get("balance").toString());
            Account updatedAccount = transactionDemoService.updateBalance(accountNumber, newBalance);
            return ResponseEntity.ok(updatedAccount);
        } catch (Exception e) {
            log.error("Error updating balance: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "message", "Transaction Demo Service is running"));
    }
} 