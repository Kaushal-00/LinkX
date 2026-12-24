import { useState } from 'react'

import {
    Link,
    Navigate,
    Outlet
} from 'react-router-dom'

import {
    Link2,
    LogOut,
    UserRound
} from 'lucide-react'

import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../services/api'

import ThemeToggle from './ThemeToggle'


export default function AppLayout() {

    const { user, logout } = useAuth()

    const [loading, setLoading] = useState(false)

    const [error, setError] = useState('')


    // Protect Authenticated Pages

    if (!user) {

        return <Navigate to="/login" replace />
    }


    async function handleLogout() {

        setLoading(true)

        setError('')

        try {

            await logout()

        } catch (error) {

            setError(getErrorMessage(error))

        } finally {

            setLoading(false)
        }
    }


    return (

        <div className="min-h-dvh">

            <header className="app-header sticky top-0 z-10">

                <div className="mx-auto max-w-6xl flex items-center justify-between gap-3 px-4 sm:px-6 py-4">

                    <Link
                        to="/dashboard"
                        className="flex items-center gap-2"
                    >

                        <div className="rounded-xl bg-(--primary) text-(--primary-text) p-2">

                            <Link2 size={21} />

                        </div>

                        <span className="text-xl font-bold tracking-tight">

                            LinkX

                        </span>

                    </Link>


                    <div className="flex items-center gap-2 sm:gap-4">

                        <div className="hidden sm:block text-right">

                            <p className="text-sm font-semibold">
                                {user.name}
                            </p>

                            <p className="muted text-xs">
                                @{user.username}
                            </p>

                        </div>


                        <Link
                            to="/profile"
                            className="btn-secondary"
                            aria-label="Account settings"
                            title="Account settings"
                        >

                            <UserRound size={18} />

                            <span className="hidden md:inline">
                                Profile
                            </span>

                        </Link>


                        <ThemeToggle />


                        <button
                            className="btn-secondary"
                            onClick={handleLogout}
                            disabled={loading}
                            aria-label="Log out"
                        >

                            <LogOut size={17} />

                            <span className="hidden sm:inline">

                                {loading ? 'Signing out...' : 'Logout'}

                            </span>

                        </button>

                    </div>

                </div>

            </header>


            <main className="mx-auto max-w-6xl px-4 sm:px-6 py-8">

                {error && (

                    <div className="error-message mb-4" role="alert">

                        {error}

                    </div>

                )}

                <Outlet />

            </main>

        </div>
    )
}