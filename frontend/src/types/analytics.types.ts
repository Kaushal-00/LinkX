export interface DailyClick {

    date: string
    clicks: number
}


export interface CategoryClick {

    category: string
    clicks: number
}


export interface LinkAnalyticsResponse {

    linkId: number

    title: string | null

    shortUrl: string


    totalClicks: number

    todayClicks: number

    last7DaysClicks: number

    last30DaysClicks: number


    lastAccessedAt: string | null


    dailyClicks: DailyClick[]

    browsers: CategoryClick[]

    devices: CategoryClick[]

    operatingSystems: CategoryClick[]

    referrers: CategoryClick[]
}