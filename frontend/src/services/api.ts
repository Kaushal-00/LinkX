import { API_BASE_URL } from '../config/api.config'
import type { CsrfResponse } from '../types/auth.types'


// Custom API Error

export class ApiError extends Error {

    status: number

    constructor(status: number, message: string) {

        super(message)

        this.name = 'ApiError'
        this.status = status
    }
}


// Error Message Helper

export function getErrorMessage(error: unknown): string {

    if (error instanceof Error) {
        return error.message
    }

    return 'Something went wrong. Please try again.'
}


// Common HTTP Request Function

async function sendRequest(
    path: string,
    options: RequestInit = {}
): Promise<Response> {

    const method = (options.method ?? 'GET').toUpperCase()

    const headers = new Headers(options.headers)


    // Default Response Type

    if (!headers.has('Accept')) {
        headers.set('Accept', 'application/json')
    }


    // JSON Request Body

    if (
        typeof options.body === 'string'
        && !headers.has('Content-Type')
    ) {
        headers.set('Content-Type', 'application/json')
    }


    // Get Fresh CSRF Token for Write Requests

    if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {

        const csrfResponse = await sendRequest('/auth/csrf')

        const csrf = await csrfResponse.json() as CsrfResponse

        headers.set(csrf.headerName, csrf.token)
    }


    // Send Request

    const response = await fetch(`${API_BASE_URL}${path}`, {
        ...options,
        method,
        headers,
        credentials: 'include',
        cache: 'no-store'
    })


    // Handle API Errors

    if (!response.ok) {

        if (response.status === 401) {
            window.dispatchEvent(new Event('linkx:session-expired'))
        }

        const errorBody = await response.json().catch(() => null)

        let message =
            errorBody?.message || `Request failed (${response.status})`

        if (Array.isArray(errorBody?.errors)
            && errorBody.errors.length > 0) {

            message = errorBody.errors.join('. ')
        }

        throw new ApiError(
            response.status,
            message
        )
    }

    return response
}


// Common JSON Request

export async function apiRequest<T>(
    path: string,
    options: RequestInit = {}
): Promise<T> {

    const response = await sendRequest(path, options)

    if (response.status === 204) {
        return undefined as T
    }

    return response.json() as Promise<T>
}


// Binary Image Request (For QR Codes Later)

export async function apiBlob(path: string): Promise<Blob> {

    const response = await sendRequest(path, {
        headers: {
            Accept: 'image/png, application/json'
        }
    })

    return response.blob()
}