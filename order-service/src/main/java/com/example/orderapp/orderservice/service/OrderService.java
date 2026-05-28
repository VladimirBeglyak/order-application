package com.example.orderapp.orderservice.service;

import com.example.orderapp.common.event.OrderCreatedEvent;
import com.example.orderapp.orderservice.config.RabbitMQConfig;
import com.example.orderapp.orderservice.entity.Order;
import com.example.orderapp.orderservice.repository.OrderRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

  private final OrderRepository orderRepository;
  private final RabbitTemplate rabbitTemplate;

  @Transactional
  public Order createOrder(Order orderRequest) {
    orderRequest.setId(UUID.randomUUID());
    orderRequest.setStatus(Order.OrderStatus.PENDING);
    orderRequest.setCreatedAt(LocalDateTime.now());
    Order savedOrder = orderRepository.save(orderRequest);

    OrderCreatedEvent event = new OrderCreatedEvent(
        UUID.randomUUID(),
        savedOrder.getId(),
        savedOrder.getProductId(),
        savedOrder.getQuantity()
    );

    log.info("Publishing OrderCreatedEvent for order ID: {}", savedOrder.getId());
    rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_CREATED_ROUTING_KEY, event);

    return savedOrder;
  }

  @Transactional
  public void confirmOrder(UUID orderId) {
    orderRepository.findById(orderId).ifPresent(order -> {
      order.setStatus(Order.OrderStatus.CONFIRMED);
      orderRepository.save(order);
      log.info("Order {} confirmed", orderId);
    });
  }

  @Transactional
  public void cancelOrder(UUID orderId) {
    orderRepository.findById(orderId).ifPresent(order -> {
      order.setStatus(Order.OrderStatus.CANCELLED);
      orderRepository.save(order);
      log.info("Order {} cancelled", orderId);
    });
  }
}
