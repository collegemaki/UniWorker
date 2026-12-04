package com.uniworkers.orders;

import com.uniworkers.services.Service;
import com.uniworkers.services.ServiceService;
import com.uniworkers.services.ServiceStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderService {
  private final ServiceService serviceService;
  private final Map<Long, Order> ordersById = new LinkedHashMap<>();
  private long nextId = 1;

  public OrderService(ServiceService serviceService) {
    this.serviceService = serviceService;
  }

  /** Client sends a booking request. The order starts as PENDING. */
  public synchronized Order placeOrder(String clientId, long serviceId, String notes,
      LocalDateTime preferredDate, String paymentMethod) {
    requireUser(clientId);
    Service service = serviceService.getService(serviceId);
    if (service.getStatus() != ServiceStatus.ACTIVE) {
      throw new IllegalStateException("This service is not available right now");
    }
    if (service.getWorkerId().equals(clientId.trim())) {
      throw new IllegalArgumentException("You cannot hire your own service");
    }
    if (preferredDate != null && preferredDate.isBefore(LocalDateTime.now().minusMinutes(1))) {
      throw new IllegalArgumentException("Preferred date cannot be in the past");
    }
    if (notes != null && notes.length() > 1000) {
      throw new IllegalArgumentException("Notes must be 1000 characters or fewer");
    }

    Order order = new Order(nextId, clientId.trim(), serviceId, service.getWorkerId(),
        service.getPrice(), notes == null ? "" : notes.trim(), preferredDate,
        PaymentMethod.parse(paymentMethod));
    ordersById.put(nextId, order);
    nextId++;
    return order;
  }

  public synchronized Order accept(long orderId, String workerId) {
    return workerStep(orderId, workerId, OrderStatus.PENDING, OrderStatus.ACCEPTED);
  }

  public synchronized Order start(long orderId, String workerId) {
    return workerStep(orderId, workerId, OrderStatus.ACCEPTED, OrderStatus.IN_PROGRESS);
  }

  public synchronized Order deliver(long orderId, String workerId) {
    return workerStep(orderId, workerId, OrderStatus.IN_PROGRESS, OrderStatus.DELIVERED);
  }

  /** Client confirms the work is done; this closes the order and unlocks reviews. */
  public synchronized Order complete(long orderId, String clientId) {
    Order order = getOrder(orderId);
    if (!order.getClientId().equals(clean(clientId))) {
      throw new SecurityException("Only the client can confirm completion");
    }
    requireStatus(order, OrderStatus.DELIVERED);
    order.setStatus(OrderStatus.COMPLETED);
    return order;
  }

  /**
   * Either side may cancel before work starts. The worker declining a PENDING
   * request also ends up here.
   */
  public synchronized Order cancel(long orderId, String userId) {
    Order order = getOrder(orderId);
    String user = clean(userId);
    if (!order.getClientId().equals(user) && !order.getWorkerId().equals(user)) {
      throw new SecurityException("You are not part of this order");
    }
    if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.ACCEPTED) {
      throw new IllegalStateException(
          "Only pending or accepted orders can be cancelled (current: " + order.getStatus() + ")");
    }
    order.setStatus(OrderStatus.CANCELLED);
    return order;
  }

  public synchronized Order getOrder(long orderId) {
    Order order = ordersById.get(orderId);
    if (order == null) {
      throw new IllegalArgumentException("Order not found");
    }
    return order;
  }

  /** Order the user may see: only the client or the worker involved. */
  public synchronized Order getOrderFor(long orderId, String userId) {
    Order order = getOrder(orderId);
    String user = clean(userId);
    if (!order.getClientId().equals(user) && !order.getWorkerId().equals(user)) {
      throw new SecurityException("You are not part of this order");
    }
    return order;
  }

  /** "My orders" for the client, newest first. */
  public synchronized List<Order> listForClient(String clientId) {
    requireUser(clientId);
    return collect(order -> order.getClientId().equals(clean(clientId)));
  }

  /** Incoming bookings for the worker, newest first. */
  public synchronized List<Order> listForWorker(String workerId) {
    requireUser(workerId);
    return collect(order -> order.getWorkerId().equals(clean(workerId)));
  }

  public synchronized double totalEarnings(String workerId) {
    double total = 0;
    for (Order order : listForWorker(workerId)) {
      if (order.getStatus() == OrderStatus.COMPLETED) total += order.getPrice().doubleValue();
    }
    return total;
  }

  private Order workerStep(long orderId, String workerId, OrderStatus from, OrderStatus to) {
    Order order = getOrder(orderId);
    if (!order.getWorkerId().equals(clean(workerId))) {
      throw new SecurityException("Only the worker of this order can do that");
    }
    requireStatus(order, from);
    order.setStatus(to);
    return order;
  }

  private void requireStatus(Order order, OrderStatus expected) {
    if (order.getStatus() != expected) {
      throw new IllegalStateException(
          "Order must be " + expected + " but is " + order.getStatus());
    }
  }

  private interface Filter {
    boolean keep(Order order);
  }

  private List<Order> collect(Filter filter) {
    List<Order> result = new ArrayList<>();
    for (Order order : ordersById.values()) {
      if (filter.keep(order)) result.add(0, order);
    }
    return result;
  }

  private void requireUser(String userId) {
    if (userId == null || userId.trim().isEmpty()) {
      throw new IllegalArgumentException("User ID is required");
    }
  }

  private String clean(String value) {
    return value == null ? "" : value.trim();
  }
}
