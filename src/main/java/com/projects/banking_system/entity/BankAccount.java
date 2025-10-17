package com.projects.banking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor

@Entity
@Table (name="bank_accounts")

public class BankAccount {
    @Id
    @GeneratedValue(strategy =GenerationType.IDENTITY)
        private Long id;

    @Column(name = "employee_id")
    private Long employeeId;

    @Column (name = "account_number")
    private String accountNumber;

    @Column (name = "created_at")
    private LocalDateTime createdAt;

    private Double balance = 0.0;

    private String status;

    public BankAccount(){
        this.createdAt = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    public BankAccount(Long employeeId, String accountNumber,LocalDateTime createdAt, Double balance, String status ) {

    }


}
