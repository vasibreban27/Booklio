class HomePage {
    constructor() {
        this.apiService = new ApiService();
        this.init();
    }

    async init() {
        this.checkAuthState();
        await this.loadFeaturedBooks();
        this.setupEventListeners();
    }

    checkAuthState() {
        const token = Storage.getToken();
        const user = Storage.getUser();

        if (token && user) {
            document.getElementById('navAuth').style.display = 'none';
            document.getElementById('navUser').style.display = 'flex';
            document.getElementById('userName').textContent = user.username;
        }
    }

    async loadFeaturedBooks() {
        try {
            const books = await this.apiService.getBooks();
            this.displayFeaturedBooks(books.slice(0, 6)); // Primele 6 cărți
        } catch (error) {
            console.error('Eroare la încărcarea cărților:', error);
            document.getElementById('featuredBooks').innerHTML =
                '<div class="error">Eroare la încărcarea cărților</div>';
        }
    }

    displayFeaturedBooks(books) {
        const booksGrid = document.getElementById('featuredBooks');

        if (books.length === 0) {
            booksGrid.innerHTML = '<div class="loading">Nu există cărți disponibile</div>';
            return;
        }

        booksGrid.innerHTML = books.map(book => `
            <div class="book-card">
                <div class="book-image">📖</div>
                <h3 class="book-title">${book.title}</h3>
                <p class="book-author">${book.author || 'Autor necunoscut'}</p>
                <p class="book-price">${book.price ? book.price + ' RON' : 'Preț negociabil'}</p>
                <a href="book-details.html?id=${book.id}" class="btn-primary">Vezi detalii</a>
            </div>
        `).join('');
    }

    setupEventListeners() {
        document.getElementById('logoutBtn')?.addEventListener('click', () => {
            Storage.clear();
            window.location.reload();
        });

        document.getElementById('searchInput')?.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                this.searchBooks();
            }
        });
    }
}

function searchBooks() {
    const searchTerm = document.getElementById('searchInput').value.trim();
    if (searchTerm) {
        window.location.href = `books.html?search=${encodeURIComponent(searchTerm)}`;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new HomePage();
});