import type { CategoryClick } from '../types/analytics.types'


interface CategoryChartProps {

    title: string

    data: CategoryClick[]

    totalClicks: number

    note?: string
}


export default function CategoryChart({

    title,
    data,
    totalClicks,
    note

}: CategoryChartProps) {

    return (

        <section className="panel min-w-0">

            <h2 className="text-lg font-semibold mb-5">

                {title}

            </h2>


            {data.length === 0 ? (

                <div className="muted text-sm py-8 text-center">

                    No data available yet.

                </div>

            ) : (

                <div className="space-y-5">

                    {data.map(item => {

                        const percentage = totalClicks > 0

                            ? (item.clicks / totalClicks) * 100

                            : 0

                        return (

                            <div key={item.category}>

                                <div className="flex justify-between gap-3 mb-2 text-sm">

                                    <span className="font-medium break-all">

                                        {item.category}

                                    </span>

                                    <span className="muted shrink-0">

                                        {item.clicks} ({percentage.toFixed(1)}%)

                                    </span>

                                </div>


                                <div className="h-2.5 rounded-full overflow-hidden bg-[var(--border)]">

                                    <div
                                        className="h-full rounded-full bg-[var(--primary)]"
                                        style={{
                                            width: `${Math.min(percentage, 100)}%`
                                        }}
                                    />

                                </div>

                            </div>
                        )
                    })}

                </div>
            )}


            {note && (

                <p className="muted text-xs mt-5">

                    {note}

                </p>
            )}

        </section>
    )
}