import { icon } from "../shared/icons.js";
import { esc } from "../shared/escape.js";

export class WorkerCard {
  constructor(worker) {
    this.worker = worker;
  }

  render() {
    const worker = this.worker;
    const rounded = Math.round(worker.rating);
    const stars = "★".repeat(rounded) + "☆".repeat(5 - rounded);
    const ratingText = worker.reviews > 0
      ? `${worker.rating.toFixed(1)} (${worker.reviews})`
      : "New";
    const initials = worker.name.split(" ").map(part => part[0]).join("").slice(0, 2);
    const badge = worker.verified
      ? `<span class="badge">${icon("check")}Verified</span>`
      : "";

    return `<article class="card">
      <div class="avatar" aria-hidden="true">${esc(initials)}</div>
      <div class="info">
        <div class="name">${esc(worker.name)} ${badge}</div>
        <div class="role">${esc(worker.role)}</div>
        <div class="stars" aria-label="${ratingText} stars">${stars}<span>${ratingText}</span></div>
        <div class="row">
          <div class="price">${esc(worker.price)} <small>/ ${esc(worker.unit)}</small></div>
          <button class="hire" data-hire="${worker.id}">Hire</button>
        </div>
      </div>
    </article>`;
  }
}