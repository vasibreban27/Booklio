class Storage {
    static getToken() {
        return localStorage.getItem('booklio_token');
    }

    static setToken(token) {
        localStorage.setItem('booklio_token', token);
    }

    static getUser() {
        const user = localStorage.getItem('booklio_user');
        return user ? JSON.parse(user) : null;
    }

    static setUser(user) {
        localStorage.setItem('booklio_user', JSON.stringify(user));
    }

    static clear() {
        localStorage.removeItem('booklio_token');
        localStorage.removeItem('booklio_user');
    }
}

window.Storage = Storage;