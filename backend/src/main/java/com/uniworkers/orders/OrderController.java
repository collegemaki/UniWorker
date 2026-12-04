package com.uniworkers.orders;

import java.time.LocalDateTime;
import java.util.List;

public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  // Client actions
  public Order book(String clientId, long serviceId, String notes,
      LocalDateTime preferredDate, String paymentMethod) {
    return orderService.placeOrder(clientId, serviceId, notes, preferredDate, paymentMethod);
  }

  public List<Order> myOrders(String clientId) {
    return orderService.listForClient(clientId);
  }

  public Order confirmCompletion(long orderId, String clientId) {
    return orderService.complete(orderId, clientId);
  }

  // Worker actions
  public List<Order> incomingOrders(String workerId) {
    return orderService.listForWorker(workerId);
  }

  public Order accept(long orderId, String workerId) {
    return orderService.accept(orderId, workerId);
  }

  public Order start(long orderId, String workerId) {
    return orderService.start(orderId, workerId);
  }

  public Order deliver(long orderId, String workerId) {
    return orderService.deliver(orderId, workerId);
  }

  // Shared
  public Order cancel(long orderId, String userId) {
    return orderService.cancel(orderId, userId);
  }

  public Order getOrder(long orderId, String userId) {
    return orderService.getOrderFor(orderId, userId);
  }
}
