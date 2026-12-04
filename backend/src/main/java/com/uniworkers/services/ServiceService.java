package com.uniworkers.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ServiceService {
  public static final List<String> CATEGORIES =
      Arrays.asList("Tutors", "Designers", "Programmers", "Others");

  private final Map<Long, Service> servicesById = new LinkedHashMap<>();
  private long nextId = 1;

  public synchronized Service createService(String workerId, String category,
      String title, String description, BigDecimal price, String priceUnit) {
    requireText(workerId, "Worker ID is required");
    Service service = new Service(nextId, workerId.trim(), "Others", "", "", BigDecimal.ZERO, "");
    applyDetails(service, category, title, description, price, priceUnit);
    servicesById.put(nextId, service);
    nextId++;
    return service;
  }

  public synchronized Service updateService(long serviceId, String workerId,
      String category, String title, String description, BigDecimal price,
      String priceUnit) {
    Service service = requireOwned(serviceId, workerId);
    applyDetails(service, category, title, description, price, priceUnit);
    return service;
  }

  /** Worker pauses (INACTIVE) or re-opens (ACTIVE) a listing. */
  public synchronized Service setStatus(long serviceId, String workerId, ServiceStatus status) {
    if (status == null || status == ServiceStatus.REMOVED) {
      throw new IllegalArgumentException("Use removeService to delete a listing");
    }
    Service service = requireOwned(serviceId, workerId);
    service.setStatus(status);
    return service;
  }

  /** Soft delete: the row stays so old orders and reviews still resolve. */
  public synchronized void removeService(long serviceId, String workerId) {
    requireOwned(serviceId, workerId).setStatus(ServiceStatus.REMOVED);
  }

  /** Admin moderation (no ownership check). */
  public synchronized void removeServiceAsAdmin(long serviceId) {
    getService(serviceId).setStatus(ServiceStatus.REMOVED);
  }

  public synchronized Service getService(long serviceId) {
    Service service = servicesById.get(serviceId);
    if (service == null) {
      throw new IllegalArgumentException("Service not found");
    }
    return service;
  }

  /**
   * Public browse feed: only ACTIVE listings.
   *
   * @param category null/blank/"All" for every category
   * @param keyword  null/blank for no search; matches title, description, category
   * @param sortBy   "rating" (default), "price_asc", "price_desc", "newest"
   */
  public synchronized List<Service> browse(String category, String keyword, String sortBy) {
    String term = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
    boolean anyCategory = category == null || category.isBlank() || "All".equalsIgnoreCase(category);

    List<Service> result = new ArrayList<>();
    for (Service service : servicesById.values()) {
      if (service.getStatus() != ServiceStatus.ACTIVE) continue;
      if (!anyCategory && !service.getCategory().equalsIgnoreCase(category)) continue;
      if (!term.isEmpty() && !matches(service, term)) continue;
      result.add(service);
    }
    result.sort(comparatorFor(sortBy));
    return result;
  }

  /** Worker dashboard: every non-removed listing the worker owns. */
  public synchronized List<Service> listByWorker(String workerId) {
    requireText(workerId, "Worker ID is required");
    List<Service> result = new ArrayList<>();
    for (Service service : servicesById.values()) {
      if (service.getWorkerId().equals(workerId.trim())
          && service.getStatus() != ServiceStatus.REMOVED) {
        result.add(service);
      }
    }
    return result;
  }

  /** Used by ReviewService after a client review is saved. */
  public synchronized void updateRatingSummary(long serviceId, double average, int count) {
    double rounded = Math.round(average * 10.0) / 10.0;
    getService(serviceId).setRatingSummary(rounded, count);
  }

  private Service requireOwned(long serviceId, String workerId) {
    Service service = getService(serviceId);
    requireText(workerId, "Worker ID is required");
    if (!service.getWorkerId().equals(workerId.trim())) {
      throw new SecurityException("You can only manage your own listings");
    }
    if (service.getStatus() == ServiceStatus.REMOVED) {
      throw new IllegalStateException("This listing was removed");
    }
    return service;
  }

  private void applyDetails(Service service, String category, String title,
      String description, BigDecimal price, String priceUnit) {
    requireText(title, "Title is required");
    requireText(priceUnit, "Price unit is required (e.g. hour, page, project)");
    if (title.trim().length() > 150) {
      throw new IllegalArgumentException("Title must be 150 characters or fewer");
    }
    if (price == null || price.signum() < 0) {
      throw new IllegalArgumentException("Price must be zero or more");
    }
    String matched = null;
    for (String known : CATEGORIES) {
      if (known.equalsIgnoreCase(category == null ? "" : category.trim())) matched = known;
    }
    if (matched == null) {
      throw new IllegalArgumentException("Invalid category. Choose one of " + CATEGORIES);
    }

    service.setCategory(matched);
    service.setTitle(title.trim());
    service.setDescription(description == null ? "" : description.trim());
    service.setPrice(price);
    service.setPriceUnit(priceUnit.trim());
  }

  private boolean matches(Service service, String term) {
    return service.getTitle().toLowerCase(Locale.ROOT).contains(term)
        || service.getDescription().toLowerCase(Locale.ROOT).contains(term)
        || service.getCategory().toLowerCase(Locale.ROOT).contains(term);
  }

  private Comparator<Service> comparatorFor(String sortBy) {
    String key = sortBy == null ? "rating" : sortBy.toLowerCase(Locale.ROOT);
    switch (key) {
      case "price_asc":
        return Comparator.comparing(Service::getPrice);
      case "price_desc":
        return Comparator.comparing(Service::getPrice).reversed();
      case "newest":
        return Comparator.comparing(Service::getCreatedAt).reversed();
      default:
        return Comparator.comparingDouble(Service::getRating).reversed()
            .thenComparing(Comparator.comparingInt(Service::getReviewCount).reversed());
    }
  }

  private void requireText(String value, String message) {
    if (value == null || value.trim().isEmpty()) {
      throw new IllegalArgumentException(message);
    }
  }
}
