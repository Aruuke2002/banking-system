
package com.projects.banking_system.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfiguration {

    @Value("${rabbitmq.queue.banking.name}")
    private String bankingQueueName;

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    // Queue for banking system
    @Bean
    public Queue bankingQueue() {

        return new Queue(bankingQueueName);
    }

    // Exchange (same as employee system)
    @Bean
    public TopicExchange exchange() {

        return new TopicExchange(exchangeName);
    }

    // Binding between banking queue and exchange
    @Bean
    public Binding bankingBinding() {

        return BindingBuilder
                .bind(bankingQueue())
                .to(exchange())
                .with(routingKey);
    }
}

