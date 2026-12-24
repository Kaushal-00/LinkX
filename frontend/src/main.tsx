import { StrictMode } from 'react'

import { createRoot } from 'react-dom/client'

import { BrowserRouter } from 'react-router-dom'

import { AuthProvider } from './context/AuthContext'

import App from './App'

import './index.css'


// Restore Saved Theme Before Rendering

const savedTheme = localStorage.getItem('linkx-theme')

const darkTheme = savedTheme === 'dark'
    || (
        savedTheme === null
        && window.matchMedia('(prefers-color-scheme: dark)').matches
    )

document.documentElement.classList.toggle(
    'dark',
    darkTheme
)


// Render React Application

createRoot(document.getElementById('root')!).render(

    <StrictMode>

        <BrowserRouter>

            <AuthProvider>

                <App />

            </AuthProvider>

        </BrowserRouter>

    </StrictMode>
)