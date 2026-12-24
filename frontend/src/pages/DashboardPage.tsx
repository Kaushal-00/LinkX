import { useEffect, useState } from 'react'

import {

    Link2,
    MousePointerClick,
    CircleCheck,
    CirclePause,
    Clock3,
    TrendingUp,
    RefreshCw

} from 'lucide-react'

import { useAuth } from '../context/AuthContext'

import { dashboardService } from '../services/dashboard.service'

import { getErrorMessage } from '../services/api'

import LinksSection from '../components/LinksSection'

import type {
    DashboardStatistics
} from '../types/dashboard.types'


export default function DashboardPage() {

    const { user } = useAuth()

    const [stats, setStats] =
        useState<DashboardStatistics | null>(null)

    const [loading, setLoading] = useState(true)

    const [error, setError] = useState('')

    const [refresh, setRefresh] = useState(0)


    // Load Dashboard Statistics

    useEffect(() => {

        let active = true

        async function loadStatistics() {

            setLoading(true)
            setError('')

            try {

                const data =
                    await dashboardService.getStatistics()

                if (active) {
                    setStats(data)
                }

            } catch (error) {

                if (active) {
                    setError(getErrorMessage(error))
                }

            } finally {

                if (active) {
                    setLoading(false)
                }
            }
        }

        void loadStatistics()

        return () => {
            active = false
        }

    }, [refresh])


    const cards = [

        {
            title: 'Total links',
            value: stats?.totalLinks,
            icon: Link2
        },

        {
            title: 'Total clicks',
            value: stats?.totalClicks,
            icon: MousePointerClick
        },

        {
            title: 'Active links',
            value: stats?.activeLinks,
            icon: CircleCheck
        },

        {
            title: "Today's clicks",
            value: stats?.todayClicks,
            icon: TrendingUp
        },

        {
            title: 'Inactive links',
            value: stats?.inactiveLinks,
            icon: CirclePause
        },

        {
            title: 'Expired links',
            value: stats?.expiredLinks,
            icon: Clock3
        }
    ]


    return (

        <div className="space-y-8">

            {/* Dashboard Heading */}

            <div className="flex flex-wrap items-center justify-between gap-4">

                <div>

                    <h1 className="text-2xl sm:text-3xl font-bold tracking-tight">

                        Overview

                    </h1>

                    <p className="muted mt-1 text-sm">

                        Welcome back, {user?.name}.

                    </p>

                </div>


                <button
                    className="btn-secondary"
                    onClick={() => setRefresh(refresh + 1)}
                    disabled={loading}
                >

                    <RefreshCw
                        size={16}
                        className={loading ? 'animate-spin' : ''}
                    />

                    Refresh

                </button>

            </div>


            {error && (

                <div className="error-message" role="alert">

                    {error}

                </div>

            )}


            {/* Statistics Cards */}

            <section className="grid grid-cols-2 lg:grid-cols-3 gap-3 sm:gap-5">

                {cards.map(card => {

                    const Icon = card.icon

                    return (

                        <div
                            key={card.title}
                            className="panel p-4 sm:p-6"
                        >

                            <div className="flex items-center justify-between gap-2">

                                <p className="muted text-xs sm:text-sm font-medium">

                                    {card.title}

                                </p>

                                <Icon
                                    size={19}
                                    className="muted shrink-0"
                                />

                            </div>


                            <p className="mt-4 text-2xl sm:text-3xl font-semibold tracking-tight tabular-nums">

                                {card.value === undefined
                                    ? loading ? '...' : '—'
                                    : card.value.toLocaleString()}

                            </p>

                        </div>

                    )
                })}

            </section>


            <p className="muted text-xs">

                Daily statistics use UTC.

            </p>


            <LinksSection
                refresh={refresh}
                onChanged={() =>
                    setRefresh(previous => previous + 1)
                }
            />

        </div>
    )
}