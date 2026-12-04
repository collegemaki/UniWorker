package com.uniworkers.reviews;

import java.util.List;

public class ReviewController {
  private final ReviewService reviewService;

  public ReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  public Review submit(long orderId, String reviewerId, int rating, String comment) {
    return reviewService.submitReview(orderId, reviewerId, rating, comment);
  }

  public List<Review> forService(long serviceId) {
    return reviewService.listForService(serviceId);
  }

  public List<Review> forUser(String userId) {
    return reviewService.listForUser(userId);
  }

  public double averageForUser(String userId) {
    return reviewService.averageForUser(userId);
  }

  public boolean canReview(long orderId, String userId) {
    return reviewService.canReview(orderId, userId);
  }
}
