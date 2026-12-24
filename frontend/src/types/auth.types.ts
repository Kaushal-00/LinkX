export interface User {
    id: number
    name: string
    username: string
    email: string
}


export interface RegisterRequest {
    name: string
    username: string
    email: string
    password: string
}


export interface CsrfResponse {
    headerName: string
    token: string
}