// ----- CONFIG -----
const API = "http://localhost:8080/api/books"; // backend endpoint
const PLACEHOLDER = "https://via.placeholder.com/150x220?text=No+Cover";

// state
let books = [];
let filtered = [];
let currentDetail = null;
let cart = JSON.parse(localStorage.getItem("cart") || "[]");

// ui refs
const bookGrid = document.getElementById("bookGrid");
const searchInput = document.getElementById("searchInput");
const categoryFilter = document.getElementById("categoryFilter");
const sortSelect = document.getElementById("sortSelect");
const cartCount = document.getElementById("cartCount");
const addBookForm = document.getElementById("addBookForm");

// modal refs
const detailModal = document.getElementById("detailModal");
const closeModal = document.getElementById("closeModal");
const modalCover = document.getElementById("modalCover");
const modalTitle = document.getElementById("modalTitle");
const modalAuthor = document.getElementById("modalAuthor");
const modalPrice = document.getElementById("modalPrice");
const modalCategory = document.getElementById("modalCategory");
const modalDescription = document.getElementById("modalDescription");
const modalAddCart = document.getElementById("modalAddCart");
const modalDelete = document.getElementById("modalDelete");

// ----- init -----
window.addEventListener("load", () => {
  loadBooks();
  bindUi();
  updateCartUI();
});

function bindUi(){
  searchInput.addEventListener("input", applyFilters);
  categoryFilter.addEventListener("change", applyFilters);
  sortSelect.addEventListener("change", applyFilters);

  addBookForm.addEventListener("submit", async (e) => {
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
      const res = await fetch(API, {
        method: "POST",
        headers: {"Content-Type":"application/json"},
        body: JSON.stringify(data)
      });
      if (!res.ok) throw new Error("Failed to add book");
      form.reset();
      await loadBooks();
    } catch (err) {
      alert("Add book failed: " + err.message);
    }
  });

  // modal close
  document.getElementById("closeModal").addEventListener("click", hideModal);
  detailModal.addEventListener("click", (ev) => {
    if (ev.target === detailModal) hideModal();
  });

  modalAddCart.addEventListener("click", () => {
    if (!currentDetail) return;
    addToCart(currentDetail.id);
    hideModal();
  });

  modalDelete.addEventListener("click", async () => {
    if (!currentDetail) return;
    if (!confirm("Delete this book?")) return;
    await deleteBook(currentDetail.id);
    hideModal();
  });
}

// ----- data actions -----
async function loadBooks(){
  try {
    const res = await fetch(API);
    if (!res.ok) throw new Error("Failed to fetch books. Is the backend running?");
    books = await res.json();
    // ensure imageUrl field exists
    books = books.map(b => ({...b, imageUrl: b.imageUrl || null, category: b.category || ""}));
    populateCategoryFilter();
    applyFilters();
  } catch (err) {
    console.error(err);
    alert("Could not load books: " + err.message);
  }
}

function populateCategoryFilter(){
  const categories = Array.from(new Set(books.map(b => (b.category || "").trim()).filter(Boolean))).sort();
  // clear
  categoryFilter.innerHTML = `<option value="">All categories</option>`;
  categories.forEach(c => {
    const opt = document.createElement("option");
    opt.value = c; opt.textContent = c;
    categoryFilter.appendChild(opt);
  });
}

function applyFilters(){
  const q = searchInput.value.trim().toLowerCase();
  const cat = categoryFilter.value;
  const sort = sortSelect.value;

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

function renderBooks(){
  bookGrid.innerHTML = "";
  if (!filtered.length) {
    bookGrid.innerHTML = "<p style='grid-column:1/-1;color:#666'>No books found.</p>";
    return;
  }
  filtered.forEach(b => {
    const div = document.createElement("div");
    div.className = "book";
    const imgSrc = b.imageUrl || PLACEHOLDER;
    div.innerHTML = `
      <img class="book-cover" src="${escapeHtml(imgSrc)}" alt="${escapeHtml(b.title)}" />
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

// show modal
function showDetails(book){
  currentDetail = book;
  modalCover.src = book.imageUrl || PLACEHOLDER;
  modalTitle.textContent = book.title || "";
  modalAuthor.textContent = "Author: " + (book.author || "");
  modalPrice.textContent = "Price: ₹" + ((book.price||0).toFixed(0));
  modalCategory.textContent = book.category ? ("Category: " + book.category) : "";
  modalDescription.textContent = book.description || "";
  detailModal.classList.remove("hidden");
}

// hide modal
function hideModal(){
  detailModal.classList.add("hidden");
  currentDetail = null;
}

// add to cart (local demo)
function addToCart(bookId){
  const b = books.find(x=>x.id==bookId);
  if (!b) return;
  cart.push(bookId);
  localStorage.setItem("cart", JSON.stringify(cart));
  updateCartUI();
  alert(`Added "${b.title}" to cart.`);
}
function updateCartUI(){
  cart = JSON.parse(localStorage.getItem("cart") || "[]");
  cartCount.textContent = cart.length;
}

// delete
async function deleteBook(bookId){
  try {
    const res = await fetch(`${API}/${bookId}`, { method: "DELETE" });
    if (!res.ok) throw new Error("Delete failed");
    // reload
    await loadBooks();
  } catch (err) {
    alert("Delete failed: " + err.message);
  }
}

// simple escape for innerHTML inserted values
function escapeHtml(s){
  if (s === null || s === undefined) return "";
  return String(s)
    .replaceAll("&","&amp;")
    .replaceAll("<","&lt;")
    .replaceAll(">","&gt;")
    .replaceAll('"',"&quot;")
    .replaceAll("'","&#039;");
}
