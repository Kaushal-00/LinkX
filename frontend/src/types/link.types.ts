export interface LinkData {
    id: number
    originalUrl: string
    shortCode: string
    shortUrl: string
    title: string | null
    active: boolean
    expiresAt: string | null
    createdAt: string
    updatedAt: string
    totalClicks: number
}


export interface LinkPageResponse {
    content: LinkData[]
    page: number
    size: number
    totalElements: number
    totalPages: number
    first: boolean
    last: boolean
}


export interface UpdateLinkRequest {
    originalUrl: string
    title: string | null
    expiresAt: string | null
}


export interface CreateLinkRequest extends UpdateLinkRequest {
    customAlias: string | null
}


export type LinkStatus =
    'ALL' | 'ACTIVE' | 'INACTIVE' | 'EXPIRED'


export type LinkSort =
    'newest' | 'oldest' | 'title'


export interface LinkFilters {
    search: string
    status: LinkStatus
    sort: LinkSort
    page: number
    size: number
}


export interface AliasAvailability {
    alias: string
    available: boolean
}