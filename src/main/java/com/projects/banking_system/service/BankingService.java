package com.projects.banking_system.service;

import com.projects.banking_system.entity.BankAccount;
import com.projects.banking_system.entity.EmployeeForBanking;
import com.projects.banking_system.repository.BankAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.Random;

@Service
public class BankingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BankingService.class);
    private final BankAccountRepository bankAccountRepository;

    public BankingService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    public BankingValidationResult validateForBankAccount(EmployeeForBanking employee) {
        BankingValidationResult result = new BankingValidationResult();

        LOGGER.info("🔍 Validating employee for bank account: {} {} (ID: {})",
                employee.getFirstName(), employee.getLastName(), employee.getId());

        // Check 1: Age validation (must be 18+)
        if (employee.getDateOfBirth() == null) {
            result.setEligible(false);
            result.setRejectionReason("Date of birth is required");
            return result;
        }

        if (!isOver18(employee.getDateOfBirth())) {
            result.setEligible(false);
            result.setRejectionReason("Employee must be 18+ years old. Current age: " +
                    calculateAge(employee.getDateOfBirth()));
            return result;
        }

        // Check 2: Already has bank account
        if (bankAccountRepository.existsByEmployeeId(employee.getId())) {
            result.setEligible(false);
            result.setRejectionReason("Bank account already exists for this employee");
            return result;
        }

//        // Check 3: Valid department (example business rule)
//        if (!isValidDepartment(employee.getDepartment())) {
//            result.setEligible(false);
//            result.setRejectionReason("Department '" + employee.getDepartment() + "' not eligible for automatic banking");
//            return result;
//        }

        // All checks passed
        result.setEligible(true);
        result.setMessage("Employee eligible for bank account");
        LOGGER.info("✅ Validation passed for: {} {}", employee.getFirstName(), employee.getLastName());

        return result;
    }

    public BankAccount createBankAccount(EmployeeForBanking employee) {
        String accountNumber = generateAccountNumber();

        BankAccount bankAccount = new BankAccount();
        bankAccount.setEmployeeId(Long.valueOf(employee.getId()));
        bankAccount.setAccountNumber(accountNumber);
        bankAccount.setBalance(0.0); // Starting balance
        bankAccount.setStatus("ACTIVE");

        BankAccount savedAccount = bankAccountRepository.save(bankAccount);

        LOGGER.info("🏦 Bank account created for {} {}: Account #{}",
                employee.getFirstName(), employee.getLastName(), accountNumber);

        return savedAccount;
    }

    private boolean isOver18(LocalDate dateOfBirth) {
        return calculateAge(dateOfBirth) >= 18;
    }

    private int calculateAge(LocalDate dateOfBirth) {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

//    private boolean isValidDepartment(String department) {
//        // Example business rule: Only these departments get automatic bank accounts
//        return department != null && (
//                department.equalsIgnoreCase("Engineering") ||
//                        department.equalsIgnoreCase("Finance") ||
//                        department.equalsIgnoreCase("HR") ||
//                        department.equalsIgnoreCase("Operations")
//        );
//    }

    private String generateAccountNumber() {
        Random random = new Random();
        // Generate 12-digit account number
        return String.format("%012d", random.nextLong(1000000000000L));
    }

    // Validation result inner class
    public static class BankingValidationResult {
        private boolean eligible;
        private String rejectionReason;
        private String message;

        // Getters and Setters
        public boolean isEligible() { return eligible; }
        public void setEligible(boolean eligible) { this.eligible = eligible; }

        public String getRejectionReason() { return rejectionReason; }
        public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}

