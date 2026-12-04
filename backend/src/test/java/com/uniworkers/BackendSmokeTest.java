package com.uniworkers;

import com.uniworkers.orders.Order;
import com.uniworkers.orders.OrderController;
import com.uniworkers.orders.OrderService;
import com.uniworkers.orders.OrderStatus;
import com.uniworkers.reviews.ReviewController;
import com.uniworkers.reviews.ReviewService;
import com.uniworkers.services.Service;
import com.uniworkers.services.ServiceController;
import com.uniworkers.services.ServiceService;
import java.math.BigDecimal;
import java.util.List;


public class BackendSmokeTest {
  private static int passed = 0;

  public static void main(String[] args) {
    ServiceService serviceService = new ServiceService();
    OrderService orderService = new OrderService(serviceService);
    ReviewService reviewService = new ReviewService(orderService, serviceService);
    ServiceController services = new ServiceController(serviceService);
    OrderController orders = new OrderController(orderService);
    ReviewController reviews = new ReviewController(reviewService);

    String maria = "maria@school.edu";
    String student = "student@school.edu";
    String other = "other@school.edu";

    Service tutoring = services.create(maria, "Tutors", "Math tutoring",
        "Algebra to calculus", new BigDecimal("250"), "hour");
    Service poster = services.create(maria, "Designers", "Poster design",
        "Event posters", new BigDecimal("400"), "design");
    check(services.browse("All", null, null).size() == 2, "browse returns active listings");
    check(services.browse("Tutors", null, null).size() == 1, "category filter");
    check(services.browse(null, "poster", null).size() == 1, "keyword search");
    check(services.browse(null, null, "price_desc").get(0).getId() == poster.getId(), "sort by price desc");

    expectError(() -> services.create(maria, "Nope", "x", "", BigDecimal.ONE, "hour"), "invalid category");
    expectError(() -> services.update(tutoring.getId(), student, "Tutors", "Hack", "", BigDecimal.ONE, "hour"), "non-owner cannot edit");

    services.pause(poster.getId(), maria);
    check(services.browse("All", null, null).size() == 1, "paused listing hidden");
    expectError(() -> orders.book(student, poster.getId(), "", null, "CASH"), "cannot book paused service");
    services.activate(poster.getId(), maria);

    expectError(() -> orders.book(maria, tutoring.getId(), "", null, "CASH"), "cannot hire own service");
    expectError(() -> orders.book(student, tutoring.getId(), "", null, "BITCOIN"), "bad payment method");

    Order order = orders.book(student, tutoring.getId(), "Need help with limits", null, "GCASH");
    check(order.getStatus() == OrderStatus.PENDING, "new order is PENDING");
    expectError(() -> orders.deliver(order.getId(), maria), "cannot skip stages");
    expectError(() -> orders.accept(order.getId(), student), "client cannot accept");
    orders.accept(order.getId(), maria);
    orders.start(order.getId(), maria);
    orders.deliver(order.getId(), maria);
    expectError(() -> reviews.submit(order.getId(), student, 5, "Great"), "cannot review before completion");
    expectError(() -> orders.confirmCompletion(order.getId(), maria), "worker cannot confirm completion");
    orders.confirmCompletion(order.getId(), student);
    check(order.getStatus() == OrderStatus.COMPLETED, "order COMPLETED");
    expectError(() -> orders.cancel(order.getId(), student), "completed order cannot be cancelled");

    check(reviews.canReview(order.getId(), student), "client can review");
    expectError(() -> reviews.submit(order.getId(), other, 5, ""), "outsider cannot review");
    expectError(() -> reviews.submit(order.getId(), student, 6, ""), "rating out of range");
    reviews.submit(order.getId(), student, 4, "Very patient");
    expectError(() -> reviews.submit(order.getId(), student, 5, ""), "no duplicate review");
    check(tutoring.getRating() == 4.0 && tutoring.getReviewCount() == 1, "service rating updated");
    reviews.submit(order.getId(), maria, 5, "Prompt client");
    check(tutoring.getReviewCount() == 1, "worker review does not change service rating");
    check(reviews.averageForUser(student) == 5.0, "client average rating");
    check(!reviews.canReview(order.getId(), student), "cannot review twice");

    Order second = orders.book(student, tutoring.getId(), "", null, "CASH");
    orders.cancel(second.getId(), maria);
    check(second.getStatus() == OrderStatus.CANCELLED, "worker can decline pending order");
    check(orders.myOrders(student).size() == 2, "client order history");
    check(orderService.totalEarnings(maria) == 250.0, "earnings count completed orders only");

    List<Service> feed = services.browse("All", null, "rating");
    check(feed.get(0).getId() == tutoring.getId(), "best rated first");
    services.remove(poster.getId(), maria);
    check(services.myServices(maria).size() == 1, "removed listing hidden from worker");

    System.out.println("\nAll " + passed + " checks passed.");
  }
  private static void check(boolean condition, String name) {
    if (!condition) throw new AssertionError("FAILED: " + name);
    passed++;
    System.out.println("ok  - " + name);
  }

  private static void expectError(Runnable action, String name) {
    try {
      action.run();
    } catch (RuntimeException expected) {
      passed++;
      System.out.println("ok  - " + name + " (" + expected.getMessage() + ")");
      return;
    }
    throw new AssertionError("FAILED (no error): " + name);
  }
}
