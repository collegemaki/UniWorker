import { WorkerCard } from "../../components/WorkerCard.js";
import { WORKERS } from "../../data/workers.js";

export class HomeScreen {
  render(category = "All", query = "") {
    const term = query.trim().toLowerCase();
    const workers = WORKERS.filter(worker =>
      (category === "All" || worker.cat === category) &&
      (!term || `${worker.name} ${worker.role} ${worker.cat}`.toLowerCase().includes(term))
    );

    const list = workers.length
      ? workers.map(worker => new WorkerCard(worker).render()).join("")
      : `<p class="empty-state">No workers match your search.</p>`;

    return `<section class="home-screen"><h2>Available workers</h2>${list}</section>`;
  }
}
