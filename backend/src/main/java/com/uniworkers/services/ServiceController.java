package com.uniworkers.services;

import java.math.BigDecimal;
import java.util.List;

public class ServiceController {
  private final ServiceService serviceService;

  public ServiceController(ServiceService serviceService) {
    this.serviceService = serviceService;
  }

  /** Guests can call this: browse, search, filter and sort. */
  public List<Service> browse(String category, String keyword, String sortBy) {
    return serviceService.browse(category, keyword, sortBy);
  }

  public Service getService(long serviceId) {
    return serviceService.getService(serviceId);
  }

  public List<Service> myServices(String workerId) {
    return serviceService.listByWorker(workerId);
  }

  public Service create(String workerId, String category, String title,
      String description, BigDecimal price, String priceUnit) {
    return serviceService.createService(workerId, category, title, description, price, priceUnit);
  }

  public Service update(long serviceId, String workerId, String category, String title,
      String description, BigDecimal price, String priceUnit) {
    return serviceService.updateService(serviceId, workerId, category, title,
        description, price, priceUnit);
  }

  public Service pause(long serviceId, String workerId) {
    return serviceService.setStatus(serviceId, workerId, ServiceStatus.INACTIVE);
  }

  public Service activate(long serviceId, String workerId) {
    return serviceService.setStatus(serviceId, workerId, ServiceStatus.ACTIVE);
  }

  public void remove(long serviceId, String workerId) {
    serviceService.removeService(serviceId, workerId);
  }
}
