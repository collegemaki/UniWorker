package com.uniworkers.services;

import com.uniworkers.common.BaseEntity;
import java.math.BigDecimal;

/** A service listing posted by a worker (maps to the "services" table). */
public class Service extends BaseEntity {
  private final String workerId;
  private String category;
  private String title;
  private String description;
  private BigDecimal price;
  private String priceUnit;
  private ServiceStatus status;
  private double rating;
  private int reviewCount;

  public Service(long id, String workerId, String category, String title,
      String description, BigDecimal price, String priceUnit) {
    super(id);
    this.workerId = workerId;
    this.category = category;
    this.title = title;
    this.description = description;
    this.price = price;
    this.priceUnit = priceUnit;
    this.status = ServiceStatus.ACTIVE;
    this.rating = 0;
    this.reviewCount = 0;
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

  @Override
  public String summary() {
    return "Service #" + getId() + " - " + title + " - PHP " + price + " per " + priceUnit;
  }
}