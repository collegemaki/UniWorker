package com.uniworkers.hiring;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HiringService {
    private final Map<Long, HiringRequest> requests = new HashMap<>();
    private long nextRequestId = 1;

    public HiringRequest createRequest(
            long clientId,
            long serviceId,
            String notes,
            LocalDateTime preferredDate,
            String paymentMethod) {

        if (clientId <= 0 || serviceId <= 0) {
            throw new IllegalArgumentException("Client ID and service ID must be positive.");
        }

        String method = paymentMethod == null
                ? ""
                : paymentMethod.trim().toUpperCase(Locale.ROOT);

        if (!method.equals("CASH") && !method.equals("GCASH") && !method.equals("MAYA")) {
            throw new IllegalArgumentException("Payment method must be CASH, GCASH, or MAYA.");
        }

        HiringRequest request = new HiringRequest(
                nextRequestId++, clientId, serviceId, notes, preferredDate, method);

        requests.put(request.getId(), request);
        return request;
    }

    public HiringRequest getRequest(long requestId) {
        HiringRequest request = requests.get(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Hiring request not found.");
        }
        return request;
    }

    public static class HiringRequest {
        private final long id;
        private final long clientId;
        private final long serviceId;
        private final String notes;
        private final LocalDateTime preferredDate;
        private final String paymentMethod;
        private final String status;

        private HiringRequest(
                long id,
                long clientId,
                long serviceId,
                String notes,
                LocalDateTime preferredDate,
                String paymentMethod) {
            this.id = id;
            this.clientId = clientId;
            this.serviceId = serviceId;
            this.notes = notes;
            this.preferredDate = preferredDate;
            this.paymentMethod = paymentMethod;
            this.status = "PENDING";
        }

        public long getId() {
            return id;
        }

        public long getClientId() {
            return clientId;
        }

        public long getServiceId() {
            return serviceId;
        }

        public String getNotes() {
            return notes;
        }

        public LocalDateTime getPreferredDate() {
            return preferredDate;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public String getStatus() {
            return status;
        }
    }
}
