import { market } from "../../services/MarketService.js";
import { esc } from "../../shared/escape.js";

export class AdminScreen {
  render() {
    const counts = market.counts();
    const pending = market.pendingVerification();
    const rows = pending.length
      ? pending.map(service => `<div class="admin-row">
          <span>${esc(service.workerName)}<small>${esc(service.title)}</small></span>
          <button type="button" data-verify="${service.id}">Approve</button>
        </div>`).join("")
      : `<p class="empty-state">Everyone is verified.</p>`;

    return `
      <section class="admin-screen">
        <header class="admin-header">
          <p class="admin-eyebrow">Administration</p>
          <h2>System overview</h2>
        </header>
        <div class="admin-stats">
          <article><strong>${counts.students}</strong><span>Students</span></article>
          <article><strong>${counts.workers}</strong><span>Workers</span></article>
          <article><strong>${counts.orders}</strong><span>Orders</span></article>
        </div>
        <div class="admin-panel">
          <h3>Pending verification</h3>
          ${rows}
        </div>
      </section>
    `;
  }
}