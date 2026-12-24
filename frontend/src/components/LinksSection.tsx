import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'

import {
    Plus,
    Search,
    Link2,
    ChevronLeft,
    ChevronRight
} from 'lucide-react'

import { linkService } from '../services/link.service'
import { getErrorMessage } from '../services/api'

import type {
    LinkData,
    LinkPageResponse,
    LinkStatus,
    LinkSort
} from '../types/link.types'

import LinkCard from './LinkCard'
import LinkDialog from './LinkDialog'
import QrCodeDialog from './QrCodeDialog'


interface LinksSectionProps {
    refresh: number
    onChanged: () => void
}


type DialogState =
    | { mode: 'create' }
    | { mode: 'edit'; link: LinkData }
    | null


export default function LinksSection({
    refresh,
    onChanged
}: LinksSectionProps) {

    const [data, setData] =
        useState<LinkPageResponse | null>(null)

    const [searchInput, setSearchInput] = useState('')

    const [search, setSearch] = useState('')

    const [status, setStatus] =
        useState<LinkStatus>('ALL')

    const [sort, setSort] =
        useState<LinkSort>('newest')

    const [page, setPage] = useState(0)

    const [loading, setLoading] = useState(true)

    const [mutating, setMutating] = useState(false)

    const [error, setError] = useState('')

    const [notice, setNotice] = useState('')

    const [dialog, setDialog] =
        useState<DialogState>(null)

    const [qrLink, setQrLink] = useState<LinkData | null>(null)


    // Load Links from Backend

    useEffect(() => {

        let active = true

        async function loadLinks() {

            setLoading(true)

            setError('')

            try {

                const response = await linkService.getLinks({
                    search,
                    status,
                    sort,
                    page,
                    size: 10
                })

                if (!active) {
                    return
                }

                // Handle Empty Page After Deletion

                if (
                    page > 0
                    && page >= response.totalPages
                ) {

                    setPage(
                        Math.max(0, response.totalPages - 1)
                    )

                    return
                }

                setData(response)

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

        void loadLinks()

        return () => {
            active = false
        }

    }, [search, status, sort, page, refresh])


    // Search Links

    function handleSearch(
        event: FormEvent<HTMLFormElement>
    ) {

        event.preventDefault()

        setPage(0)

        setSearch(searchInput.trim())
    }


    // Copy Short URL

    async function copyLink(link: LinkData) {

        setError('')
        setNotice('')

        try {

            await navigator.clipboard.writeText(link.shortUrl)

            setNotice('Short URL copied to clipboard.')

        } catch {

            setError(
                'Unable to copy. Please select and copy the URL manually.'
            )
        }
    }


    // Share Short URL

    async function shareLink(link: LinkData) {

        if (!navigator.share) {

            await copyLink(link)

            return
        }

        try {

            await navigator.share({
                title: link.title || 'LinkX',
                url: link.shortUrl
            })

        } catch (error) {

            if (
                error instanceof Error
                && error.name === 'AbortError'
            ) {
                return
            }

            await copyLink(link)
        }
    }


    // Common Write Operation Handler

    async function mutate(
        action: () => Promise<unknown>,
        message: string
    ) {

        setMutating(true)
        setError('')
        setNotice('')

        try {

            await action()

            setNotice(message)

            onChanged()

        } catch (error) {

            setError(getErrorMessage(error))

        } finally {

            setMutating(false)
        }
    }


    // Activate or Deactivate

    async function toggleLink(link: LinkData) {

        await mutate(
            () => linkService.updateStatus(
                link.id,
                !link.active
            ),
            link.active
                ? 'Link deactivated.'
                : 'Link activated.'
        )
    }


    // Delete Link

    async function deleteLink(link: LinkData) {

        const confirmed = window.confirm(
            `Delete "${link.title || link.shortCode}" permanently?`
        )

        if (!confirmed) {
            return
        }

        await mutate(
            () => linkService.deleteLink(link.id),
            'Link deleted successfully.'
        )
    }


    // Handle Successful Creation or Update

    function handleSaved() {

        const created = dialog?.mode === 'create'

        setDialog(null)

        if (created) {

            setSearchInput('')
            setSearch('')
            setStatus('ALL')
            setSort('newest')
            setPage(0)
        }

        setNotice(
            created
                ? 'Link created successfully.'
                : 'Link updated successfully.'
        )

        onChanged()
    }


    return (

        <section className="space-y-4">

            {/* Section Heading */}

            <div className="flex flex-wrap items-center justify-between gap-3">

                <div>

                    <h2 className="text-xl font-bold">
                        My links
                    </h2>

                    <p className="muted text-sm mt-1">
                        Manage your shortened URLs.
                    </p>

                </div>


                <button
                    className="btn-primary"
                    onClick={() => setDialog({ mode: 'create' })}
                    disabled={mutating}
                >
                    <Plus size={18} />
                    Create link
                </button>

            </div>


            {/* Search and Filter Controls */}

            <div className="panel p-3 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">

                <form
                    onSubmit={handleSearch}
                    className="flex gap-2 lg:col-span-2"
                >

                    <input
                        className="input-field min-w-0"
                        placeholder="Search links..."
                        aria-label="Search links"
                        value={searchInput}
                        onChange={e => setSearchInput(e.target.value)}
                        maxLength={200}
                    />

                    <button
                        type="submit"
                        className="btn-secondary"
                        aria-label="Search"
                    >
                        <Search size={17} />
                    </button>

                </form>


                <select
                    className="input-field"
                    aria-label="Filter by status"
                    value={status}
                    onChange={e => {
                        setStatus(e.target.value as LinkStatus)
                        setPage(0)
                    }}
                >
                    <option value="ALL">All statuses</option>
                    <option value="ACTIVE">Active</option>
                    <option value="INACTIVE">Inactive</option>
                    <option value="EXPIRED">Expired</option>
                </select>


                <select
                    className="input-field"
                    aria-label="Sort links"
                    value={sort}
                    onChange={e => {
                        setSort(e.target.value as LinkSort)
                        setPage(0)
                    }}
                >
                    <option value="newest">Newest first</option>
                    <option value="oldest">Oldest first</option>
                    <option value="title">Title A–Z</option>
                </select>

            </div>


            {/* Messages */}

            {error && (

                <div className="error-message" role="alert">
                    {error}
                </div>

            )}


            {notice && (

                <div className="success-message" role="status">
                    {notice}
                </div>

            )}


            {/* Link List */}

            {loading ? (

                <div className="panel p-10 text-center">
                    <p className="muted">Loading links...</p>
                </div>

            ) : data && data.content.length > 0 ? (

                <div className="space-y-3">

                    {data.content.map(link => (

                        <LinkCard
                            key={link.id}
                            link={link}
                            disabled={mutating}
                            onCopy={() => void copyLink(link)}
                            onShare={() => void shareLink(link)}
                            onEdit={() =>
                                setDialog({
                                    mode: 'edit',
                                    link
                                })
                            }
                            onToggle={() => void toggleLink(link)}
                            onDelete={() => void deleteLink(link)}
                            onQrCode={() => setQrLink(link)}
                        />

                    ))}

                </div>

            ) : !error ? (

                <div className="panel p-10 text-center">

                    <Link2
                        size={32}
                        className="muted mx-auto mb-3"
                    />

                    <h3 className="font-semibold">
                        No matching links found
                    </h3>

                    <p className="muted text-sm mt-2">
                        Create a link or change your search filters.
                    </p>

                </div>

            ) : null}


            {/* Pagination */}

            {!loading && data && (

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <p className="muted text-sm">

                        {data.totalElements} matching links

                    </p>


                    {data.totalPages > 1 && (

                        <div className="flex items-center gap-2">

                            <button
                                className="btn-secondary"
                                disabled={data.first}
                                onClick={() => setPage(page - 1)}
                                aria-label="Previous page"
                            >
                                <ChevronLeft size={18} />
                            </button>

                            <span className="text-sm">

                                {data.page + 1} / {data.totalPages}

                            </span>

                            <button
                                className="btn-secondary"
                                disabled={data.last}
                                onClick={() => setPage(page + 1)}
                                aria-label="Next page"
                            >
                                <ChevronRight size={18} />
                            </button>

                        </div>

                    )}

                </div>

            )}


            {/* Create and Edit Dialog */}

            {dialog && (

                <LinkDialog
                    link={dialog.mode === 'edit'
                        ? dialog.link
                        : undefined}
                    onClose={() => setDialog(null)}
                    onSaved={handleSaved}
                />

            )}


            {qrLink && (

                <QrCodeDialog
                    key={qrLink.id}
                    link={qrLink}
                    onClose={() => setQrLink(null)}
                />

            )}

        </section>
    )
}