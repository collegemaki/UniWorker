package com.uniworkers.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A service listing posted by a worker (maps to the "services" table). */
public class Service {
  private final long id;
  private final String workerId;
  private String category;
  private String title;
  private String description;
  private BigDecimal price;
  private String priceUnit;
  private ServiceStatus status;
  private double rating;
  private int reviewCount;
  private final LocalDateTime createdAt;

  public Service(long id, String workerId, String category, String title,
      String description, BigDecimal price, String priceUnit) {
    this.id = id;
    this.workerId = workerId;
    this.category = category;
    this.title = title;
    this.description = description;
    this.price = price;
    this.priceUnit = priceUnit;
    this.status = ServiceStatus.ACTIVE;
    this.rating = 0;
    this.reviewCount = 0;
    this.createdAt = LocalDateTime.now();
  }

  public long getId() {
    return id;
  }

  public String getWorkerId() {
    return workerId;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public String getPriceUnit() {
    return priceUnit;
  }

  public void setPriceUnit(String priceUnit) {
    this.priceUnit = priceUnit;
  }

  public ServiceStatus getStatus() {
    return status;
  }

  public void setStatus(ServiceStatus status) {
    this.status = status;
  }

  public double getRating() {
    return rating;
  }

  public int getReviewCount() {
    return reviewCount;
  }

  /** Called by the review flow whenever a client review is added. */
  public void setRatingSummary(double rating, int reviewCount) {
    this.rating = rating;
    this.reviewCount = reviewCount;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
