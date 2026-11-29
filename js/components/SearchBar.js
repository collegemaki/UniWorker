import { icon } from "../shared/icons.js";

export class SearchBar {
  render(query = "") {
    const safe = String(query).replace(/[&<>"']/g, char => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[char]);

    return `<div class="search">
      ${icon("search")}
      <input class="search-input" type="search" data-search
        placeholder="Search tutors, designers, programmers…"
        aria-label="Search workers" value="${safe}" autocomplete="off">
    </div>`;
  }
}
