// ================= CONFIG =================
const API_BASE = "http://localhost:8080/api";
const BOOKS_API = `${API_BASE}/books`;
const PLACEHOLDER = "https://via.placeholder.com/150x220?text=No+Cover";

// ================= STATE =================
let books = [];
let filtered = [];
let currentDetail = null;
let cart = JSON.parse(localStorage.getItem("cart") || "[]");
let user = JSON.parse(localStorage.getItem("user") || "null");

// ================= UI REFS =================
const bookGrid = document.getElementById("bookGrid");
const searchInput = document.getElementById("searchInput");
const categoryFilter = document.getElementById("categoryFilter");
const sortSelect = document.getElementById("sortSelect");
const cartCount = document.getElementById("cartCount");
const addBookForm = document.getElementById("addBookForm");

// Modal
const detailModal = document.getElementById("detailModal");
const modalCover = document.getElementById("modalCover");
const modalTitle = document.getElementById("modalTitle");
const modalAuthor = document.getElementById("modalAuthor");
const modalPrice = document.getElementById("modalPrice");
const modalCategory = document.getElementById("modalCategory");
const modalDescription = document.getElementById("modalDescription");
const modalAddCart = document.getElementById("modalAddCart");
const modalDelete = document.getElementById("modalDelete");
const modalRecs = document.getElementById("modalRecs");
const modalSentiment = document.getElementById("modalSentiment");

// Chat widget
const chatBtn = document.getElementById("chatSend");
const chatInput = document.getElementById("chatMsg");
const chatBody = document.getElementById("chatBody");
const themeToggle = document.getElementById("themeToggle");

// ================= INIT =================
window.addEventListener("load", () => {
  loadBooks();
  bindUi();
  updateCartUI();
});

// ================= UI BINDING =================
function bindUi() {
  searchInput?.addEventListener("input", applyFilters);
  categoryFilter?.addEventListener("change", applyFilters);
  sortSelect?.addEventListener("change", applyFilters);

  addBookForm?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const form = e.target;
    const data = {
      title: form.title.value.trim(),
      author: form.author.value.trim(),
      price: parseFloat(form.price.value) || 0,
      imageUrl: form.imageUrl.value.trim() || null,
      category: form.category.value.trim() || null,
      description: form.description.value.trim() || null
    };
    try {
      const res = await fetch(BOOKS_API, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error("Failed to add book");
      form.reset();
      await loadBooks();
    } catch (err) {
      alert("Add book failed: " + err.message);
    }
  });

  document.getElementById("closeModal")?.addEventListener("click", hideModal);
  detailModal?.addEventListener("click", (ev) => {
    if (ev.target === detailModal) hideModal();
  });

  modalAddCart?.addEventListener("click", () => {
    if (!currentDetail) return;
    addToCart(currentDetail.id);
    hideModal();
  });

  modalDelete?.addEventListener("click", async () => {
    if (!currentDetail) return;
    if (!confirm("Delete this book?")) return;
    await deleteBook(currentDetail.id);
    hideModal();
  });

  chatBtn?.addEventListener("click", sendChat);
  chatInput?.addEventListener("keydown", (e) => e.key === "Enter" && sendChat());

  themeToggle?.addEventListener("click", toggleTheme);
}

// ================= LOAD BOOKS =================
async function loadBooks() {
  try {
    const res = await fetch(BOOKS_API);
    if (!res.ok) throw new Error("Failed to fetch books. Is backend running?");
    books = await res.json();
    books = books.map(b => ({...b, imageUrl: b.imageUrl || PLACEHOLDER, category: b.category || ""}));
    populateCategoryFilter();
    applyFilters();
  } catch (err) {
    alert("Could not load books: " + err.message);
  }
}

function populateCategoryFilter() {
  const categories = Array.from(new Set(books.map(b => (b.category || "").trim()).filter(Boolean))).sort();
  categoryFilter.innerHTML = `<option value="">All categories</option>`;
  categories.forEach(c => {
    const opt = document.createElement("option");
    opt.value = c;
    opt.textContent = c;
    categoryFilter.appendChild(opt);
  });
}

