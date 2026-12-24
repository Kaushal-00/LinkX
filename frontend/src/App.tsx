import {
    Routes,
    Route,
    Navigate
} from 'react-router-dom'

import { useAuth } from './context/AuthContext'

import AppLayout from './components/AppLayout'
import AuthPage from './pages/AuthPage'
import DashboardPage from './pages/DashboardPage'
import ProfilePage from './pages/ProfilePage'
import AnalyticsPage from './pages/AnalyticsPage'


export default function App() {

    const { user, loading, error } = useAuth()


    if (loading) {

        return (

            <div className="min-h-dvh flex items-center justify-center">

                <p className="muted text-sm">
                    Loading LinkX...
                </p>

            </div>
        )
    }


    if (error) {

        return (

            <div className="min-h-dvh flex items-center justify-center p-4">

                <div className="panel max-w-sm p-6 text-center space-y-4">

                    <h1 className="text-xl font-semibold">
                        Unable to connect
                    </h1>

                    <p className="muted text-sm">
                        {error}
                    </p>

                    <button
                        className="btn-primary"
                        onClick={() => window.location.reload()}
                    >
                        Try again
                    </button>

                </div>

            </div>
        )
    }


    return (

        <Routes>

            <Route
                path="/"
                element={
                    <Navigate
                        to={user ? '/dashboard' : '/login'}
                        replace
                    />
                }
            />


            <Route
                path="/login"
                element={
                    user
                        ? <Navigate to="/dashboard" replace />
                        : <AuthPage key="login" mode="login" />
                }
            />


            <Route
                path="/register"
                element={
                    user
                        ? <Navigate to="/dashboard" replace />
                        : <AuthPage key="register" mode="register" />
                }
            />


            {/* Protected Routes */}

            <Route element={<AppLayout />}>

                <Route
                    path="/dashboard"
                    element={<DashboardPage />}
                />

                <Route
                    path="/profile"
                    element={<ProfilePage />}
                />

                <Route
                    path="/links/:id/analytics"
                    element={<AnalyticsPage />}
                />

            </Route>


            <Route
                path="*"
                element={<Navigate to="/" replace />}
            />

        </Routes>
    )
}