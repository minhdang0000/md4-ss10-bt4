package com.example.notificationservice.service;

import com.example.notificationservice.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderNotificationConsumerService {

    private final EmailNotificationService emailNotificationService;

    @KafkaListener(
            topics = "medicine-stock-events",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleOrderEvent(OrderEvent event) {
        log.info("Hóa đơn cho đơn hàng {} đã được gửi tới khách hàng", event.getOrderId());
        emailNotificationService.sendOrderInvoiceEmail(event);
    }
}