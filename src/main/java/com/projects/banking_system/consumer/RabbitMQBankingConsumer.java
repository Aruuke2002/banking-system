package com.projects.banking_system.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.projects.banking_system.entity.EmployeeForBanking;
import com.projects.banking_system.service.BankingService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
@Transactional
@Service
public class RabbitMQBankingConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQBankingConsumer.class);
    private final BankingService bankingService;

    public RabbitMQBankingConsumer(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @RabbitListener(queues = {"${rabbitmq.queue.banking.name}"})
    public void consumeEmployeeMessage(byte[] messageBytes) {
        try {
            String messageBody = new String(messageBytes);
            LOGGER.info("🎉🏦 Banking System Received Message: {}", messageBody);
            processJsonMessage(messageBody);

        } catch (Exception e) {
            LOGGER.error("❌ Error processing message: {}", e.getMessage());
        }
    }

    private void processJsonMessage(String jsonMessage) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(jsonMessage);

            EmployeeForBanking employee = new EmployeeForBanking();

            // Handle id field
            if (jsonNode.has("id") && !jsonNode.get("id").isNull()) {
                employee.setId(jsonNode.get("id").asLong());
            } else {
                employee.setId(0L);
            }

            employee.setFirstName(jsonNode.get("firstName").asText());
            employee.setLastName(jsonNode.get("lastName").asText());
            employee.setEmail(jsonNode.get("email").asText());

            // FIXED: Handle dateOfBirth field - it's coming as ARRAY [1987,8,6]
            if (jsonNode.has("dateOfBirth") && !jsonNode.get("dateOfBirth").isNull()) {
                JsonNode dobNode = jsonNode.get("dateOfBirth");

                if (dobNode.isArray()) {
                    // Handle array format: [1987,8,6]
                    int year = dobNode.get(0).asInt();
                    int month = dobNode.get(1).asInt();
                    int day = dobNode.get(2).asInt();
                    employee.setDateOfBirth(LocalDate.of(year, month, day));
                    LOGGER.info("📅 Parsed date from array: {}-{}-{}", year, month, day);
                } else if (dobNode.isTextual()) {
                    // Handle string format: "1987-08-06"
                    String dob = dobNode.asText();
                    employee.setDateOfBirth(LocalDate.parse(dob));
                    LOGGER.info("📅 Parsed date from string: {}", dob);
                } else {
                    throw new IllegalArgumentException("Unknown dateOfBirth format: " + dobNode);
                }
            } else {
                employee.setDateOfBirth(LocalDate.of(2000, 1, 1));
                LOGGER.warn("⚠️ No dateOfBirth provided, using default: 2000-01-01");
            }

            employee.setAction("EMPLOYEE_CREATED");

            LOGGER.info("✅ Successfully converted to Employee: {} {} (ID: {}, DOB: {})",
                    employee.getFirstName(), employee.getLastName(),
                    employee.getId(), employee.getDateOfBirth());

            processEmployeeCreation(employee);

        } catch (Exception e) {
            LOGGER.error("❌ Error parsing JSON message: {}", e.getMessage());
            LOGGER.error("JSON that failed: {}", jsonMessage);
        }
    }

    private void processEmployeeCreation(EmployeeForBanking employee) {
        LOGGER.info("👤 Processing new employee: {} {} (ID: {}, DOB: {})",
                employee.getFirstName(), employee.getLastName(),
                employee.getId(), employee.getDateOfBirth());

        BankingService.BankingValidationResult result = bankingService.validateForBankAccount(employee);

        if (result.isEligible()) {
            bankingService.createBankAccount(employee);
            LOGGER.info("✅ SUCCESS: Bank account created for {} {}",
                    employee.getFirstName(), employee.getLastName());
        } else {
            LOGGER.warn("❌ REJECTED: {} {} - Reason: {}",
                    employee.getFirstName(), employee.getLastName(),
                    result.getRejectionReason());
        }
    }
}