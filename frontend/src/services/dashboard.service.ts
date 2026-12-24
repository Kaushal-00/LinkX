import { apiRequest } from './api'

import type {
    DashboardStatistics
} from '../types/dashboard.types'


export const dashboardService = {

    getStatistics(): Promise<DashboardStatistics> {

        return apiRequest<DashboardStatistics>(
            '/dashboard/statistics'
        )
    }
}