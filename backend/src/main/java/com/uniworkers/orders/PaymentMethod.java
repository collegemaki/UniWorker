package com.uniworkers.orders;

public enum PaymentMethod {
  CASH,
  GCASH,
  MAYA;

  public static PaymentMethod parse(String value) {
    if (value == null || value.trim().isEmpty()) {
      throw new IllegalArgumentException("Payment method is required");
    }
    try {
      return valueOf(value.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Payment method must be CASH, GCASH, or MAYA");
    }
  }
}
