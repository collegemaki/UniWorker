import { WORKERS } from "../data/workers.js";


const KEYS = {
  services: "uniworkers.services",
  orders: "uniworkers.orders",
  reviews: "uniworkers.reviews",
  users: "uniworkers.users"
};

export const PAYMENT_METHODS = ["CASH", "GCASH", "MAYA"];
export const CATEGORY_LIST = ["Tutors", "Designers", "Programmers", "Others"];
export const STATUS_LABEL = {
  PENDING: "Pending",
  ACCEPTED: "Accepted",
  IN_PROGRESS: "In progress",
  DELIVERED: "Delivered",
  COMPLETED: "Completed",
  CANCELLED: "Cancelled"
};

const WORKER_STEPS = {
  accept: { from: "PENDING", to: "ACCEPTED" },
  start: { from: "ACCEPTED", to: "IN_PROGRESS" },
  deliver: { from: "IN_PROGRESS", to: "DELIVERED" },
  decline: { from: "PENDING", to: "CANCELLED" }
};
const AUTO_NEXT = { PENDING: "accept", ACCEPTED: "start", IN_PROGRESS: "deliver" };

function read(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function write(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    throw new Error("Could not save. Browser storage is unavailable.");
  }
}

function nextId(list) {
  return list.reduce((max, item) => Math.max(max, item.id), 0) + 1;
}

function seedServices() {
  return WORKERS.map(worker => ({
    id: worker.id,
    ownerEmail: null,
    workerName: worker.name,
    title: worker.role,
    category: worker.cat,
    description: "",
    price: Number(String(worker.price).replace(/[^\d.]/g, "")),
    unit: worker.unit,
    status: "ACTIVE",
    verified: worker.verified,
    baseRating: worker.rating,
    baseCount: worker.reviews
  }));
}

export class MarketService {
  constructor() {
    if (!localStorage.getItem(KEYS.services)) {
      write(KEYS.services, seedServices());
    }
  }

  get services() { return read(KEYS.services, []); }
  get orders() { return read(KEYS.orders, []); }
  get reviews() { return read(KEYS.reviews, []); }

  /* ---------- services ---------- */

  ratingOf(service) {
    const clientReviews = this.reviews.filter(
      review => review.serviceId === service.id && review.role === "client"
    );
    const count = service.baseCount + clientReviews.length;
    if (count === 0) return { rating: 0, count: 0 };
    const total = service.baseRating * service.baseCount +
      clientReviews.reduce((sum, review) => sum + review.rating, 0);
    return { rating: total / count, count };
  }

  toView(service) {
    const { rating, count } = this.ratingOf(service);
    return {
      id: service.id,
      name: service.workerName,
      role: service.title,
      cat: service.category,
      rating,
      reviews: count,
      price: `₱${service.price.toLocaleString("en-PH")}`,
      unit: service.unit,
      verified: service.verified
    };
  }

  browse(category = "All", query = "") {
    const term = query.trim().toLowerCase();
    return this.services
      .filter(service => service.status === "ACTIVE")
      .filter(service => category === "All" || service.category === category)
      .filter(service => !term ||
        `${service.workerName} ${service.title} ${service.category} ${service.description}`
          .toLowerCase().includes(term))
      .map(service => this.toView(service))
      .sort((a, b) => b.rating - a.rating || b.reviews - a.reviews);
  }

  getService(id) {
    return this.services.find(service => service.id === id) || null;
  }

  servicesOf(email) {
    return this.services.filter(service => service.ownerEmail === email);
  }

  createService(user, { category, title, description, price, unit }) {
    if (!user || user.role !== "worker") {
      throw new Error("Only worker accounts can post services.");
    }
    if (!CATEGORY_LIST.includes(category)) {
      throw new Error(`Invalid category. Choose one of [${CATEGORY_LIST.join(", ")}]`);
    }
    const cleanTitle = String(title || "").trim();
    const cleanUnit = String(unit || "").trim();
    const cleanPrice = Number(price);
    if (!cleanTitle) throw new Error("Title is required.");
    if (!cleanUnit) throw new Error("Please say what the price is for (hour, page, project...).");
    if (!Number.isFinite(cleanPrice) || cleanPrice <= 0) {
      throw new Error("Price must be greater than 0.");
    }

    const services = this.services;
    const service = {
      id: nextId(services),
      ownerEmail: user.email,
      workerName: user.name,
      title: cleanTitle,
      category,
      description: String(description || "").trim().slice(0, 300),
      price: cleanPrice,
      unit: cleanUnit,
      status: "ACTIVE",
      verified: false,
      baseRating: 0,
      baseCount: 0
    };
    services.push(service);
    write(KEYS.services, services);
    return service;
  }

  ownedService(id, user) {
    const services = this.services;
    const service = services.find(item => item.id === id);
    if (!service) throw new Error("Service not found");
    if (!user || service.ownerEmail !== user.email) {
      throw new Error("You can only manage your own listings");
    }
    return { services, service };
  }

  setServiceStatus(id, user, status) {
    const { services, service } = this.ownedService(id, user);
    service.status = status;
    write(KEYS.services, services);
    return service;
  }

  removeService(id, user) {
    const { services } = this.ownedService(id, user);
    write(KEYS.services, services.filter(service => service.id !== id));
  }

  /* ---------- orders ---------- */

