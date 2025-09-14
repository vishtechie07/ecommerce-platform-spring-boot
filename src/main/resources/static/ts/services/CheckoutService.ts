export interface CheckoutRequest {
    shippingAddress: string;
    billingAddress: string;
    paymentMethod: string;
}

export interface CheckoutResponse {
    success: boolean;
    message?: string;
    orderNumber?: string;
}

export class CheckoutService {
    private baseUrl = '/api/checkout';

    async processCheckout(request: CheckoutRequest): Promise<CheckoutResponse> {
        try {
            const token = this.getAuthToken();
            if (!token) {
                throw new Error('No authentication token');
            }

            const response = await fetch(this.baseUrl, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(request)
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error('Unauthorized');
                }
                
                const errorData = await response.json().catch(() => ({}));
                return {
                    success: false,
                    message: errorData.error || errorData.message || 'Checkout failed'
                };
            }

            const data = await response.json();
            
            return {
                success: true,
                message: data.message,
                orderNumber: data.orderNumber
            };
        } catch (error) {
            console.error('Checkout error:', error);
            return {
                success: false,
                message: error instanceof Error ? error.message : 'Checkout failed. Please try again.'
            };
        }
    }

    private getAuthToken(): string | null {
        return localStorage.getItem('authToken');
    }
}
