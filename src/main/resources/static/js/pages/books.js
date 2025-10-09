class BooksPage {
    constructor() {
        this.apiService = new ApiService();
        this.currentPage = 0;
        this.hasMore = true;
        this.isLoading = false;
        this.filters = {
            search: '',
            minPrice: '',
            maxPrice: '',
            condition: '',
            sortBy: 'newest'
        };
        this.init();
    }

    init() {
        this.checkAuthState();
        this.setupEventListeners();
        this.loadBooks();
    }

    checkAuthState() {
        const token = Storage.getToken();
        const user = Storage.getUser();

        if (token && user) {
            document.getElementById('navAuth').style.display = 'none';
            document.getElementById('navUser').style.display = 'flex';
            document.getElementById('userName').textContent = user.username;
            this.updateCartCount();
        }
    }

    updateCartCount() {
        const cart = CartManager.getCart();
        document.getElementById('cartCount').textContent = cart.items.length;
    }

    setupEventListeners() {
        // Search
        document.getElementById('searchBtn').addEventListener('click', () => this.handleSearch());
        document.getElementById('searchInput').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.handleSearch();
        });

        // Filters
        document.getElementById('filtersToggle').addEventListener('click', () => this.toggleFilters());
        document.getElementById('applyFilters').addEventListener('click', () => this.applyFilters());
        document.getElementById('clearFilters').addEventListener('click', () => this.clearFilters());

        // View options
        document.querySelectorAll('.view-btn').forEach(btn => {
            btn.addEventListener('click', (e) => this.changeView(e.target.dataset.view));
        });

        // Load more
        document.getElementById('loadMoreBtn').addEventListener('click', () => this.loadMore());
        document.getElementById('resetSearch').addEventListener('click', () => this.resetSearch());

        // Logout
        document.getElementById('logoutBtn')?.addEventListener('click', () => {
            Storage.clear();
            window.location.reload();
        });

        // Modal events
        this.setupModalEvents();
    }

    setupModalEvents() {
        // Quick view modal
        const quickViewModal = document.getElementById('quickViewModal');
        const cartSuccessModal = document.getElementById('cartSuccessModal');

        quickViewModal.querySelector('.modal-close').addEventListener('click', () => {
            Modal.hide('quickViewModal');
        });

        cartSuccessModal.querySelector('#continueShopping').addEventListener('click', () => {
            Modal.hide('cartSuccessModal');
        });

        // Close modals on outside click
        [quickViewModal, cartSuccessModal].forEach(modal => {
            modal.addEventListener('click', (e) => {
                if (e.target === modal) {
                    Modal.hide(modal.id);
                }
            });
        });
    }

    toggleFilters() {
        const filtersPanel = document.getElementById('filtersPanel');
        filtersPanel.classList.toggle('active');
    }

    handleSearch() {
        const searchTerm = document.getElementById('searchInput').value.trim();
        this.filters.search = searchTerm;
        this.resetAndLoadBooks();
    }

    applyFilters() {
        this.filters.minPrice = document.getElementById('minPrice').value;
        this.filters.maxPrice = document.getElementById('maxPrice').value;
        this.filters.condition = document.getElementById('condition').value;
        this.filters.sortBy = document.getElementById('sortBy').value;

        this.resetAndLoadBooks();
        document.getElementById('filtersPanel').classList.remove('active');
    }

    clearFilters() {
        document.getElementById('minPrice').value = '';
        document.getElementById('maxPrice').value = '';
        document.getElementById('condition').value = '';
        document.getElementById('sortBy').value = 'newest';
        document.getElementById('searchInput').value = '';

        this.filters = {
            search: '',
            minPrice: '',
            maxPrice: '',
            condition: '',
            sortBy: 'newest'
        };

        this.resetAndLoadBooks();
        document.getElementById('filtersPanel').classList.remove('active');
    }

    changeView(view) {
        const booksGrid = document.getElementById('booksGrid');
        const viewBtns = document.querySelectorAll('.view-btn');

        viewBtns.forEach(btn => btn.classList.remove('active'));
        event.target.classList.add('active');

        booksGrid.classList.toggle('list-view', view === 'list');
    }

    resetAndLoadBooks() {
        this.currentPage = 0;
        this.hasMore = true;
        document.getElementById('booksGrid').innerHTML = '';
        this.loadBooks();
    }

    async loadBooks() {
        if (this.isLoading || !this.hasMore) return;

        this.isLoading = true;
        this.showLoadingState();

        try {
            const books = await this.apiService.getBooks();
            this.displayBooks(books);
            this.currentPage++;

            // For demo purposes, we'll assume we have more pages
            this.hasMore = books.length === 10; // Adjust based on your API

        } catch (error) {
            console.error('Eroare la încărcarea cărților:', error);
            this.showError('Eroare la încărcarea cărților');
        } finally {
            this.isLoading = false;
            this.hideLoadingState();
        }
    }

    async loadMore() {
        await this.loadBooks();
    }

    displayBooks(books) {
        const booksGrid = document.getElementById('booksGrid');
        const noResults = document.getElementById('noResults');
        const loadMoreSection = document.getElementById('loadMoreSection');
        const resultsCount = document.getElementById('resultsCount');

        if (books.length === 0 && this.currentPage === 0) {
            noResults.classList.add('active');
            loadMoreSection.style.display = 'none';
            resultsCount.textContent = 'Nu s-au găsit cărți';
            return;
        }

        noResults.classList.remove('active');
        resultsCount.textContent = `${books.length} cărți găsite`;

        books.forEach(book => {
            const bookCard = this.createBookCard(book);
            booksGrid.appendChild(bookCard);
        });

        loadMoreSection.style.display = this.hasMore ? 'block' : 'none';
    }

    createBookCard(book) {
        const card = document.createElement('div');
        card.className = 'book-card';
        card.innerHTML = `
            <div class="book-card-image">📖</div>
            <div class="book-card-badge">${book.conditionLabel || 'Bună'}</div>
            <div class="book-card-content">
                <h3 class="book-card-title">${book.title}</h3>
                <p class="book-card-author">${book.author || 'Autor necunoscut'}</p>
                <p class="book-card-publisher">${book.publisher || 'Editor necunoscut'}</p>
                <span class="book-card-condition">${book.conditionLabel || 'Bună'}</span>
                <div class="book-card-price">${book.price ? book.price + ' RON' : 'Preț negociabil'}</div>
                <div class="book-card-actions">
                    <button class="btn-primary add-to-cart-btn" data-book-id="${book.id}">
                        🛒 Adaugă în coș
                    </button>
                    <button class="btn-secondary quick-view-btn" data-book-id="${book.id}">
                        👁️ Vezi detalii
                    </button>
                </div>
            </div>
        `;

        // Add event listeners
        card.querySelector('.add-to-cart-btn').addEventListener('click', () => this.addToCart(book));
        card.querySelector('.quick-view-btn').addEventListener('click', () => this.showQuickView(book));

        return card;
    }

    addToCart(book) {
        const token = Storage.getToken();
        if (!token) {
            window.location.href = 'login.html';
            return;
        }

        CartManager.addToCart(book);
        this.updateCartCount();
        this.showCartSuccessModal();
    }

    showCartSuccessModal() {
        Modal.show('cartSuccessModal');
    }

    async showQuickView(book) {
        const modalBody = document.getElementById('quickViewBody');

        modalBody.innerHTML = `
            <div class="quick-view-image">📖</div>
            <div class="quick-view-details">
                <h2>${book.title}</h2>
                <div class="quick-view-meta">
                    <p><strong>Autor:</strong> ${book.author || 'Necunoscut'}</p>
                    <p><strong>Editor:</strong> ${book.publisher || 'Necunoscut'}</p>
                    <p><strong>Stare:</strong> ${book.conditionLabel || 'Bună'}</p>
                    <p><strong>ISBN:</strong> ${book.isbn || 'Nedisponibil'}</p>
                </div>
                <div class="quick-view-price">${book.price ? book.price + ' RON' : 'Preț negociabil'}</div>
                <p><strong>Descriere:</strong> ${book.description || 'Fără descriere disponibilă.'}</p>
                <div class="quick-view-actions">
                    <button class="btn-primary add-to-cart-large" data-book-id="${book.id}">
                        🛒 Adaugă în coș
                    </button>
                    <button class="btn-secondary" onclick="Modal.hide('quickViewModal')">
                        Închide
                    </button>
                </div>
            </div>
        `;

        // Add event listener for the add to cart button in modal
        modalBody.querySelector('.add-to-cart-large').addEventListener('click', () => {
            this.addToCart(book);
            Modal.hide('quickViewModal');
        });

        Modal.show('quickViewModal');
    }

    resetSearch() {
        this.clearFilters();
    }

    showLoadingState() {
        document.getElementById('loadingState').classList.add('active');
    }

    hideLoadingState() {
        document.getElementById('loadingState').classList.remove('active');
    }

    showError(message) {
        alert(message);
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new BooksPage();
});