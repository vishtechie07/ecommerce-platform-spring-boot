import { ProductService } from './services/ProductService.js';
import { CartService } from './services/CartService.js';
import { AuthService } from './services/AuthService.js';
import { CheckoutService } from './services/CheckoutService.js';
import { UIManager } from './ui/UIManager.js';

class EcommerceApp {
    private productService: ProductService;
    private cartService: CartService;
    private authService: AuthService;
    private checkoutService: CheckoutService;
    private uiManager: UIManager;

    constructor() {
        this.productService = new ProductService();
        this.cartService = new CartService();
        this.authService = new AuthService();
        this.checkoutService = new CheckoutService();
        this.uiManager = new UIManager();
        
        this.initializeApp();
    }

    private async initializeApp(): Promise<void> {
        try {
            // Check authentication status
            if (this.authService.isAuthenticated()) {
                this.uiManager.updateUIForAuthenticatedUser();
                await this.loadCart();
            }

            // Load products
            await this.loadProducts();

            // Set up event listeners
            this.setupEventListeners();

        } catch (error) {
            console.error('Failed to initialize app:', error);
            this.uiManager.showError('Failed to initialize application');
        }
    }

    private async loadProducts(): Promise<void> {
        try {
            this.uiManager.showLoading(true);
            const products = await this.productService.getAllProducts();
            this.uiManager.displayProducts(products);
        } catch (error) {
            console.error('Failed to load products:', error);
            this.uiManager.showError('Failed to load products');
        } finally {
            this.uiManager.showLoading(false);
        }
    }

    private async loadCart(): Promise<void> {
        try {
            const cart = await this.cartService.getCart();
            this.uiManager.updateCartDisplay(cart);
        } catch (error) {
            console.error('Failed to load cart:', error);
        }
    }

    private setupEventListeners(): void {
        // Search functionality
        const searchInput = document.getElementById('searchInput') as HTMLInputElement;
        if (searchInput) {
            searchInput.addEventListener('input', this.debounce(async (e: Event) => {
                const target = e.target as HTMLInputElement;
                const query = target.value.trim();
                
                if (query.length >= 2) {
                    try {
                        const products = await this.productService.searchProducts(query);
                        this.uiManager.displayProducts(products);
                    } catch (error) {
                        console.error('Search failed:', error);
                    }
                } else if (query.length === 0) {
                    await this.loadProducts();
                }
            }, 300));
        }

        // Category filtering
        const categoryButtons = document.querySelectorAll('.category-btn');
        categoryButtons.forEach(button => {
            button.addEventListener('click', async (e: Event) => {
                const target = e.target as HTMLElement;
                const category = target.getAttribute('data-category');
                
                // Update button styles
                categoryButtons.forEach(btn => {
                    btn.classList.remove('bg-primary', 'text-white');
                    btn.classList.add('bg-gray-200', 'text-gray-700');
                });
                target.classList.remove('bg-gray-200', 'text-gray-700');
                target.classList.add('bg-primary', 'text-white');

                try {
                    if (category === 'all') {
                        await this.loadProducts();
                    } else {
                        const products = await this.productService.getProductsByCategory(category!);
                        this.uiManager.displayProducts(products);
                    }
                } catch (error) {
                    console.error('Category filter failed:', error);
                }
            });
        });

        // Authentication events
        this.setupAuthEventListeners();
        
        // Cart events
        this.setupCartEventListeners();
        
        // Checkout events
        this.setupCheckoutEventListeners();
    }

    private setupAuthEventListeners(): void {
        // Login button
        const loginBtn = document.getElementById('loginBtn');
        if (loginBtn) {
            loginBtn.addEventListener('click', () => {
                this.uiManager.showModal('loginModal');
            });
        }

        // Register button
        const registerBtn = document.getElementById('registerBtn');
        if (registerBtn) {
            registerBtn.addEventListener('click', () => {
                this.uiManager.showModal('registerModal');
            });
        }

        // Logout button
        const logoutBtn = document.getElementById('logoutBtn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', () => {
                this.authService.logout();
                this.uiManager.updateUIForUnauthenticatedUser();
                this.uiManager.showSuccess('Logged out successfully');
            });
        }

        // Close modal buttons
        const closeLoginModal = document.getElementById('closeLoginModal');
        if (closeLoginModal) {
            closeLoginModal.addEventListener('click', () => {
                this.uiManager.hideModal('loginModal');
            });
        }

        const closeRegisterModal = document.getElementById('closeRegisterModal');
        if (closeRegisterModal) {
            closeRegisterModal.addEventListener('click', () => {
                this.uiManager.hideModal('registerModal');
            });
        }

        // Login form
        const loginForm = document.getElementById('loginForm') as HTMLFormElement;
        if (loginForm) {
            loginForm.addEventListener('submit', async (e: Event) => {
                e.preventDefault();
                await this.handleLogin();
            });
        }

