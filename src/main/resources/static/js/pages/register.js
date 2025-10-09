class RegisterPage {
    constructor() {
        this.apiService = new ApiService();
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.checkExistingAuth();
    }

    setupEventListeners() {
        const registerForm = document.getElementById('registerForm');
        if (registerForm) {
            registerForm.addEventListener('submit', (e) => this.handleRegister(e));
        }

        // Real-time validation
        const inputs = ['username', 'email', 'password', 'confirmPassword'];
        inputs.forEach(field => {
            const input = document.getElementById(field);
            if (input) {
                input.addEventListener('input', () => this.validateField(field));
                input.addEventListener('blur', () => this.validateField(field));
            }
        });

        // Password strength meter
        const passwordInput = document.getElementById('password');
        if (passwordInput) {
            passwordInput.addEventListener('input', () => this.updatePasswordStrength());
        }

        // Terms checkbox
        const termsInput = document.getElementById('terms');
        if (termsInput) {
            termsInput.addEventListener('change', () => this.validateField('terms'));
        }

        // Modal events
        this.setupModalEvents();
    }

    setupModalEvents() {
        const modal = document.getElementById('successModal');
        const closeBtn = modal.querySelector('.modal-close');
        const goToLoginBtn = document.getElementById('goToLoginBtn');
        const resendEmailBtn = document.getElementById('resendEmailBtn');

        closeBtn?.addEventListener('click', () => this.hideModal());
        goToLoginBtn?.addEventListener('click', () => window.location.href = 'login.html');
        resendEmailBtn?.addEventListener('click', () => this.resendConfirmationEmail());

        // Close modal when clicking outside
        modal?.addEventListener('click', (e) => {
            if (e.target === modal) {
                this.hideModal();
            }
        });
    }

    checkExistingAuth() {
        const token = Storage.getToken();
        if (token) {
            window.location.href = 'index.html';
        }
    }

    updatePasswordStrength() {
        const password = document.getElementById('password').value;
        const strengthBar = document.querySelector('.strength-bar');
        const strengthText = document.querySelector('.strength-text');
        const passwordStrength = document.getElementById('passwordStrength');

        if (!password) {
            passwordStrength.classList.remove('visible');
            return;
        }

        passwordStrength.classList.add('visible');

        let strength = 0;
        let text = 'Parolă slabă';
        let className = 'weak';

        if (password.length >= 6) strength += 25;
        if (/[A-Z]/.test(password)) strength += 25;
        if (/[a-z]/.test(password)) strength += 25;
        if (/\d/.test(password)) strength += 25;

        if (strength >= 75) {
            text = 'Parolă puternică';
            className = 'strong';
        } else if (strength >= 50) {
            text = 'Parolă medie';
            className = 'medium';
        }

        strengthBar.className = `strength-bar ${className}`;
        strengthText.textContent = text;
    }

    validateField(fieldName) {
        const field = document.getElementById(fieldName);
        const errorElement = document.getElementById(fieldName + 'Error');

        if (!field) return true;

        let validationResult;
        const value = field.type === 'checkbox' ? field.checked : field.value.trim();

        switch (fieldName) {
            case 'username':
                validationResult = Validation.validateUsername(value);
                break;
            case 'email':
                validationResult = Validation.validateEmail(value);
                break;
            case 'password':
                validationResult = Validation.validatePassword(value);
                break;
            case 'confirmPassword':
                const password = document.getElementById('password').value;
                validationResult = {
                    isValid: value === password,
                    message: 'Parolele nu se potrivesc'
                };
                break;
            case 'terms':
                validationResult = {
                    isValid: value,
                    message: 'Trebuie să accepți termenii și condițiile'
                };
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
        const fields = ['username', 'email', 'password', 'confirmPassword', 'terms'];
        let isValid = true;

        fields.forEach(field => {
            if (!this.validateField(field)) {
                isValid = false;
            }
        });

        return isValid;
    }

    async handleRegister(event) {
        event.preventDefault();

        if (!this.validateForm()) {
            window.NotificationSystem.show('Te rugăm să completezi corect toate câmpurile', 'error');
            return;
        }

        const registerBtn = document.getElementById('registerBtn');

        // Sanitize input data
        const formData = Validation.sanitizeFormData({
            username: document.getElementById('username').value.trim(),
            email: document.getElementById('email').value.trim(),
            password: document.getElementById('password').value
        });

        try {
            // Show loading state
            registerBtn.classList.add('loading');
            registerBtn.disabled = true;

            const response = await this.apiService.register(formData);

            // Show success modal
            this.showSuccessModal(formData.email);

        } catch (error) {
            console.error('Registration error:', error);

            let errorMessage = 'Eroare la înregistrare';
            if (error.message.includes('Username already exists')) {
                errorMessage = 'Numele de utilizator este deja folosit';
            } else if (error.message.includes('Email already exists')) {
                errorMessage = 'Adresa de email este deja înregistrată';
            } else if (error.message.includes('Network')) {
                errorMessage = 'Eroare de conexiune. Verifică internetul.';
            }

            window.NotificationSystem.show(errorMessage, 'error');

        } finally {
            // Reset loading state
            registerBtn.classList.remove('loading');
            registerBtn.disabled = false;
        }
    }

    showSuccessModal(email) {
        document.getElementById('userEmail').textContent = email;
        document.getElementById('successModal').style.display = 'flex';
    }

    hideModal() {
        document.getElementById('successModal').style.display = 'none';
    }

    async resendConfirmationEmail() {
        const email = document.getElementById('userEmail').textContent;
        const resendBtn = document.getElementById('resendEmailBtn');

        try {
            resendBtn.disabled = true;
            resendBtn.textContent = 'Se trimite...';

             await this.apiService.resendConfirmationEmail(email);

            // Simulăm o întârziere pentru demo
            await new Promise(resolve => setTimeout(resolve, 1000));

            window.NotificationSystem.show('Email-ul a fost retrimis cu succes!', 'success');

        } catch (error) {
            window.NotificationSystem.show('Eroare la retrimiterea email-ului', 'error');
        } finally {
            resendBtn.disabled = false;
            resendBtn.textContent = 'Retrimite email';
        }
    }
}

// Initialize register page when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    new RegisterPage();
});