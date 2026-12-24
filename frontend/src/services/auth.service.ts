import { apiRequest } from './api'

import type {
    User,
    RegisterRequest
} from '../types/auth.types'


export const authService = {


    // User Registration

    register(data: RegisterRequest): Promise<User> {

        return apiRequest<User>('/auth/register', {
            method: 'POST',
            body: JSON.stringify(data)
        })
    },


    // Login

    login(email: string, password: string): Promise<void> {

        const formData = new URLSearchParams()

        formData.append('email', email)
        formData.append('password', password)

        return apiRequest<void>('/auth/login', {
            method: 'POST',

            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },

            body: formData
        })
    },


    // Get Authenticated User

    getCurrentUser(): Promise<User> {

        return apiRequest<User>('/auth/me')
    },


    // Logout

    logout(): Promise<void> {

        return apiRequest<void>('/auth/logout', {
            method: 'POST'
        })
    }
}