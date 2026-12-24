package com.example.inventoryservice.service;

import com.example.inventoryservice.entity.Medicine;
import com.example.inventoryservice.entity.OrderRecord;
import com.example.inventoryservice.event.OrderEvent;
import com.example.inventoryservice.repository.MedicineRepository;
import com.example.inventoryservice.repository.OrderRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryOrderConsumerService {

    private final MedicineRepository medicineRepository;
    private final OrderRecordRepository orderRecordRepository;

    @Transactional
    @KafkaListener(
            topics = "medicine-stock-events",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleOrderEvent(OrderEvent event) {
        Long medicineId = Long.valueOf(event.getMedicineId());
        Integer quantity = event.getQuantity();

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thuốc id=" + medicineId));

        int updatedRows = medicineRepository.decrementStock(medicineId, quantity);
        if (updatedRows == 0) {
            throw new IllegalStateException("Không đủ tồn kho cho thuốc id=" + medicineId);
        }

        BigDecimal priceSell = medicine.getPrice() != null ? medicine.getPrice() : BigDecimal.ZERO;
        BigDecimal totalAmount = priceSell.multiply(BigDecimal.valueOf(quantity));
        String orderId = (event.getOrderId() != null && !event.getOrderId().isBlank())
                ? event.getOrderId()
                : UUID.randomUUID().toString();

        OrderRecord orderRecord = OrderRecord.builder()
                .id(orderId)
                .medicineId(medicineId)
                .quantity(quantity)
                .priceSell(priceSell)
                .totalAmount(totalAmount)
                .timestamp(event.getTimestamp() != null ? event.getTimestamp() : Instant.now())
                .build();

        orderRecordRepository.save(orderRecord);
        log.info("Thêm mới đơn hàng thành công !");
    }
}
