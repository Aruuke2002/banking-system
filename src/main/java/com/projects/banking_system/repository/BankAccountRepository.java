package com.projects.banking_system.repository;


import com.projects.banking_system.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByEmployeeId(Long employeeId);
    boolean existsByEmployeeId(Long employeeId);
    Optional<BankAccount> findByAccountNumber(String accountNumber);
}
