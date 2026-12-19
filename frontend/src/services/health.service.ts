import { API_BASE_URL } from '../config/api.config'

import type { HealthResponse, DatabaseHealthResponse } from '../types/health.types'

export async function getBackendHealth(): Promise<HealthResponse> {
  const response = await fetch(`${API_BASE_URL}/health`)

  if (!response.ok) {
    throw new Error('Unable to connect to backend')
  }

  return response.json()
}

export async function getDatabaseHealth(): Promise<DatabaseHealthResponse> {
  const response = await fetch(`${API_BASE_URL}/health/database`)

  if (!response.ok) {
    throw new Error('Database is unavailable')
  }

  return response.json()
}
