package com.uniworkers.orders;

/** Pending -> Accepted -> In progress -> Delivered -> Completed (or Cancelled). */
public enum OrderStatus {
  PENDING,
  ACCEPTED,
  IN_PROGRESS,
  DELIVERED,
  COMPLETED,
  CANCELLED;

  public boolean isFinished() {
    return this == COMPLETED || this == CANCELLED;
  }
}
