import { Product } from './ProductService.js';

export interface CartItem {
    id: number;
    product: Product;
    quantity: number;
    subtotal: number;
}

export interface Cart {
    id: number;
    items: CartItem[];
    total: number;
}

export class CartService {
    private baseUrl = '/api/cart';

    async getCart(): Promise<Cart> {
        try {
            const token = this.getAuthToken();
            if (!token) {
                throw new Error('No authentication token');
            }

            const response = await fetch(this.baseUrl, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error('Unauthorized');
                }
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error fetching cart:', error);
            throw error;
        }
    }

    async addToCart(productId: number, quantity: number = 1): Promise<Cart> {
        try {
            const token = this.getAuthToken();
            if (!token) {
                throw new Error('No authentication token');
            }

            const response = await fetch(this.baseUrl, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: `productId=${productId}&quantity=${quantity}`
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error('Unauthorized');
                }
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error adding item to cart:', error);
            throw error;
        }
    }

    async removeFromCart(productId: number): Promise<Cart> {
        try {
            const token = this.getAuthToken();
            if (!token) {
                throw new Error('No authentication token');
            }

            const response = await fetch(`${this.baseUrl}/${productId}`, {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error('Unauthorized');
                }
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error removing item from cart:', error);
            throw error;
        }
    }

    async clearCart(): Promise<void> {
        try {
            const token = this.getAuthToken();
            if (!token) {
                throw new Error('No authentication token');
            }

            const response = await fetch(this.baseUrl, {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error('Unauthorized');
                }
                throw new Error(`HTTP error! status: ${response.status}`);
            }
        } catch (error) {
            console.error('Error clearing cart:', error);
            throw error;
        }
    }

    private getAuthToken(): string | null {
        return localStorage.getItem('authToken');
    }
}
