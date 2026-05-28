package com.example.orderapp.common.event;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelledEvent {

  private UUID eventId;
  private UUID orderId;
  private UUID productId;
  private Integer quantity;
  private String reason;
}
