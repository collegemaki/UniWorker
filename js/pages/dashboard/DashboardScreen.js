import { CATEGORY_LIST, STATUS_LABEL, market } from "../../services/MarketService.js";
import { esc } from "../../shared/escape.js";

const peso = amount => `₱${amount.toLocaleString("en-PH")}`;
const ACTIVE = ["ACCEPTED", "IN_PROGRESS", "DELIVERED"];

function button(label, attrs, alt = false) {
  return `<button type="button" class="mini${alt ? " alt" : ""}" ${attrs}>${label}</button>`;
}

export class DashboardScreen {
  render(user) {
    if (!user) {
      return `<section class="dashboard-screen"><p class="empty-state">Sign in to see your dashboard.</p></section>`;
    }
    if (user.role === "admin") {
      return `<section class="dashboard-screen">
        <header class="dashboard-header"><p class="dashboard-eyebrow">Dashboard</p><h2>Administrator</h2></header>
        <p class="empty-state">The administrator account has no orders. Use the Admin tab.</p>
      </section>`;
    }

    const isWorker = user.role === "worker";
    const mine = market.ordersAsClient(user.email);
    const jobs = isWorker ? market.ordersAsWorker(user.email) : [];

    const stats = isWorker
      ? [
        [jobs.filter(job => ACTIVE.includes(job.status)).length, "Active jobs"],
        [jobs.filter(job => job.status === "COMPLETED").length, "Completed"],
        [peso(market.earnings(user.email)), "Earnings"]
      ]
      : [
        [mine.length, "Orders placed"],
        [mine.filter(order => ACTIVE.includes(order.status) || order.status === "PENDING").length, "In progress"],
        [mine.filter(order => order.status === "COMPLETED").length, "Completed"]
      ];

    return `<section class="dashboard-screen">
      <header class="dashboard-header">
        <p class="dashboard-eyebrow">${isWorker ? "Worker dashboard" : "My dashboard"}</p>
        <h2>${isWorker ? "My work" : "My orders"}</h2>
      </header>
      <div class="dashboard-stats">
        ${stats.map(([value, label]) => `<article><strong>${value}</strong><span>${label}</span></article>`).join("")}
      </div>
      ${isWorker ? this.incomingJobs(jobs) + this.myServices(user) : ""}
      ${this.myOrders(mine, user, isWorker)}
    </section>`;
  }

  incomingJobs(jobs) {
    const rows = jobs.length
      ? jobs.map(job => {
        const id = `data-id="${job.id}"`;
        const actions = {
          PENDING: button("Accept", `data-order-action="accept" ${id}`) +
            button("Decline", `data-order-action="decline" ${id}`, true),
          ACCEPTED: button("Start work", `data-order-action="start" ${id}`) +
            button("Cancel", `data-order-action="cancel" ${id}`, true),
          IN_PROGRESS: button("Mark delivered", `data-order-action="deliver" ${id}`),
          DELIVERED: "<small>Waiting for client to confirm</small>"
        }[job.status] || "";
        return this.orderRow(job, `From ${esc(job.clientName)}`, actions);
      }).join("")
      : `<p class="empty-state">No jobs yet. When someone hires you, it shows up here.</p>`;
    return `<div class="dashboard-panel"><h3>Incoming jobs</h3>${rows}</div>`;
  }

  myServices(user) {
    const services = market.servicesOf(user.email);
    const rows = services.length
      ? services.map(service => {
        const paused = service.status !== "ACTIVE";
        return `<div class="dashboard-row">
          <span><strong>${esc(service.title)}</strong>
            <small>${esc(service.category)} · ${peso(service.price)} / ${esc(service.unit)}${paused ? " · Paused" : ""}</small></span>
          <div class="job-actions">
            ${button(paused ? "Activate" : "Pause", `data-service-action="${paused ? "activate" : "pause"}" data-id="${service.id}"`)}
            ${button("Remove", `data-service-action="remove" data-id="${service.id}"`, true)}
          </div>
        </div>`;
      }).join("")
      : `<p class="empty-state">You have not posted a service yet.</p>`;

    return `<div class="dashboard-panel"><h3>My services</h3>${rows}</div>
      <form class="service-form" data-service-form>
        <h3>Post a service</h3>
        <label>Title<input name="title" maxlength="60" placeholder="e.g. Math tutoring" required></label>
        <label>Category<select name="category">${CATEGORY_LIST.map(c => `<option>${c}</option>`).join("")}</select></label>
        <label>Price (₱)<input name="price" type="number" min="1" step="1" required></label>
        <label>Per<input name="unit" maxlength="20" placeholder="hour, page, project" required></label>
        <label>Description<textarea name="description" maxlength="300" rows="3"></textarea></label>
        <button class="account-primary" type="submit">Post service</button>
      </form>`;
  }

  myOrders(orders, user, isWorker) {
    const rows = orders.length
      ? orders.map(order => {
        const id = `data-id="${order.id}"`;
        const parts = [];
        if (order.status === "PENDING" || order.status === "ACCEPTED") {
          parts.push(button("Cancel", `data-order-action="cancel" ${id}`, true));
        }
        if (order.status === "DELIVERED") {
          parts.push(button("Confirm done", `data-order-action="confirm" ${id}`));
        }
        if (order.status === "COMPLETED" && !market.hasReviewed(order.id, user.email)) {
          parts.push(button("Review", `data-review-open="${order.id}"`));
        }
        if (order.workerEmail === null && ["PENDING", "ACCEPTED", "IN_PROGRESS"].includes(order.status)) {
          parts.push(button("Demo: next step", `data-order-action="demo" ${id}`, true));
        }
        return this.orderRow(order, `With ${esc(order.workerName)}`, parts.join(""));
      }).join("")
      : `<p class="empty-state">You have not hired anyone yet. Go to Home and tap Hire.</p>`;

    return `<div class="dashboard-panel"><h3>${isWorker ? "Services I hired" : "My orders"}</h3>${rows}</div>
      <p class="demo-note">"Demo: next step" pretends to be the sample worker, since sample workers have no account.</p>`;
  }

  orderRow(order, who, actions) {
    return `<div class="dashboard-row job-row">
      <span>
        <strong>${esc(order.serviceTitle)}</strong>
        <small>${who} · ${peso(order.price)} / ${esc(order.unit)} · ${esc(order.payment)}</small>
        ${order.notes ? `<small>“${esc(order.notes)}”</small>` : ""}
      </span>
      <div class="job-side">
        <b class="status status-${order.status}">${STATUS_LABEL[order.status]}</b>
        <div class="job-actions">${actions}</div>
      </div>
    </div>`;
  }
}