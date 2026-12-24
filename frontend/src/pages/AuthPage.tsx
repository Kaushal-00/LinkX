import { useState } from 'react'
import type { FormEvent } from 'react'

import {
    Link,
    useLocation,
    useNavigate
} from 'react-router-dom'

import {
    Link2,
    Eye,
    EyeOff,
    ArrowRight
} from 'lucide-react'

import { useAuth } from '../context/AuthContext'
import { authService } from '../services/auth.service'
import { getErrorMessage } from '../services/api'

import ThemeToggle from '../components/ThemeToggle'


interface AuthPageProps {
    mode: 'login' | 'register'
}


export default function AuthPage({ mode }: AuthPageProps) {

    const isRegister = mode === 'register'

    const navigate = useNavigate()

    const location = useLocation()

    const { login } = useAuth()


    const [form, setForm] = useState({

        name: '',
        username: '',
        email: '',
        password: ''
    })


    const [showPassword, setShowPassword] = useState(false)

    const [loading, setLoading] = useState(false)

    const [error, setError] = useState('')


    function updateField(
        field: keyof typeof form,
        value: string
    ) {

        setForm(previous => ({
            ...previous,
            [field]: value
        }))
    }


    async function handleSubmit(
        event: FormEvent<HTMLFormElement>
    ) {

        event.preventDefault()

        setLoading(true)

        setError('')

        try {

            if (isRegister) {

                await authService.register(form)

                navigate('/login', {
                    replace: true,
                    state: { registered: true }
                })

            } else {

                await login(form.email, form.password)

                navigate('/dashboard', {
                    replace: true
                })
            }

        } catch (error) {

            setError(getErrorMessage(error))

        } finally {

            setLoading(false)
        }
    }


    return (

        <div className="min-h-dvh flex flex-col">

            {/* Header */}

            <header className="flex items-center justify-between p-5 sm:px-10">

                <div className="flex items-center gap-2">

                    <div className="rounded-xl bg-(--primary) text-(--primary-text) p-2">
                        <Link2 size={22} />
                    </div>

                    <span className="text-xl font-bold tracking-tight">
                        LinkX
                    </span>

                </div>

                <ThemeToggle />

            </header>


            {/* Authentication Form */}

            <main className="flex flex-1 items-center justify-center px-4 py-8">

                <section className="panel w-full max-w-md p-6 sm:p-9">

                    <h1 className="text-2xl font-bold tracking-tight">

                        {isRegister
                            ? 'Create your account'
                            : 'Welcome back'}

                    </h1>

                    <p className="muted mt-2 mb-7 text-sm">

                        {isRegister
                            ? 'Create and manage your links with LinkX.'
                            : 'Sign in to your LinkX workspace.'}

                    </p>


                    {error && (
                        <div className="error-message mb-4" role="alert">
                            {error}
                        </div>
                    )}


                    {!isRegister && location.state?.registered && (
                        <div className="success-message mb-4" role="status">
                            Account created. You can now sign in.
                        </div>
                    )}


                    {!isRegister
                        && new URLSearchParams(location.search)
                            .get('passwordChanged') === '1'
                        && (

                            <div className="success-message mb-4" role="status">

                                Password changed successfully.
                                Sign in with your new password.

                            </div>

                        )}


                    <form
                        onSubmit={handleSubmit}
                        className="space-y-4"
                    >

                        {isRegister && (

                            <>

                                <div>

                                    <label
                                        htmlFor="name"
                                        className="text-sm font-medium"
                                    >
                                        Full name
                                    </label>

                                    <input
                                        id="name"
                                        className="input-field mt-1.5"
                                        placeholder="Kaushal Kathiriya"
                                        autoComplete="name"
                                        value={form.name}
                                        onChange={e => updateField('name', e.target.value)}
                                        required
                                    />

                                </div>


                                <div>

                                    <label
                                        htmlFor="username"
                                        className="text-sm font-medium"
                                    >
                                        Username
                                    </label>

                                    <input
                                        id="username"
                                        className="input-field mt-1.5"
                                        placeholder="kaushal"
                                        autoComplete="username"
                                        value={form.username}
                                        onChange={e => updateField('username', e.target.value)}
                                        required
                                    />

                                </div>

                            </>

                        )}


                        <div>

                            <label
                                htmlFor="email"
                                className="text-sm font-medium"
                            >
                                Email address
                            </label>

                            <input
                                id="email"
                                className="input-field mt-1.5"
                                type="email"
                                placeholder="you@example.com"
                                autoComplete="email"
                                value={form.email}
                                onChange={e => updateField('email', e.target.value)}
                                required
                            />

                        </div>


                        <div>

                            <label
                                htmlFor="password"
                                className="text-sm font-medium"
                            >
                                Password
                            </label>

                            <div className="relative mt-1.5">

                                <input
                                    id="password"
                                    className="input-field pr-11!"
                                    type={showPassword ? 'text' : 'password'}
                                    placeholder="Enter your password"
                                    autoComplete={isRegister
                                        ? 'new-password'
                                        : 'current-password'}
                                    minLength={isRegister ? 15 : undefined}
                                    value={form.password}
                                    onChange={e => updateField('password', e.target.value)}
                                    required
                                />

                                <button
                                    type="button"
                                    className="muted absolute right-3 top-1/2 -translate-y-1/2"
                                    onClick={() => setShowPassword(!showPassword)}
                                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                                >
                                    {showPassword
                                        ? <EyeOff size={18} />
                                        : <Eye size={18} />}
                                </button>

                            </div>

                            {isRegister && (

                                <p className="muted mt-2 text-xs">
                                    Use at least 15 characters.
                                </p>

                            )}

                        </div>


                        <button
                            type="submit"
                            className="btn-primary w-full mt-2"
                            disabled={loading}
                        >

                            {loading
                                ? 'Please wait...'
                                : isRegister
                                    ? 'Create account'
                                    : 'Sign in'}

                            {!loading && <ArrowRight size={17} />}

                        </button>

                    </form>


                    <p className="muted mt-6 text-center text-sm">

                        {isRegister
                            ? 'Already have an account? '
                            : "Don't have an account? "}

                        <Link
                            to={isRegister ? '/login' : '/register'}
                            className="font-semibold text-(--text) hover:underline"
                        >
                            {isRegister ? 'Sign in' : 'Sign up'}
                        </Link>

                    </p>

                </section>

            </main>

        </div>
    )
}