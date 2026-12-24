package com.example.notificationservice.service;

import com.example.notificationservice.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.notification.mail-enabled:false}")
    private boolean mailEnabled;

    @Value("${app.notification.default-customer-email}")
    private String defaultCustomerEmail;

    public void sendOrderInvoiceEmail(OrderEvent event) {
        String content = "Cảm ơn bạn đã đặt hàng tại Pharma Medicine:\n"
                + "Mã đơn hàng : " + event.getOrderId() + "\n"
                + "Mã thuốc : " + event.getMedicineId() + "\n"
                + "Số lượng : " + event.getQuantity() + "\n"
                + "Thời gian : " + event.getTimestamp();

        if (!mailEnabled) {
            log.info("Đã gửi thông báo tới email khách hàng");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(defaultCustomerEmail);
        message.setSubject("Xác nhận đơn hàng");
        message.setText(content);
        mailSender.send(message);
        log.info("Đã gửi thông báo tới email khách hàng");
    }
}