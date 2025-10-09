class CartManager {
    static getCart() {
        const cart = localStorage.getItem('booklio_cart');
        return cart ? JSON.parse(cart) : { items: [], total: 0 };
    }

    static saveCart(cart) {
        localStorage.setItem('booklio_cart', JSON.stringify(cart));
    }

    static addToCart(book) {
        const cart = this.getCart();

        // Check if book is already in cart
        const existingItem = cart.items.find(item => item.id === book.id);

        if (existingItem) {
            existingItem.quantity += 1;
        } else {
            cart.items.push({
                ...book,
                quantity: 1,
                addedAt: new Date().toISOString()
            });
        }

        this.updateCartTotal(cart);
        this.saveCart(cart);

        // Dispatch event for other components to listen to
        window.dispatchEvent(new CustomEvent('cartUpdated'));
    }

    static removeFromCart(bookId) {
        const cart = this.getCart();
        cart.items = cart.items.filter(item => item.id !== bookId);
        this.updateCartTotal(cart);
        this.saveCart(cart);
        window.dispatchEvent(new CustomEvent('cartUpdated'));
    }

    static updateQuantity(bookId, quantity) {
        if (quantity < 1) {
            this.removeFromCart(bookId);
            return;
        }

        const cart = this.getCart();
        const item = cart.items.find(item => item.id === bookId);

        if (item) {
            item.quantity = quantity;
            this.updateCartTotal(cart);
            this.saveCart(cart);
            window.dispatchEvent(new CustomEvent('cartUpdated'));
        }
    }

    static updateCartTotal(cart) {
        cart.total = cart.items.reduce((total, item) => {
            return total + (item.price * item.quantity);
        }, 0);
    }

    static clearCart() {
        this.saveCart({ items: [], total: 0 });
        window.dispatchEvent(new CustomEvent('cartUpdated'));
    }

    static getCartCount() {
        const cart = this.getCart();
        return cart.items.reduce((count, item) => count + item.quantity, 0);
    }
}

window.CartManager = CartManager;