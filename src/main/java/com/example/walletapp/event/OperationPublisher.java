package com.example.walletapp.event;

import com.example.walletapp.config.RabbitConfig;
import com.example.walletapp.model.Operation;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OperationPublisher {
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public void publish(Operation operation) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, operation.getId());
    }
}

