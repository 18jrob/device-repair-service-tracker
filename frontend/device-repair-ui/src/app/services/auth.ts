import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export interface LoginRequest {
    email: string;
    password: string;
}

export interface RegisterRequest {
    firstName: string;
    lastName: string;
    email: string;
    password: string;
}

export interface AuthResponse {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    role: 'ADMIN' | 'MANAGER' | 'TECHNICIAN' | 'RECEPTIONIST';
    token: string;
}

@Injectable({
    providedIn: 'root'
})
export class Auth {

    private apiUrl = `${environment.apiUrl}/auth`;

    private currentUser = signal<AuthResponse | null>(null);

    getCurrentUser() {
        return this.currentUser.asReadonly();
    }

    constructor(private http: HttpClient) { }

    login(request: LoginRequest): Observable<AuthResponse> {
        return this.http.post<AuthResponse>(
            `${this.apiUrl}/login`,
            request
        );
    }

    loginAndSaveSession(request: LoginRequest): Observable<AuthResponse> {
        return this.login(request).pipe(
            tap(response => {
                this.saveToken(response.token);
                this.currentUser.set(response);
            })
        );
    }

    register(request: RegisterRequest): Observable<void> {
        return this.http.post<void>(
            `${this.apiUrl}/register`,
            request
        );
    }

    getCurrentUserFromApi(): Observable<AuthResponse> {
        return this.http.get<AuthResponse>(`${this.apiUrl}/me`);
    }

    saveToken(token: string): void {
        sessionStorage.setItem('repairdesk_token', token);
    }

    getToken(): string | null {
        return sessionStorage.getItem('repairdesk_token');
    }

    logout(): void {
        sessionStorage.removeItem('repairdesk_token');
        this.currentUser.set(null);
    }

    restoreSession(): Observable<AuthResponse> | null {
        const token = this.getToken();

        if (!token) {
            return null;
        }

        return this.getCurrentUserFromApi().pipe(
            tap(user => this.currentUser.set(user))
        );
    }
}