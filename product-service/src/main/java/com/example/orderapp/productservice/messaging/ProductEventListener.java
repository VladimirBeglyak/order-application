package com.example.orderapp.productservice.messaging;

import com.example.orderapp.common.event.OrderCreatedEvent;
import com.example.orderapp.productservice.config.RabbitMQConfig;
import com.example.orderapp.productservice.entity.ProcessedEvent;
import com.example.orderapp.productservice.repository.ProcessedEventRepository;
import com.example.orderapp.productservice.service.ProductService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductEventListener {

  private final ProductService productService;
  private final ProcessedEventRepository processedEventRepository;

  @RabbitListener(queues = RabbitMQConfig.PRODUCT_ORDER_CREATED_QUEUE)
  @Transactional
  public void handleOrderCreated(OrderCreatedEvent event) {
    if (processedEventRepository.existsById(event.getEventId())) {
      log.warn("Duplicate event received: {}", event.getEventId());
      return;
    }

    log.info("Handling OrderCreatedEvent for order: {}", event.getOrderId());
    productService.deductStock(event);

    processedEventRepository.save(new ProcessedEvent(event.getEventId(), LocalDateTime.now()));
  }
}
