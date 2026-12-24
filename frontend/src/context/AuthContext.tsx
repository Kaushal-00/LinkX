import {
    createContext,
    useContext,
    useEffect,
    useState
} from 'react'

import type { ReactNode } from 'react'
import type { User } from '../types/auth.types'

import { authService } from '../services/auth.service'
import { ApiError, getErrorMessage } from '../services/api'


interface AuthContextType {

    user: User | null

    loading: boolean

    error: string

    login: (
        email: string,
        password: string
    ) => Promise<void>

    logout: () => Promise<void>

    refreshUser: () => Promise<void>
}


const AuthContext = createContext<AuthContextType | null>(null)


// Authentication Provider

export function AuthProvider({
    children
}: {
    children: ReactNode
}) {

    const [user, setUser] = useState<User | null>(null)

    const [loading, setLoading] = useState(true)

    const [error, setError] = useState('')


    // Check Authentication When Application Starts

    useEffect(() => {

        let active = true

        const handleSessionExpired = () => {
            if (active) {
                setUser(null)
            }
        }

        window.addEventListener(
            'linkx:session-expired',
            handleSessionExpired
        )


        async function initializeAuth() {

            try {

                const currentUser =
                    await authService.getCurrentUser()

                if (active) {
                    setUser(currentUser)
                }

            } catch (error) {

                if (
                    active
                    && !(error instanceof ApiError
                        && error.status === 401)
                ) {
                    setError(getErrorMessage(error))
                }

            } finally {

                if (active) {
                    setLoading(false)
                }
            }
        }

        void initializeAuth()


        return () => {

            active = false

            window.removeEventListener(
                'linkx:session-expired',
                handleSessionExpired
            )
        }

    }, [])


    // Login

    async function login(
        email: string,
        password: string
    ) {

        await authService.login(email, password)

        const currentUser =
            await authService.getCurrentUser()

        setUser(currentUser)
    }


    // Logout

    async function logout() {

        await authService.logout()

        setUser(null)
    }


    // Refresh User Information

    async function refreshUser() {

        const currentUser =
            await authService.getCurrentUser()

        setUser(currentUser)
    }


    return (

        <AuthContext.Provider
            value={{
                user,
                loading,
                error,
                login,
                logout,
                refreshUser
            }}
        >
            {children}
        </AuthContext.Provider>
    )
}


// Custom Authentication Hook

export function useAuth() {

    const context = useContext(AuthContext)

    if (!context) {
        throw new Error(
            'useAuth must be used inside AuthProvider'
        )
    }

    return context
}