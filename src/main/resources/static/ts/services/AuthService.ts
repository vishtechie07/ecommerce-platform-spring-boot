export interface RegisterRequest {
    username: string;
    email: string;
    firstName: string;
    lastName: string;
    password: string;
}

export interface AuthResponse {
    success: boolean;
    message?: string;
    token?: string;
    username?: string;
}

export class AuthService {
    private baseUrl = '/api/auth';

    async login(username: string, password: string): Promise<AuthResponse> {
        try {
            const response = await fetch(`${this.baseUrl}/login`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ username, password })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                return {
                    success: false,
                    message: errorData.message || 'Login failed'
                };
            }

            const data = await response.json();
            
            // Store token and user info
            localStorage.setItem('authToken', data.token);
            localStorage.setItem('username', data.username);

            return {
                success: true,
                message: data.message,
                token: data.token,
                username: data.username
            };
        } catch (error) {
            console.error('Login error:', error);
            return {
                success: false,
                message: 'Login failed. Please try again.'
            };
        }
    }

    async register(request: RegisterRequest): Promise<AuthResponse> {
        try {
            const response = await fetch(`${this.baseUrl}/register`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(request)
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                return {
                    success: false,
                    message: errorData.message || 'Registration failed'
                };
            }

            const data = await response.json();
            
            // Store token and user info
            localStorage.setItem('authToken', data.token);
            localStorage.setItem('username', data.username);

            return {
                success: true,
                message: data.message,
                token: data.token,
                username: data.username
            };
        } catch (error) {
            console.error('Registration error:', error);
            return {
                success: false,
                message: 'Registration failed. Please try again.'
            };
        }
    }

    logout(): void {
        localStorage.removeItem('authToken');
        localStorage.removeItem('username');
    }

    isAuthenticated(): boolean {
        const token = localStorage.getItem('authToken');
        return !!token;
    }

    getAuthToken(): string | null {
        return localStorage.getItem('authToken');
    }

    getUsername(): string | null {
        return localStorage.getItem('username');
    }
}
