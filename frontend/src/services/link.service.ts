import { apiRequest } from './api'

import type {
    LinkData,
    LinkPageResponse,
    LinkFilters,
    CreateLinkRequest,
    UpdateLinkRequest,
    AliasAvailability
} from '../types/link.types'


export const linkService = {

    getLinks(filters: LinkFilters): Promise<LinkPageResponse> {

        const params = new URLSearchParams({
            search: filters.search,
            status: filters.status,
            sort: filters.sort,
            page: String(filters.page),
            size: String(filters.size)
        })

        return apiRequest<LinkPageResponse>(
            `/links?${params.toString()}`
        )
    },


    getLink(id: number): Promise<LinkData> {

        return apiRequest<LinkData>(`/links/${id}`)
    },


    createLink(data: CreateLinkRequest): Promise<LinkData> {

        return apiRequest<LinkData>('/links', {
            method: 'POST',
            body: JSON.stringify(data)
        })
    },


    updateLink(
        id: number,
        data: UpdateLinkRequest
    ): Promise<LinkData> {

        return apiRequest<LinkData>(`/links/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        })
    },


    updateStatus(
        id: number,
        active: boolean
    ): Promise<LinkData> {

        return apiRequest<LinkData>(`/links/${id}/status`, {
            method: 'PATCH',
            body: JSON.stringify({ active })
        })
    },


    deleteLink(id: number): Promise<void> {

        return apiRequest<void>(`/links/${id}`, {
            method: 'DELETE'
        })
    },


    checkAlias(alias: string): Promise<AliasAvailability> {

        return apiRequest<AliasAvailability>(
            `/links/availability?alias=${encodeURIComponent(alias)}`
        )
    },


    suggestAlias(): Promise<{ alias: string }> {

        return apiRequest<{ alias: string }>(
            '/links/suggest-alias'
        )
    }
}