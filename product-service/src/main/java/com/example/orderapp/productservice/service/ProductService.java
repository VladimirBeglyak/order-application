package com.example.orderapp.productservice.service;

import com.example.orderapp.common.event.OrderCancelledEvent;
import com.example.orderapp.common.event.OrderConfirmedEvent;
import com.example.orderapp.common.event.OrderCreatedEvent;
import com.example.orderapp.productservice.config.RabbitMQConfig;
import com.example.orderapp.productservice.entity.Product;
import com.example.orderapp.productservice.repository.ProductRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

  private final ProductRepository productRepository;
  private final RabbitTemplate rabbitTemplate;

  @Transactional
  @Retryable(
      retryFor = {ObjectOptimisticLockingFailureException.class},
      maxAttempts = 3,
      backoff = @Backoff(delay = 100, multiplier = 2)
  )
  public void deductStock(OrderCreatedEvent event) {
    log.info("Deducting stock for product: {} quantity: {}", event.getProductId(), event.getQuantity());

    Product product = productRepository.findById(event.getProductId())
        .orElseThrow(() -> new RuntimeException("Product not found"));

    if (product.getStock() < event.getQuantity()) {
      log.warn("Insufficient stock for product: {}", event.getProductId());
      publishOrderCancelled(event, "Insufficient stock");
      return;
    }

    product.setStock(product.getStock() - event.getQuantity());
    productRepository.save(product);

    publishOrderConfirmed(event);
  }

  private void publishOrderConfirmed(OrderCreatedEvent event) {
    OrderConfirmedEvent confirmedEvent = new OrderConfirmedEvent(UUID.randomUUID(), event.getOrderId());
    rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_CONFIRMED_ROUTING_KEY,
        confirmedEvent);
    log.info("Published OrderConfirmedEvent for order: {}", event.getOrderId());
  }

  private void publishOrderCancelled(OrderCreatedEvent event, String reason) {
    OrderCancelledEvent cancelledEvent = new OrderCancelledEvent(
        UUID.randomUUID(),
        event.getOrderId(),
        event.getProductId(),
        event.getQuantity(),
        reason
    );
    rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_CANCELLED_ROUTING_KEY,
        cancelledEvent);
    log.info("Published OrderCancelledEvent for order: {}", event.getOrderId());
  }
}
