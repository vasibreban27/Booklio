class ApiService {
    constructor() {
        this.baseUrl = 'http://localhost:8081/api';
        this.token = localStorage.getItem('booklio_token');
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseUrl}${endpoint}`;
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers
        };

        if (this.token) {
            headers['Authorization'] = `Bearer ${this.token}`;
        }

        // Sanitize request body if it exists
        let body = options.body;
        if (body && typeof body === 'string') {
            try {
                const parsedBody = JSON.parse(body);
                const sanitizedBody = Validation.sanitizeFormData(parsedBody);
                body = JSON.stringify(sanitizedBody);
            } catch (error) {
                console.warn('Could not sanitize request body:', error);
            }
        }

        try {
            const response = await fetch(url, {
                ...options,
                headers,
                body
            });

            if (response.status === 401) {
                // Token expired or invalid
                Storage.clear();
                window.location.href = 'login.html';
                throw new Error('Authentication failed');
            }

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `HTTP error! status: ${response.status}`);
            }

            // For empty responses
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                return await response.json();
            } else {
                return await response.text();
            }
        } catch (error) {
            console.error('API request failed:', error);
            throw error;
        }
    }

    // Auth endpoints
    async login(credentials) {
        const sanitizedCredentials = Validation.sanitizeFormData(credentials);
        return this.request('/auth/login', {
            method: 'POST',
            body: JSON.stringify(sanitizedCredentials)
        });
    }

    async register(userData) {
        const sanitizedUserData = Validation.sanitizeFormData(userData);
        return this.request('/auth/register', {
            method: 'POST',
            body: JSON.stringify(sanitizedUserData)
        });
    }

    // Books endpoints
    async getBooks() {
        return this.request('/books');
    }

    async getBookById(id) {
        return this.request(`/books/${id}`);
    }

    async createBook(bookData) {
        const sanitizedBookData = Validation.sanitizeFormData(bookData);
        return this.request('/books', {
            method: 'POST',
            body: JSON.stringify(sanitizedBookData)
        });
    }

    async searchBooks(query) {
        const sanitizedQuery = Validation.sanitizeInput(query);
        return this.request(`/books/search?title=${encodeURIComponent(sanitizedQuery)}`);
    }

    // Orders endpoints
    async createOrder(orderData) {
        const sanitizedOrderData = Validation.sanitizeFormData(orderData);
        return this.request('/orders', {
            method: 'POST',
            body: JSON.stringify(sanitizedOrderData)
        });
    }

    // User endpoints
    async getUserProfile() {
        return this.request('/users/profile');
    }

    async updateUserProfile(userData) {
        const sanitizedUserData = Validation.sanitizeFormData(userData);
        return this.request('/users/profile', {
            method: 'PUT',
            body: JSON.stringify(sanitizedUserData)
        });
    }

    async addFunds(amount) {
        return this.request('/users/add-funds', {
            method: 'POST',
            body: JSON.stringify({ amount: parseInt(amount) })
        });
    }
}

window.ApiService = ApiService;