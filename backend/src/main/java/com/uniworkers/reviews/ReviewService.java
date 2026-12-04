package com.uniworkers.reviews;

import com.uniworkers.orders.Order;
import com.uniworkers.orders.OrderService;
import com.uniworkers.orders.OrderStatus;
import com.uniworkers.services.ServiceService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReviewService {
  private final OrderService orderService;
  private final ServiceService serviceService;
  private final Map<Long, Review> reviewsById = new LinkedHashMap<>();
  private long nextId = 1;

  public ReviewService(OrderService orderService, ServiceService serviceService) {
    this.orderService = orderService;
    this.serviceService = serviceService;
  }

  /**
   * The client or the worker of a COMPLETED order rates the other side, once each.
   * A client review also updates the service's average rating.
   */
  public synchronized Review submitReview(long orderId, String reviewerId, int rating,
      String comment) {
    Order order = orderService.getOrder(orderId);
    String reviewer = reviewerId == null ? "" : reviewerId.trim();

    boolean fromClient = order.getClientId().equals(reviewer);
    boolean fromWorker = order.getWorkerId().equals(reviewer);
    if (!fromClient && !fromWorker) {
      throw new SecurityException("Only the client or worker of this order can review it");
    }
    if (order.getStatus() != OrderStatus.COMPLETED) {
      throw new IllegalStateException("Only completed orders can be reviewed");
    }
    if (rating < 1 || rating > 5) {
      throw new IllegalArgumentException("Rating must be between 1 and 5");
    }
    if (comment != null && comment.length() > 500) {
      throw new IllegalArgumentException("Comment must be 500 characters or fewer");
    }
    if (findByOrderAndReviewer(orderId, reviewer) != null) {
      throw new IllegalStateException("You already reviewed this order");
    }

    Review review = new Review(nextId, orderId, order.getServiceId(), reviewer,
        fromClient ? order.getWorkerId() : order.getClientId(), fromClient, rating,
        comment == null ? "" : comment.trim());
    reviewsById.put(nextId, review);
    nextId++;

    if (fromClient) refreshServiceRating(order.getServiceId());
    return review;
  }

  /** Reviews clients wrote about a service (what shows on the listing page). */
  public synchronized List<Review> listForService(long serviceId) {
    List<Review> result = new ArrayList<>();
    for (Review review : reviewsById.values()) {
      if (review.getServiceId() == serviceId && review.isFromClient()) result.add(0, review);
    }
    return result;
  }

  /** Every review written about a person (worker or client profile). */
  public synchronized List<Review> listForUser(String userId) {
    List<Review> result = new ArrayList<>();
    for (Review review : reviewsById.values()) {
      if (review.getRevieweeId().equals(userId)) result.add(0, review);
    }
    return result;
  }

  public synchronized double averageForUser(String userId) {
    List<Review> reviews = listForUser(userId);
    if (reviews.isEmpty()) return 0;
    int sum = 0;
    for (Review review : reviews) sum += review.getRating();
    return Math.round(sum * 10.0 / reviews.size()) / 10.0;
  }

  /** Lets the UI decide whether to show the "Leave a review" button. */
  public synchronized boolean canReview(long orderId, String userId) {
    Order order = orderService.getOrder(orderId);
    String user = userId == null ? "" : userId.trim();
    boolean participant = order.getClientId().equals(user) || order.getWorkerId().equals(user);
    return participant && order.getStatus() == OrderStatus.COMPLETED
        && findByOrderAndReviewer(orderId, user) == null;
  }

  private Review findByOrderAndReviewer(long orderId, String reviewerId) {
    for (Review review : reviewsById.values()) {
      if (review.getOrderId() == orderId && review.getReviewerId().equals(reviewerId)) {
        return review;
      }
    }
    return null;
  }

  private void refreshServiceRating(long serviceId) {
    List<Review> reviews = listForService(serviceId);
    int sum = 0;
    for (Review review : reviews) sum += review.getRating();
    double average = reviews.isEmpty() ? 0 : (double) sum / reviews.size();
    serviceService.updateRatingSummary(serviceId, average, reviews.size());
  }
}
