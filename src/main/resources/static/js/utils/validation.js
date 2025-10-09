class Validation {
    static validateEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    static validateUsername(username) {
        return username.length >= 3 && username.length <= 30;
    }

    static validatePassword(password) {
        return password.length >= 6;
    }

    static validatePrice(price) {
        return !isNaN(price) && price >= 0;
    }

    static sanitizeInput(input) {
        return input.trim().replace(/</g, '&lt;').replace(/>/g, '&gt;');
    }
}

window.Validation = Validation;