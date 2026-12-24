import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'

import {
    ArrowLeft,
    RefreshCw
} from 'lucide-react'

import {
    ResponsiveContainer,
    LineChart,
    Line,
    CartesianGrid,
    XAxis,
    YAxis,
    Tooltip
} from 'recharts'

import CategoryChart from '../components/CategoryChart'

import { analyticsService } from '../services/analytics.service'
import { getErrorMessage } from '../services/api'

import type {
    LinkAnalyticsResponse
} from '../types/analytics.types'


export default function AnalyticsPage() {

    const { id } = useParams()

    const [analytics, setAnalytics] =
        useState<LinkAnalyticsResponse | null>(null)

    const [loading, setLoading] = useState(true)

    const [error, setError] = useState('')

    const [period, setPeriod] = useState<7 | 30>(30)

    const [refresh, setRefresh] = useState(0)


    // Load analytics

    useEffect(() => {

        let active = true

        async function loadAnalytics() {

            setLoading(true)
            setError('')
            setAnalytics(null)

            const linkId = Number(id)

            if (!Number.isSafeInteger(linkId) || linkId <= 0) {

                setError('Invalid link ID.')
                setLoading(false)

                return
            }

            try {

                const result =
                    await analyticsService.getLinkAnalytics(linkId)

                if (active) {
                    setAnalytics(result)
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

        loadAnalytics()

        return () => {
            active = false
        }

    }, [id, refresh])


    // Select last 7 or 30 days

    const chartData =
        analytics?.dailyClicks.slice(-period) ?? []


    // Convert date to readable format

    function formatDate(value: string): string {

        return new Date(`${value}T00:00:00Z`)
            .toLocaleDateString(undefined, {

                month: 'short',
                day: 'numeric',
                timeZone: 'UTC'
            })
    }


    return (

        <div className="space-y-6">

            {/* Navigation */}

            <div className="flex items-center justify-between gap-3">

                <Link
                    to="/dashboard"
                    className="btn-secondary"
                >

                    <ArrowLeft size={17} />

                    Dashboard

                </Link>


                <button
                    type="button"
                    className="btn-secondary"
                    disabled={loading}
                    onClick={() => setRefresh(value => value + 1)}
                >

                    <RefreshCw size={17} />

                    Refresh

                </button>

            </div>


            {/* Loading state */}

            {loading && (

                <div
                    className="panel text-center py-16 muted"
                    role="status"
                >

                    Loading analytics...

                </div>
            )}


            {/* Error state */}

            {error && (

                <div className="error-message" role="alert">

                    {error}

                </div>
            )}


            {analytics && !loading && (

                <>

                    {/* Page header */}

                    <div>

                        <h1 className="text-2xl sm:text-3xl font-semibold">

                            Link Analytics

                        </h1>

                        <h2 className="text-lg font-medium mt-3 break-words">

                            {analytics.title || 'Untitled link'}

                        </h2>

                        <a
                            href={analytics.shortUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="muted text-sm break-all hover:underline"
                        >

                            {analytics.shortUrl}

                        </a>

                        <p className="muted text-sm mt-2">

                            Last accessed: {

                                analytics.lastAccessedAt

                                    ? new Date(
                                        analytics.lastAccessedAt
                                    ).toLocaleString()

                                    : 'Never'
                            }

                        </p>

                    </div>


                    {/* Statistics cards */}

                    <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">

                        {[

                            {
                                label: 'Total clicks',
                                value: analytics.totalClicks
                            },

                            {
                                label: "Today's clicks",
                                value: analytics.todayClicks
                            },

                            {
                                label: 'Last 7 days',
                                value: analytics.last7DaysClicks
                            },

                            {
                                label: 'Last 30 days',
                                value: analytics.last30DaysClicks
                            }

                        ].map(stat => (

                            <div
                                key={stat.label}
                                className="panel"
                            >

                                <p className="muted text-sm">

                                    {stat.label}

                                </p>

                                <p className="text-2xl sm:text-3xl font-semibold mt-2 break-all">

                                    {stat.value.toLocaleString()}

                                </p>

                            </div>

                        ))}

                    </div>


                    {/* Traffic chart */}

                    <section className="panel min-w-0">

                        <div className="flex flex-wrap items-center justify-between gap-3 mb-5">

                            <div>

                                <h2 className="text-lg font-semibold">

                                    Clicks over time

                                </h2>

                                <p className="muted text-xs mt-1">

                                    Daily clicks · UTC

                                </p>

                            </div>


                            <div className="flex gap-2">

                                <button
                                    type="button"
                                    className={
                                        period === 7
                                            ? 'btn-primary'
                                            : 'btn-secondary'
                                    }
                                    aria-pressed={period === 7}
                                    onClick={() => setPeriod(7)}
                                >

                                    7 days

                                </button>


                                <button
                                    type="button"
                                    className={
                                        period === 30
                                            ? 'btn-primary'
                                            : 'btn-secondary'
                                    }
                                    aria-pressed={period === 30}
                                    onClick={() => setPeriod(30)}
                                >

                                    30 days

                                </button>

                            </div>

                        </div>


                        {chartData.every(item => item.clicks === 0) ? (

                            <div className="h-64 flex items-center justify-center muted text-sm text-center">

                                No clicks recorded during this period.

                            </div>

                        ) : (

                            <div className="h-64 sm:h-80 min-w-0">

                                <ResponsiveContainer
                                    width="100%"
                                    height="100%"
                                >

                                    <LineChart
                                        data={chartData}
                                        margin={{
                                            top: 10,
                                            right: 10,
                                            left: 0,
                                            bottom: 10
                                        }}
                                    >

                                        <CartesianGrid
                                            stroke="var(--border)"
                                            strokeDasharray="3 3"
                                            vertical={false}
                                        />


                                        <XAxis
                                            dataKey="date"
                                            tickFormatter={formatDate}
                                            minTickGap={25}
                                            tick={{
                                                fill: 'var(--muted)',
                                                fontSize: 11
                                            }}
                                            axisLine={false}
                                            tickLine={false}
                                        />


                                        <YAxis
                                            allowDecimals={false}
                                            width={36}
                                            tick={{
                                                fill: 'var(--muted)',
                                                fontSize: 11
                                            }}
                                            axisLine={false}
                                            tickLine={false}
                                        />


                                        <Tooltip
                                            labelFormatter={label =>
                                                formatDate(String(label))
                                            }
                                            contentStyle={{
                                                backgroundColor: 'var(--surface)',
                                                border: '1px solid var(--border)',
                                                borderRadius: '8px'
                                            }}
                                            labelStyle={{
                                                color: 'var(--text)'
                                            }}
                                            itemStyle={{
                                                color: 'var(--text)'
                                            }}
                                        />


                                        <Line
                                            type="linear"
                                            dataKey="clicks"
                                            name="Clicks"
                                            stroke="var(--primary)"
                                            strokeWidth={2}
                                            dot={false}
                                            activeDot={{ r: 5 }}
                                        />

                                    </LineChart>

                                </ResponsiveContainer>

                            </div>
                        )}

                    </section>


                    {/* Visitor information */}

                    <div>

                        <h2 className="text-xl font-semibold">

                            Visitor breakdown

                        </h2>

                        <p className="muted text-sm mt-1">

                            All-time recorded clicks

                        </p>

                    </div>


                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">

                        <CategoryChart
                            title="Browsers"
                            data={analytics.browsers}
                            totalClicks={analytics.totalClicks}
                        />


                        <CategoryChart
                            title="Devices"
                            data={analytics.devices}
                            totalClicks={analytics.totalClicks}
                        />


                        <CategoryChart
                            title="Operating systems"
                            data={analytics.operatingSystems}
                            totalClicks={analytics.totalClicks}
                        />


                        <CategoryChart
                            title="Referral sources"
                            data={analytics.referrers}
                            totalClicks={analytics.totalClicks}
                            note="Top 10 referral categories. Percentages are based on all recorded clicks."
                        />

                    </div>

                </>
            )}

        </div>
    )
}