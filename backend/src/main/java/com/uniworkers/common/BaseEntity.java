package com.uniworkers.common;

import java.time.LocalDateTime;


public abstract class BaseEntity {
  private final long id;
  private final LocalDateTime createdAt;

  protected BaseEntity(long id) {
    this.id = id;
    this.createdAt = LocalDateTime.now();
  }

  public long getId() {
    return id;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Every child must describe itself in its own way (polymorphism).
   * Java decides which version to run while the program is running.
   */
  public abstract String summary();

  @Override
  public String toString() {
    return summary();
  }
}