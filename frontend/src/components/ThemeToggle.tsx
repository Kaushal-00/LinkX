import { useEffect, useState } from 'react'
import { Moon, Sun } from 'lucide-react'

export default function ThemeToggle() {

    const [dark, setDark] = useState(() => {

        const savedTheme = localStorage.getItem('linkx-theme')

        if (savedTheme !== null) {
            return savedTheme === 'dark'
        }

        return window.matchMedia('(prefers-color-scheme: dark)').matches
    })


    useEffect(() => {

        document.documentElement.classList.toggle('dark', dark)

        localStorage.setItem(
            'linkx-theme',
            dark ? 'dark' : 'light'
        )

    }, [dark])


    return (
        <button
            type="button"
            className="btn-secondary"
            onClick={() => setDark(!dark)}
            aria-label={dark ? 'Switch to light mode' : 'Switch to dark mode'}
            title={dark ? 'Light mode' : 'Dark mode'}
        >
            {dark ? <Sun size={18} /> : <Moon size={18} />}
        </button>
    )
}