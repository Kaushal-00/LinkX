import { useEffect, useState } from 'react'

import { getBackendHealth, getDatabaseHealth } from '../services/health.service'

type HealthStatus = 'CHECKING' | 'UP' | 'DOWN'

function HomePage() {
  const [backendStatus, setBackendStatus] = useState<HealthStatus>('CHECKING')

  const [databaseStatus, setDatabaseStatus] = useState<HealthStatus>('CHECKING')

  async function checkHealth() {
    setBackendStatus('CHECKING')
    setDatabaseStatus('CHECKING')

    try {
      const backend = await getBackendHealth()

      setBackendStatus(backend.status === 'UP' ? 'UP' : 'DOWN')
    } catch {
      setBackendStatus('DOWN')
    }

    try {
      const database = await getDatabaseHealth()

      setDatabaseStatus(database.status === 'UP' ? 'UP' : 'DOWN')
    } catch {
      setDatabaseStatus('DOWN')
    }
  }

  useEffect(() => {
    void checkHealth()
  }, [])

  const services = [
    {
      name: 'React Frontend',
      description: 'React + TypeScript + Tailwind CSS',
      status: 'UP',
    },
    {
      name: 'Spring Boot Backend',
      description: 'REST API — Port 8080',
      status: backendStatus,
    },
    {
      name: 'MySQL Database',
      description: 'Database — linkx_db',
      status: databaseStatus,
    },
  ]

  return (
    <main className="flex min-h-screen items-center justify-center bg-neutral-100 px-6 py-12 text-neutral-900">
      <div className="w-full max-w-xl">
        <header className="mb-10 text-center">
          <div className="mb-6 inline-flex rounded-xl bg-neutral-900 px-5 py-3 text-2xl font-bold text-white">
            LinkX
          </div>

          <h1 className="text-4xl font-bold tracking-tight sm:text-5xl">Shorten. Share. Track.</h1>

          <p className="mt-4 text-neutral-500">URL Shortener and Link Management Platform</p>
        </header>

        <section className="rounded-2xl border border-neutral-200 bg-white p-6 shadow-sm">
          <h2 className="text-lg font-semibold">System Status</h2>

          <p className="mt-1 text-sm text-neutral-500">LinkX development environment</p>

          <div className="mt-6 space-y-4">
            {services.map((service) => (
              <div
                key={service.name}
                className="flex items-center justify-between gap-3 rounded-lg border border-neutral-200 p-4"
              >
                <div>
                  <p className="text-sm font-medium">{service.name}</p>

                  <p className="mt-1 text-xs text-neutral-500">{service.description}</p>
                </div>

                <span
                  className={`rounded-full px-3 py-1 text-xs font-medium ${
                    service.status === 'UP'
                      ? 'bg-green-100 text-green-700'
                      : service.status === 'DOWN'
                        ? 'bg-red-100 text-red-700'
                        : 'bg-neutral-100 text-neutral-600'
                  }`}
                >
                  {service.status}
                </span>
              </div>
            ))}
          </div>

          <button
            onClick={checkHealth}
            disabled={backendStatus === 'CHECKING' || databaseStatus === 'CHECKING'}
            className="mt-6 w-full cursor-pointer rounded-lg bg-neutral-900 px-4 py-3 text-sm font-medium text-white transition hover:bg-neutral-700 disabled:cursor-not-allowed disabled:opacity-50"
          >
            Refresh Status
          </button>
        </section>

        <footer className="mt-8 text-center text-xs text-neutral-400">
          LinkX — Development Version 0.1.0
        </footer>
      </div>
    </main>
  )
}

export default HomePage
