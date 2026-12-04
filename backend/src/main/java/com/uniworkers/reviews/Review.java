package com.uniworkers.reviews;

import com.uniworkers.common.BaseEntity;

/** A rating + comment left on a completed order (maps to the "reviews" table). */
public class Review extends BaseEntity {
  private final long orderId;
  private final long serviceId;
  private final String reviewerId;
  private final String revieweeId;
  private final boolean fromClient;
  private final int rating;
  private final String comment;

  public Review(long id, long orderId, long serviceId, String reviewerId,
      String revieweeId, boolean fromClient, int rating, String comment) {
    super(id);
    this.orderId = orderId;
    this.serviceId = serviceId;
    this.reviewerId = reviewerId;
    this.revieweeId = revieweeId;
    this.fromClient = fromClient;
    this.rating = rating;
    this.comment = comment;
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

  @Override
  public String summary() {
    return "Review #" + getId() + " - " + rating + "/5 from the "
        + (fromClient ? "client" : "worker");
  }
}