export interface HealthResponse {
  application: string
  status: string
  message: string
}

export interface DatabaseHealthResponse {
  database: string
  status: string
}
