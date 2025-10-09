
class AuthPage {
    constructor() {
        this.apiService = new ApiService();
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.checkExistingAuth();
    }

    setupEventListeners() {
        const loginForm = document.getElementById('loginForm');
        if (loginForm) {
            loginForm.addEventListener('submit', (e) => this.handleLogin(e));
        }

        // Real-time validation
        const usernameInput = document.getElementById('username');
        const passwordInput = document.getElementById('password');

        usernameInput?.addEventListener('input', () => this.validateField('username'));
        passwordInput?.addEventListener('input', () => this.validateField('password'));
    }

    checkExistingAuth() {
        const token = Storage.getToken();
        if (token) {
            // User is already logged in, redirect to home
            window.location.href = 'index.html';
        }
    }

    validateField(fieldName) {
        const field = document.getElementById(fieldName);
        const errorElement = document.getElementById(fieldName + 'Error');

        if (!field) return true;

        let isValid = true;
        let errorMessage = '';

        switch (fieldName) {
            case 'username':
                if (field.value.trim().length < 3) {
                    isValid = false;
                    errorMessage = 'Numele de utilizator trebuie să aibă minim 3 caractere';
                }
                break;
            case 'password':
                if (field.value.length < 6) {
                    isValid = false;
                    errorMessage = 'Parola trebuie să aibă minim 6 caractere';
                }
                break;
        }

        if (isValid) {
            field.classList.remove('error');
            errorElement.textContent = '';
        } else {
            field.classList.add('error');
            errorElement.textContent = errorMessage;
        }

        return isValid;
    }

    validateForm() {
        const usernameValid = this.validateField('username');
        const passwordValid = this.validateField('password');

        return usernameValid && passwordValid;
    }

    async handleLogin(event) {
        event.preventDefault();

        if (!this.validateForm()) {
            this.showNotification('Te rugăm să completezi corect toate câmpurile', 'error');
            return;
        }

        const loginBtn = document.getElementById('loginBtn');
        const formData = {
            username: document.getElementById('username').value.trim(),
            password: document.getElementById('password').value
        };

        try {
            // Show loading state
            loginBtn.classList.add('loading');
            loginBtn.disabled = true;

            const response = await this.apiService.login(formData);

            // Save token and user data
            Storage.setToken(response.token);
            Storage.setUser(response.user);

            this.showNotification('Te-ai conectat cu succes!', 'success');

            // Redirect to home page after successful login
            setTimeout(() => {
                window.location.href = 'index.html';
            }, 1500);

        } catch (error) {
            console.error('Login error:', error);

            let errorMessage = 'Eroare la conectare';
            if (error.message.includes('401') || error.message.includes('Bad credentials')) {
                errorMessage = 'Nume de utilizator sau parolă incorectă';
            } else if (error.message.includes('Network')) {
                errorMessage = 'Eroare de conexiune. Verifică internetul.';
            }

            this.showNotification(errorMessage, 'error');

        } finally {
            // Reset loading state
            loginBtn.classList.remove('loading');
            loginBtn.disabled = false;
        }
    }

    showNotification(message, type = 'info') {
        alert(`${type.toUpperCase()}: ${message}`);
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new AuthPage();
});