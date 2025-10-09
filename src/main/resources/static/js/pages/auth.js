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

        // Real-time validation using Validation class
        const usernameInput = document.getElementById('username');
        const passwordInput = document.getElementById('password');

        usernameInput?.addEventListener('input', () => this.validateField('username'));
        passwordInput?.addEventListener('input', () => this.validateField('password'));
        usernameInput?.addEventListener('blur', () => this.validateField('username'));
        passwordInput?.addEventListener('blur', () => this.validateField('password'));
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

        let validationResult;

        switch (fieldName) {
            case 'username':
                validationResult = Validation.validateUsername(field.value.trim());
                break;
            case 'password':
                validationResult = Validation.validatePassword(field.value);
                break;
            default:
                return true;
        }

        if (validationResult.isValid) {
            field.classList.remove('error');
            errorElement.textContent = '';
            return true;
        } else {
            field.classList.add('error');
            errorElement.textContent = validationResult.message;
            return false;
        }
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

        // Sanitize input data
        const formData = Validation.sanitizeFormData({
            username: document.getElementById('username').value.trim(),
            password: document.getElementById('password').value
        });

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
            } else if (error.message.includes('404')) {
                errorMessage = 'Utilizatorul nu există';
            }

            this.showNotification(errorMessage, 'error');

        } finally {
            // Reset loading state
            loginBtn.classList.remove('loading');
            loginBtn.disabled = false;
        }
    }

    showNotification(message, type = 'info') {
        if (window.NotificationSystem) {
            window.NotificationSystem.show(message, type);
        } else {
            const notification = document.createElement('div');
            notification.className = `notification ${type}`;
            notification.textContent = message;
            notification.style.cssText = `
                position: fixed;
                top: 20px;
                right: 20px;
                padding: 12px 20px;
                border-radius: 8px;
                color: white;
                font-weight: 500;
                z-index: 1000;
                background: ${type === 'success' ? 'var(--success-color)' :
                type === 'error' ? 'var(--error-color)' : 'var(--primary-color)'};
            `;

            document.body.appendChild(notification);

            setTimeout(() => {
                notification.remove();
            }, 4000);
        }
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new AuthPage();
});