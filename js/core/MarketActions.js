import { PAYMENT_METHODS, market } from "../services/MarketService.js";
import { esc } from "../shared/escape.js";

/** Handles the Hire / order / review / service buttons so App.js stays small. */
export class MarketActions {
  constructor(app) {
    this.app = app;
  }

  get user() {
    return this.app.auth.user;
  }

  handleClick(button) {
    const data = button.dataset;

    if (data.hire) {
      if (!this.app.auth.isAuthenticated()) return false; // App.js opens the sign-up box
      this.openHire(Number(data.hire));
      return true;
    }
    if (data.orderAction) {
      this.run(() => this.orderAction(data.orderAction, Number(data.id)));
      return true;
    }
    if (data.reviewOpen) {
      this.openReview(Number(data.reviewOpen));
      return true;
    }
    if (data.serviceAction) {
      this.run(() => this.serviceAction(data.serviceAction, Number(data.id)));
      return true;
    }
    if (data.verify) {
      this.run(() => {
        market.verify(Number(data.verify));
        return "Worker verified.";
      });
      return true;
    }
    return false;
  }

  handleSubmit(event) {
    if (!event.target.matches("[data-service-form]")) return false;
    event.preventDefault();
    const form = new FormData(event.target);
    this.run(() => {
      market.createService(this.user, {
        title: form.get("title"),
        category: form.get("category"),
        price: form.get("price"),
        unit: form.get("unit"),
        description: form.get("description")
      });
      return "Service posted. It now shows on Home.";
    });
    return true;
  }

  orderAction(action, id) {
    switch (action) {
      case "accept": market.workerStep(id, this.user, "accept"); return "Order accepted.";
      case "start": market.workerStep(id, this.user, "start"); return "Work started.";
      case "deliver": market.workerStep(id, this.user, "deliver"); return "Marked as delivered.";
      case "decline": market.workerStep(id, this.user, "decline"); return "Order declined.";
      case "demo": market.workerStep(id, this.user, "auto", { demo: true }); return "Sample worker moved the order forward.";
      case "confirm": market.confirmCompletion(id, this.user); return "Order completed. You can leave a review.";
      case "cancel": market.cancel(id, this.user); return "Order cancelled.";
      default: throw new Error("Unknown action.");
    }
  }

  serviceAction(action, id) {
    if (action === "pause") {
      market.setServiceStatus(id, this.user, "INACTIVE");
      return "Service paused. It is hidden from Home.";
    }
    if (action === "activate") {
      market.setServiceStatus(id, this.user, "ACTIVE");
      return "Service is live again.";
    }
    market.removeService(id, this.user);
    return "Service removed.";
  }

  /** Runs an action, shows its message (or the error), then redraws in place. */
  run(action) {
    try {
      const message = action();
      this.refresh();
      this.app.toast(message);
    } catch (error) {
      this.app.toast(error.message);
    }
  }

  refresh() {
    const main = this.app.root.querySelector(".main");
    const top = main ? main.scrollTop : 0;
    this.app.draw();
    const fresh = this.app.root.querySelector(".main");
    if (fresh) fresh.scrollTop = top;
  }

  openHire(serviceId) {
    const service = market.getService(serviceId);
    if (!service) {
      this.app.toast("This service is not available right now");
      return;
    }
    this.openModal(`
      <p class="auth-eyebrow">Hire</p>
      <h2>${esc(service.title)}</h2>
      <p class="auth-message">${esc(service.workerName)} · ₱${service.price.toLocaleString("en-PH")} / ${esc(service.unit)}</p>
      <label>Payment method
        <select name="payment">${PAYMENT_METHODS.map(method => `<option>${method}</option>`).join("")}</select>
      </label>
      <label>Notes for the worker
        <textarea name="notes" rows="3" maxlength="1000" placeholder="What do you need?"></textarea>
      </label>
      <button class="auth-submit" type="submit">Send request</button>
    `, form => {
      market.placeOrder(this.user, serviceId, {
        payment: form.get("payment"),
        notes: form.get("notes")
      });
      this.app.state.tab = "dashboard";
      return "Request sent. Track it in your dashboard.";
    });
  }

  openReview(orderId) {
    this.openModal(`
      <p class="auth-eyebrow">Review</p>
      <h2>How did it go?</h2>
      <label>Rating
        <select name="rating">
          <option value="5">★★★★★ Excellent</option>
          <option value="4">★★★★ Good</option>
          <option value="3">★★★ Okay</option>
          <option value="2">★★ Poor</option>
          <option value="1">★ Bad</option>
        </select>
      </label>
      <label>Comment
        <textarea name="comment" rows="3" maxlength="500" placeholder="Optional"></textarea>
      </label>
      <button class="auth-submit" type="submit">Submit review</button>
    `, form => {
      market.addReview(orderId, this.user, form.get("rating"), form.get("comment"));
      return "Thanks for your review!";
    });
  }

  /** Small pop-up that reuses the login box styles. */
  openModal(innerHtml, onSubmit) {
    const existing = document.querySelector(".auth-modal");
    if (existing) existing.remove();

    const modal = document.createElement("div");
    modal.className = "auth-modal";
    modal.innerHTML = `
      <div class="auth-backdrop" data-auth-close></div>
      <form class="auth-dialog">
        <button class="auth-close" type="button" data-auth-close aria-label="Close">×</button>
        ${innerHtml}
      </form>`;
    document.body.appendChild(modal);

    modal.querySelectorAll("[data-auth-close]").forEach(close =>
      close.addEventListener("click", () => modal.remove())
    );
    modal.querySelector("form").addEventListener("submit", event => {
      event.preventDefault();
      try {
        const message = onSubmit(new FormData(event.currentTarget));
        modal.remove();
        this.refresh();
        this.app.toast(message);
      } catch (error) {
        this.app.toast(error.message);
      }
    });
  }
}