        // Register form
        const registerForm = document.getElementById('registerForm') as HTMLFormElement;
        if (registerForm) {
            registerForm.addEventListener('submit', async (e: Event) => {
                e.preventDefault();
                await this.handleRegister();
            });
        }
    }

    private setupCartEventListeners(): void {
        // Cart button
        const cartBtn = document.getElementById('cartBtn');
        if (cartBtn) {
            cartBtn.addEventListener('click', () => {
                this.uiManager.showModal('cartModal');
            });
        }

        // Close cart modal
        const closeCartModal = document.getElementById('closeCartModal');
        if (closeCartModal) {
            closeCartModal.addEventListener('click', () => {
                this.uiManager.hideModal('cartModal');
            });
        }

        // Checkout button
        const checkoutBtn = document.getElementById('checkoutBtn');
        if (checkoutBtn) {
            checkoutBtn.addEventListener('click', () => {
                this.uiManager.hideModal('cartModal');
                this.uiManager.showModal('checkoutModal');
            });
        }
    }

    private setupCheckoutEventListeners(): void {
        // Close checkout modal
        const closeCheckoutModal = document.getElementById('closeCheckoutModal');
        if (closeCheckoutModal) {
            closeCheckoutModal.addEventListener('click', () => {
                this.uiManager.hideModal('checkoutModal');
            });
        }

        // Checkout form
        const checkoutForm = document.getElementById('checkoutForm') as HTMLFormElement;
        if (checkoutForm) {
            checkoutForm.addEventListener('submit', async (e: Event) => {
                e.preventDefault();
                await this.handleCheckout();
            });
        }

        // Close success modal
        const closeSuccessModal = document.getElementById('closeSuccessModal');
        if (closeSuccessModal) {
            closeSuccessModal.addEventListener('click', () => {
                this.uiManager.hideModal('successModal');
            });
        }
    }

    private async handleLogin(): Promise<void> {
        try {
            const username = (document.getElementById('loginUsername') as HTMLInputElement).value;
            const password = (document.getElementById('loginPassword') as HTMLInputElement).value;

            const response = await this.authService.login(username, password);
            
            if (response.success) {
                this.uiManager.hideModal('loginModal');
                this.uiManager.updateUIForAuthenticatedUser();
                await this.loadCart();
                this.uiManager.showSuccess('Login successful!');
                
                // Clear form
                (document.getElementById('loginForm') as HTMLFormElement).reset();
            } else {
                this.uiManager.showError(response.message || 'Login failed');
            }
        } catch (error) {
            console.error('Login error:', error);
            this.uiManager.showError('Login failed. Please try again.');
        }
    }

    private async handleRegister(): Promise<void> {
        try {
            const username = (document.getElementById('registerUsername') as HTMLInputElement).value;
            const email = (document.getElementById('registerEmail') as HTMLInputElement).value;
            const firstName = (document.getElementById('registerFirstName') as HTMLInputElement).value;
            const lastName = (document.getElementById('registerLastName') as HTMLInputElement).value;
            const password = (document.getElementById('registerPassword') as HTMLInputElement).value;

            const response = await this.authService.register({
                username,
                email,
                firstName,
                lastName,
                password
            });
            
            if (response.success) {
                this.uiManager.hideModal('registerModal');
                this.uiManager.updateUIForAuthenticatedUser();
                this.uiManager.showSuccess('Registration successful! Welcome!');
                
                // Clear form
                (document.getElementById('registerForm') as HTMLFormElement).reset();
            } else {
                this.uiManager.showError(response.message || 'Registration failed');
            }
        } catch (error) {
            console.error('Registration error:', error);
            this.uiManager.showError('Registration failed. Please try again.');
        }
    }

    private async handleCheckout(): Promise<void> {
        try {
            const shippingAddress = (document.getElementById('shippingAddress') as HTMLTextAreaElement).value;
            const billingAddress = (document.getElementById('billingAddress') as HTMLTextAreaElement).value;
            const paymentMethod = (document.getElementById('paymentMethod') as HTMLSelectElement).value;

            if (!shippingAddress || !billingAddress || !paymentMethod) {
                this.uiManager.showError('Please fill in all required fields');
                return;
            }

            const response = await this.checkoutService.processCheckout({
                shippingAddress,
                billingAddress,
                paymentMethod
            });

            if (response.success) {
                this.uiManager.hideModal('checkoutModal');
                this.uiManager.showModal('successModal');
                this.uiManager.updateCartDisplay({ items: [], total: 0 });
                this.uiManager.showSuccess('Order placed successfully!');
            } else {
                this.uiManager.showError(response.message || 'Checkout failed');
            }
        } catch (error) {
            console.error('Checkout error:', error);
            this.uiManager.showError('Checkout failed. Please try again.');
        }
    }

    private debounce<T extends (...args: any[]) => any>(func: T, wait: number): (...args: Parameters<T>) => void {
        let timeout: NodeJS.Timeout;
        return (...args: Parameters<T>) => {
            clearTimeout(timeout);
            timeout = setTimeout(() => func.apply(this, args), wait);
        };
    }
}

// Initialize the application when the DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    new EcommerceApp();
});
