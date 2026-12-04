import { WorkerCard } from "../../components/WorkerCard.js";
import { market } from "../../services/MarketService.js";

export class HomeScreen {
  render(category = "All", query = "") {
    const workers = market.browse(category, query);

    const list = workers.length
      ? workers.map(worker => new WorkerCard(worker).render()).join("")
      : `<p class="empty-state">No workers match your search.</p>`;

    return `<section class="home-screen"><h2>Available workers</h2>${list}</section>`;
  }
}