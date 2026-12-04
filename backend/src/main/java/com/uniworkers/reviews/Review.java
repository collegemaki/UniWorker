package com.uniworkers.reviews;

import java.time.LocalDateTime;

/** A rating + comment left on a completed order (maps to the "reviews" table). */
public class Review {
  private final long id;
  private final long orderId;
  private final long serviceId;
  private final String reviewerId;
  private final String revieweeId;
  private final boolean fromClient;
  private final int rating;
  private final String comment;
  private final LocalDateTime createdAt;

  public Review(long id, long orderId, long serviceId, String reviewerId,
      String revieweeId, boolean fromClient, int rating, String comment) {
    this.id = id;
    this.orderId = orderId;
    this.serviceId = serviceId;
    this.reviewerId = reviewerId;
    this.revieweeId = revieweeId;
    this.fromClient = fromClient;
    this.rating = rating;
    this.comment = comment;
    this.createdAt = LocalDateTime.now();
  }

  public long getId() {
    return id;
  }

  public long getOrderId() {
    return orderId;
  }

  public long getServiceId() {
    return serviceId;
  }

  public String getReviewerId() {
    return reviewerId;
  }

  public String getRevieweeId() {
    return revieweeId;
  }

  /** True when the client reviewed the worker's service. */
  public boolean isFromClient() {
    return fromClient;
  }

  public int getRating() {
    return rating;
  }

  public String getComment() {
    return comment;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
