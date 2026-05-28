package com.example.orderapp.productservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

  public static final String ORDER_EXCHANGE = "order.exchange";
  public static final String ORDER_CREATED_ROUTING_KEY = "order.created";
  public static final String ORDER_CONFIRMED_ROUTING_KEY = "order.confirmed";
  public static final String ORDER_CANCELLED_ROUTING_KEY = "order.cancelled";

  public static final String PRODUCT_ORDER_CREATED_QUEUE = "product.order.created.queue";

  public static final String DLX_EXCHANGE = "product.dlx.exchange";
  public static final String DLQ_NAME = "product.dead.letter.queue";

  @Bean
  public Jackson2JsonMessageConverter messageConverter() {
    return new Jackson2JsonMessageConverter();
  }

  @Bean
  public TopicExchange orderExchange() {
    return new TopicExchange(ORDER_EXCHANGE);
  }

  @Bean
  public DirectExchange deadLetterExchange() {
    return new DirectExchange(DLX_EXCHANGE);
  }

  @Bean
  public Queue deadLetterQueue() {
    return QueueBuilder.durable(DLQ_NAME).build();
  }

  @Bean
  public Binding dlqBinding() {
    return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with("deadLetter");
  }

  @Bean
  public Queue productOrderCreatedQueue() {
    return QueueBuilder.durable(PRODUCT_ORDER_CREATED_QUEUE)
        .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
        .withArgument("x-dead-letter-routing-key", "deadLetter")
        .build();
  }

  @Bean
  public Binding orderCreatedBinding() {
    return BindingBuilder.bind(productOrderCreatedQueue()).to(orderExchange()).with(ORDER_CREATED_ROUTING_KEY);
  }

  @Bean
  public Queue orderQueue() {
    return QueueBuilder
        .durable("orders.queue")
        .quorum()
        .build();
  }
}
