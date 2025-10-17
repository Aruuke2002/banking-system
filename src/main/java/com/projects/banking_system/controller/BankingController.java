package com.projects.banking_system.controller;


import com.projects.banking_system.entity.BankAccount;
import com.projects.banking_system.repository.BankAccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/api/v1/banking")
 // ADD THIS
public class BankingController {

    private final BankAccountRepository bankAccountRepository;

    public BankingController(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    @GetMapping("/accounts")
    public List<BankAccount> getAllBankAccounts() {
        List<BankAccount> accounts = bankAccountRepository.findAll();
        System.out.println("🏦 Found " + accounts.size() + " bank accounts in database");
        return accounts;
    }

    @GetMapping("/status")
    public String getStatus() {
        long accountCount = bankAccountRepository.count();
        return "🏦 Banking System Status: " + accountCount + " bank accounts created";
    }
}