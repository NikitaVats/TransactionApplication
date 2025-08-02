package com.example.transactiondemo.service;

import com.example.transactiondemo.entity.Account;
import com.example.transactiondemo.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionDemoService {

    private final AccountRepository accountRepository;

    // READ UNCOMMITTED - Lowest isolation level
    @Transactional(isolation = Isolation.READ_UNCOMMITTED)
    public Account readUncommittedDemo(String accountNumber) {
        log.info("READ UNCOMMITTED: Reading account {}", accountNumber);
        Optional<Account> account = accountRepository.findByAccountNumber(accountNumber);
        return account.orElse(null);
    }

    // READ COMMITTED - Default isolation level
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Account readCommittedDemo(String accountNumber) {
        log.info("READ COMMITTED: Reading account {}", accountNumber);
        Optional<Account> account = accountRepository.findByAccountNumber(accountNumber);
        return account.orElse(null);
    }

    // REPEATABLE READ - Prevents non-repeatable reads
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Account repeatableReadDemo(String accountNumber) {
        log.info("REPEATABLE READ: Reading account {}", accountNumber);
        Optional<Account> account = accountRepository.findByAccountNumber(accountNumber);
        return account.orElse(null);
    }

    // SERIALIZABLE - Highest isolation level
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Account serializableDemo(String accountNumber) {
        log.info("SERIALIZABLE: Reading account {}", accountNumber);
        Optional<Account> account = accountRepository.findByAccountNumber(accountNumber);
        return account.orElse(null);
    }

    // Pessimistic Locking Demo
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Account transferWithPessimisticLock(String fromAccount, String toAccount, BigDecimal amount) {
        log.info("PESSIMISTIC LOCK: Transferring {} from {} to {}", amount, fromAccount, toAccount);
        
        Optional<Account> fromAccountOpt = accountRepository.findByAccountNumberWithPessimisticLock(fromAccount);
        Optional<Account> toAccountOpt = accountRepository.findByAccountNumberWithPessimisticLock(toAccount);
        
        if (fromAccountOpt.isPresent() && toAccountOpt.isPresent()) {
            Account from = fromAccountOpt.get();
            Account to = toAccountOpt.get();
            
            if (from.getBalance().compareTo(amount) >= 0) {
                from.setBalance(from.getBalance().subtract(amount));
                to.setBalance(to.getBalance().add(amount));
                
                accountRepository.save(from);
                accountRepository.save(to);
                
                log.info("PESSIMISTIC LOCK: Transfer completed successfully");
                return from;
            } else {
                log.error("PESSIMISTIC LOCK: Insufficient funds");
                throw new RuntimeException("Insufficient funds");
            }
        }
        
        throw new RuntimeException("Account not found");
    }

    // Optimistic Locking Demo
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Account transferWithOptimisticLock(String fromAccount, String toAccount, BigDecimal amount) {
        log.info("OPTIMISTIC LOCK: Transferring {} from {} to {}", amount, fromAccount, toAccount);
        
        Optional<Account> fromAccountOpt = accountRepository.findByAccountNumberWithOptimisticLock(fromAccount);
        Optional<Account> toAccountOpt = accountRepository.findByAccountNumberWithOptimisticLock(toAccount);
        
        if (fromAccountOpt.isPresent() && toAccountOpt.isPresent()) {
            Account from = fromAccountOpt.get();
            Account to = toAccountOpt.get();
            
            if (from.getBalance().compareTo(amount) >= 0) {
                from.setBalance(from.getBalance().subtract(amount));
                to.setBalance(to.getBalance().add(amount));
                
                accountRepository.save(from);
                accountRepository.save(to);
                
                log.info("OPTIMISTIC LOCK: Transfer completed successfully");
                return from;
            } else {
                log.error("OPTIMISTIC LOCK: Insufficient funds");
                throw new RuntimeException("Insufficient funds");
            }
        }
        
        throw new RuntimeException("Account not found");
    }

    // Dirty Read Demo
    @Transactional(isolation = Isolation.READ_UNCOMMITTED)
    public void dirtyReadDemo(String accountNumber) {
        log.info("DIRTY READ DEMO: Starting transaction for account {}", accountNumber);
        Optional<Account> account = accountRepository.findByAccountNumber(accountNumber);
        if (account.isPresent()) {
            log.info("DIRTY READ DEMO: Current balance: {}", account.get().getBalance());
            // Simulate some processing time
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            log.info("DIRTY READ DEMO: After processing, balance: {}", account.get().getBalance());
        }
    }

    // Non-repeatable Read Demo
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void nonRepeatableReadDemo(String accountNumber) {
        log.info("NON-REPEATABLE READ DEMO: Starting transaction for account {}", accountNumber);
        
        // First read
        Optional<Account> account1 = accountRepository.findByAccountNumber(accountNumber);
        if (account1.isPresent()) {
            log.info("NON-REPEATABLE READ DEMO: First read - balance: {}", account1.get().getBalance());
        }
        
        // Simulate some processing time
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Second read
        Optional<Account> account2 = accountRepository.findByAccountNumber(accountNumber);
        if (account2.isPresent()) {
            log.info("NON-REPEATABLE READ DEMO: Second read - balance: {}", account2.get().getBalance());
        }
    }

    // Phantom Read Demo
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void phantomReadDemo() {
        log.info("PHANTOM READ DEMO: Starting transaction");
        
        // First count
        List<Account> accounts1 = accountRepository.findAll();
        log.info("PHANTOM READ DEMO: First count - {} accounts", accounts1.size());
        
        // Simulate some processing time
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Second count
        List<Account> accounts2 = accountRepository.findAll();
        log.info("PHANTOM READ DEMO: Second count - {} accounts", accounts2.size());
    }

    // Create test accounts
    @Transactional
    public void createTestAccounts() {
        log.info("Creating test accounts...");
        
        Account account1 = new Account();
        account1.setAccountNumber("ACC001");
        account1.setAccountHolderName("John Doe");
        account1.setBalance(new BigDecimal("1000.00"));
        
        Account account2 = new Account();
        account2.setAccountNumber("ACC002");
        account2.setAccountHolderName("Jane Smith");
        account2.setBalance(new BigDecimal("2000.00"));
        
        Account account3 = new Account();
        account3.setAccountNumber("ACC003");
        account3.setAccountHolderName("Bob Johnson");
        account3.setBalance(new BigDecimal("1500.00"));
        
        accountRepository.save(account1);
        accountRepository.save(account2);
        accountRepository.save(account3);
        
        log.info("Test accounts created successfully");
    }

    // Get all accounts
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Update account balance
    @Transactional
    public Account updateBalance(String accountNumber, BigDecimal newBalance) {
        log.info("Updating balance for account {} to {}", accountNumber, newBalance);
        Optional<Account> accountOpt = accountRepository.findByAccountNumber(accountNumber);
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            account.setBalance(newBalance);
            return accountRepository.save(account);
        }
        throw new RuntimeException("Account not found");
    }
} 