  placeOrder(user, serviceId, { payment, notes }) {
    if (!user) throw new Error("Please sign in first.");
    if (user.role === "admin") throw new Error("Administrators cannot hire workers.");
    const service = this.getService(serviceId);
    if (!service || service.status !== "ACTIVE") {
      throw new Error("This service is not available right now");
    }
    if (service.ownerEmail && service.ownerEmail === user.email) {
      throw new Error("You cannot hire your own service");
    }
    if (!PAYMENT_METHODS.includes(payment)) {
      throw new Error("Payment method must be CASH, GCASH, or MAYA");
    }
    const cleanNotes = String(notes || "").trim();
    if (cleanNotes.length > 1000) throw new Error("Notes must be 1000 characters or fewer");

    const orders = this.orders;
    const order = {
      id: nextId(orders),
      serviceId: service.id,
      serviceTitle: service.title,
      workerName: service.workerName,
      workerEmail: service.ownerEmail,
      clientEmail: user.email,
      clientName: user.name,
      price: service.price,
      unit: service.unit,
      payment,
      notes: cleanNotes,
      status: "PENDING",
      createdAt: Date.now()
    };
    orders.push(order);
    write(KEYS.orders, orders);
    return order;
  }

  findOrder(orders, id) {
    const order = orders.find(item => item.id === id);
    if (!order) throw new Error("Order not found");
    return order;
  }

  /** action: accept | start | deliver | decline. demo=true lets the client
   *  play the worker for sample (seeded) workers that have no account. */
  workerStep(orderId, user, action, { demo = false } = {}) {
    const orders = this.orders;
    const order = this.findOrder(orders, orderId);
    const isDemo = demo && order.workerEmail === null && user && order.clientEmail === user.email;
    if (!isDemo && (!user || order.workerEmail !== user.email)) {
      throw new Error("Only the worker of this order can do that");
    }
    const step = WORKER_STEPS[action === "auto" ? AUTO_NEXT[order.status] : action];
    if (!step) throw new Error(`Nothing more to do for a ${STATUS_LABEL[order.status].toLowerCase()} order`);
    if (order.status !== step.from) {
      throw new Error(`Order must be ${step.from} but is ${order.status}`);
    }
    order.status = step.to;
    write(KEYS.orders, orders);
    return order;
  }

  confirmCompletion(orderId, user) {
    const orders = this.orders;
    const order = this.findOrder(orders, orderId);
    if (!user || order.clientEmail !== user.email) {
      throw new Error("Only the client can confirm completion");
    }
    if (order.status !== "DELIVERED") {
      throw new Error(`Order must be DELIVERED but is ${order.status}`);
    }
    order.status = "COMPLETED";
    write(KEYS.orders, orders);
    return order;
  }

  cancel(orderId, user) {
    const orders = this.orders;
    const order = this.findOrder(orders, orderId);
    if (!user || (order.clientEmail !== user.email && order.workerEmail !== user.email)) {
      throw new Error("You are not part of this order");
    }
    if (order.status !== "PENDING" && order.status !== "ACCEPTED") {
      throw new Error(
        `Only pending or accepted orders can be cancelled (current: ${order.status})`);
    }
    order.status = "CANCELLED";
    write(KEYS.orders, orders);
    return order;
  }

  ordersAsClient(email) {
    return this.orders.filter(order => order.clientEmail === email).reverse();
  }

  ordersAsWorker(email) {
    return this.orders.filter(order => order.workerEmail === email).reverse();
  }

  earnings(email) {
    return this.ordersAsWorker(email)
      .filter(order => order.status === "COMPLETED")
      .reduce((sum, order) => sum + order.price, 0);
  }

  /* ---------- reviews ---------- */

  hasReviewed(orderId, email) {
    return this.reviews.some(review => review.orderId === orderId && review.reviewerEmail === email);
  }

  addReview(orderId, user, rating, comment) {
    const orders = this.orders;
    const order = this.findOrder(orders, orderId);
    const role = user && order.clientEmail === user.email ? "client"
      : user && order.workerEmail === user.email ? "worker" : null;
    if (!role) throw new Error("Only the client or worker of this order can review it");
    if (order.status !== "COMPLETED") throw new Error("Only completed orders can be reviewed");
    const stars = Number(rating);
    if (!Number.isInteger(stars) || stars < 1 || stars > 5) {
      throw new Error("Rating must be between 1 and 5");
    }
    if (this.hasReviewed(orderId, user.email)) throw new Error("You already reviewed this order");

    const reviews = this.reviews;
    reviews.push({
      id: nextId(reviews),
      orderId,
      serviceId: order.serviceId,
      reviewerEmail: user.email,
      role,
      rating: stars,
      comment: String(comment || "").trim().slice(0, 500),
      createdAt: Date.now()
    });
    write(KEYS.reviews, reviews);
  }

  /* ---------- admin ---------- */

  pendingVerification() {
    return this.services.filter(service => !service.verified && service.status === "ACTIVE");
  }

  verify(serviceId) {
    const services = this.services;
    const service = services.find(item => item.id === serviceId);
    if (!service) throw new Error("Service not found");
    services.forEach(item => {
      if (item.workerName === service.workerName && item.ownerEmail === service.ownerEmail) {
        item.verified = true;
      }
    });
    write(KEYS.services, services);
  }

  counts() {
    const users = read(KEYS.users, []);
    return {
      students: users.filter(user => user.role === "student").length,
      workers: users.filter(user => user.role === "worker").length,
      orders: this.orders.length
    };
  }
}

export const market = new MarketService();