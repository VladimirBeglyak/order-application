package com.example.orderapp.orderservice.messaging;

import com.example.orderapp.common.event.OrderCancelledEvent;
import com.example.orderapp.common.event.OrderConfirmedEvent;
import com.example.orderapp.orderservice.config.RabbitMQConfig;
import com.example.orderapp.orderservice.entity.ProcessedEvent;
import com.example.orderapp.orderservice.repository.ProcessedEventRepository;
import com.example.orderapp.orderservice.service.OrderService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

  private final OrderService orderService;
  private final ProcessedEventRepository processedEventRepository;

  @RabbitListener(queues = RabbitMQConfig.ORDER_CONFIRMED_QUEUE)
  @Transactional
  public void handleOrderConfirmed(OrderConfirmedEvent event) {
    if (processedEventRepository.existsById(event.getEventId())) {
      log.warn("Duplicate event received: {}", event.getEventId());
      return;
    }

    log.info("Handling OrderConfirmedEvent for order: {}", event.getOrderId());
    orderService.confirmOrder(event.getOrderId());

    processedEventRepository.save(new ProcessedEvent(event.getEventId(), LocalDateTime.now()));
  }

  @RabbitListener(queues = RabbitMQConfig.ORDER_CANCELLED_QUEUE)
  @Transactional
  public void handleOrderCancelled(OrderCancelledEvent event) {
    if (processedEventRepository.existsById(event.getEventId())) {
      log.warn("Duplicate event received: {}", event.getEventId());
      return;
    }

    log.info("Handling OrderCancelledEvent for order: {} reason: {}", event.getOrderId(), event.getReason());
    orderService.cancelOrder(event.getOrderId());

    processedEventRepository.save(new ProcessedEvent(event.getEventId(), LocalDateTime.now()));
  }
}
