package com.uniworkers.orders;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
  private final long id;
  private final String clientId;
  private final long serviceId;
  private final String workerId;
  private final BigDecimal price;
  private OrderStatus status;
  private final String notes;
  private final LocalDateTime preferredDate;
  private final PaymentMethod paymentMethod;
  private final LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Order(long id, String clientId, long serviceId, String workerId,
      BigDecimal price, String notes, LocalDateTime preferredDate,
      PaymentMethod paymentMethod) {
    this.id = id;
    this.clientId = clientId;
    this.serviceId = serviceId;
    this.workerId = workerId;
    this.price = price;
    this.notes = notes;
    this.preferredDate = preferredDate;
    this.paymentMethod = paymentMethod;
    this.status = OrderStatus.PENDING;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = this.createdAt;
  }

  public long getId() {
    return id;
  }

  public String getClientId() {
    return clientId;
  }

  public long getServiceId() {
    return serviceId;
  }

  public String getWorkerId() {
    return workerId;
  }

  /** Price snapshot taken when the order was placed. */
  public BigDecimal getPrice() {
    return price;
  }

  public OrderStatus getStatus() {
    return status;
  }

  void setStatus(OrderStatus status) {
    this.status = status;
    this.updatedAt = LocalDateTime.now();
  }

  public String getNotes() {
    return notes;
  }

  public LocalDateTime getPreferredDate() {
    return preferredDate;
  }

  public PaymentMethod getPaymentMethod() {
    return paymentMethod;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }
}
