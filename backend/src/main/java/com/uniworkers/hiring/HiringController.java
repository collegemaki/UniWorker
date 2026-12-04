package com.uniworkers.hiring;

import java.time.LocalDateTime;

public class HiringController {
    private final HiringService hiringService;

    public HiringController(HiringService hiringService) {
        this.hiringService = hiringService;
    }

    public HiringService.HiringRequest createRequest(
            long clientId,
            long serviceId,
            String notes,
            LocalDateTime preferredDate,
            String paymentMethod) {
        return hiringService.createRequest(
                clientId, serviceId, notes, preferredDate, paymentMethod);
    }

    public HiringService.HiringRequest getRequest(long requestId) {
        return hiringService.getRequest(requestId);
    }
}
