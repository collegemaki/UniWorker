package com.uniworkers;

import com.uniworkers.common.BaseEntity;
import com.uniworkers.orders.Order;
import com.uniworkers.orders.PaymentMethod;
import com.uniworkers.reviews.Review;
import com.uniworkers.services.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class PolymorphismDemo {
  public static void main(String[] args) {
   
    List<BaseEntity> items = new ArrayList<>();
    items.add(new Service(1, "worker1", "Tutors", "Math Tutor",
        "Calculus help", new BigDecimal("250"), "hour"));
    items.add(new Order(1, "client1", 1, "worker1", new BigDecimal("250"),
        "Need help", null, PaymentMethod.GCASH));
    items.add(new Review(1, 1, 1, "client1", "worker1", true, 5, "Great!"));


    for (BaseEntity item : items) {
      System.out.println(item.summary());
    }
  }
}