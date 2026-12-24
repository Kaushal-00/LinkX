import { apiRequest } from './api'

import type {
    LinkAnalyticsResponse
} from '../types/analytics.types'


export const analyticsService = {

    getLinkAnalytics(id: number): Promise<LinkAnalyticsResponse> {

        return apiRequest<LinkAnalyticsResponse>(
            `/links/${id}/analytics`
        )
    }
}