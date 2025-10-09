class Validation {
    static validateEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return {
            isValid: emailRegex.test(email),
            message: 'Adresa de email nu este validă'
        };
    }

    static validateUsername(username) {
        const usernameRegex = /^[a-zA-Z0-9_]{3,30}$/;
        return {
            isValid: usernameRegex.test(username),
            message: 'Numele de utilizator trebuie să conțină 3-30 de caractere (litere, cifre sau underscore)'
        };
    }

    static validatePassword(password) {
        const hasMinLength = password.length >= 6;
        const hasUpperCase = /[A-Z]/.test(password);
        const hasLowerCase = /[a-z]/.test(password);
        const hasNumbers = /\d/.test(password);

        return {
            isValid: hasMinLength && hasUpperCase && hasLowerCase && hasNumbers,
            message: 'Parola trebuie să aibă minim 6 caractere, să conțină litere mari, mici și cifre'
        };
    }

    static validateName(name) {
        return {
            isValid: name.length >= 2 && name.length <= 50,
            message: 'Numele trebuie să aibă între 2 și 50 de caractere'
        };
    }

    static validatePrice(price) {
        return {
            isValid: !isNaN(price) && price >= 0 && price <= 10000,
            message: 'Prețul trebuie să fie un număr între 0 și 10000'
        };
    }

    static validateBookTitle(title) {
        return {
            isValid: title.length >= 2 && title.length <= 200,
            message: 'Titlul cărții trebuie să aibă între 2 și 200 de caractere'
        };
    }

    static validateISBN(isbn) {
        // Simplificat - poți folosi o validare mai complexă pentru ISBN
        const isbnRegex = /^(?:\d{9}[\dX]|\d{13})$/;
        return {
            isValid: !isbn || isbnRegex.test(isbn.replace(/[- ]/g, '')),
            message: 'ISBN-ul nu este valid'
        };
    }

    static sanitizeInput(input) {
        if (typeof input !== 'string') return input;
        return input.trim().replace(/</g, '&lt;').replace(/>/g, '&gt;');
    }

    static sanitizeFormData(formData) {
        const sanitized = {};
        for (const [key, value] of Object.entries(formData)) {
            if (typeof value === 'string') {
                sanitized[key] = this.sanitizeInput(value);
            } else {
                sanitized[key] = value;
            }
        }
        return sanitized;
    }
}

window.Validation = Validation;