function applyFilters() {
  const q = searchInput?.value.trim().toLowerCase();
  const cat = categoryFilter?.value;
  const sort = sortSelect?.value;

  filtered = books.filter(b => {
    const matchQ = !q || (b.title && b.title.toLowerCase().includes(q)) || (b.author && b.author.toLowerCase().includes(q));
    const matchCat = !cat || (b.category && b.category === cat);
    return matchQ && matchCat;
  });

  if (sort === "price-asc") filtered.sort((a,b)=> (a.price||0)-(b.price||0));
  else if (sort === "price-desc") filtered.sort((a,b)=> (b.price||0)-(a.price||0));
  else if (sort === "title-asc") filtered.sort((a,b)=> (a.title||"").localeCompare(b.title||""));

  renderBooks();
}

function renderBooks() {
  bookGrid.innerHTML = "";
  if (!filtered.length) {
    bookGrid.innerHTML = "<p style='grid-column:1/-1;color:#666'>No books found.</p>";
    return;
  }
  filtered.forEach(b => {
    const div = document.createElement("div");
    div.className = "book";
    div.innerHTML = `
      <img class="book-cover" src="${escapeHtml(b.imageUrl)}" alt="${escapeHtml(b.title)}" />
      <h3>${escapeHtml(b.title)}</h3>
      <p class="muted">${escapeHtml(b.author || "")}</p>
      <p><strong>₹${(b.price || 0).toFixed(0)}</strong></p>
      <div class="actions">
        <button class="btn" data-id="${b.id}" data-action="view">View</button>
        <button class="btn secondary" data-id="${b.id}" data-action="cart">Add</button>
        <button class="btn danger" data-id="${b.id}" data-action="delete">Delete</button>
      </div>
    `;
    bookGrid.appendChild(div);

    div.querySelector("[data-action='view']").addEventListener("click", ()=> showDetails(b));
    div.querySelector("[data-action='cart']").addEventListener("click", ()=> addToCart(b.id));
    div.querySelector("[data-action='delete']").addEventListener("click", ()=> {
      if (confirm("Delete book?")) deleteBook(b.id);
    });
  });
}

// ================= MODAL & DETAILS =================
async function showDetails(book) {
  currentDetail = book;
  modalCover.src = book.imageUrl || PLACEHOLDER;
  modalTitle.textContent = book.title || "";
  modalAuthor.textContent = "Author: " + (book.author || "");
  modalPrice.textContent = "Price: ₹" + ((book.price||0).toFixed(0));
  modalCategory.textContent = book.category ? ("Category: " + book.category) : "";
  modalDescription.textContent = book.description || "";
  modalRecs.innerHTML = "<em>Loading recommendations...</em>";
  modalSentiment.innerHTML = "<em>Analyzing reviews...</em>";
  detailModal.classList.remove("hidden");

  // AI recommendations
  try {
    const recRes = await fetch(`${API_BASE}/recommend/book/${book.id}`);
    const recs = await recRes.json();
    if (recs.length) {
      modalRecs.innerHTML = recs.map(r => `
        <div class="rec-card" onclick="showDetails(${r.id})">
          <img src="${r.imageUrl || PLACEHOLDER}" alt="${r.title}" />
          <p>${r.title}</p>
        </div>
      `).join("");
    } else modalRecs.innerHTML = "<p>No similar books.</p>";
  } catch {
    modalRecs.innerHTML = "<p>Error loading recommendations.</p>";
  }

  // Sentiment analysis
  try {
    const sRes = await fetch(`${API_BASE}/reviews/summarize/${book.id}`);
    const sData = await sRes.json();
    modalSentiment.innerHTML = `<p><b>Summary:</b> ${sData.raw || sData.summary || "No data"}</p>`;
  } catch {
    modalSentiment.innerHTML = "<p>Error analyzing sentiment.</p>";
  }
}

function hideModal() {
  detailModal.classList.add("hidden");
  currentDetail = null;
}

// ================= CART =================
function addToCart(bookId) {
  const b = books.find(x=>x.id==bookId);
  if (!b) return;
  cart.push(bookId);
  localStorage.setItem("cart", JSON.stringify(cart));
  updateCartUI();
  alert(`Added "${b.title}" to cart.`);
}

function updateCartUI() {
  cart = JSON.parse(localStorage.getItem("cart") || "[]");
  if (cartCount) cartCount.textContent = cart.length;
}

// ================= PAYMENT (Razorpay) =================
async function checkout() {
  const total = cart.length * 500; // Example: ₹500 per book
  const res = await fetch(`${API_BASE}/pay/create`, {
    method: "POST",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify({ amount: total, userId: 1 })
  });
  const data = await res.json();

  const options = {
    key: data.key,
    amount: da
