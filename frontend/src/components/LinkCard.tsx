import { Link } from 'react-router-dom'

import {
    Copy,
    Share2,
    Pencil,
    Trash2,
    MousePointerClick,
    ExternalLink,
    Power,
    QrCode,
    ChartColumn
} from 'lucide-react'

import type { LinkData } from '../types/link.types'


interface LinkCardProps {
    link: LinkData
    disabled: boolean
    onCopy: () => void
    onShare: () => void
    onEdit: () => void
    onToggle: () => void
    onDelete: () => void
    onQrCode: () => void
}


export default function LinkCard({
    link,
    disabled,
    onCopy,
    onShare,
    onEdit,
    onToggle,
    onDelete,
    onQrCode
}: LinkCardProps) {

    const expired = link.expiresAt !== null
        && new Date(link.expiresAt).getTime() <= Date.now()

    const status = expired
        ? 'Expired'
        : link.active
            ? 'Active'
            : 'Inactive'


    return (

        <article className="panel p-4 sm:p-5">

            <div className="flex items-start justify-between gap-3">

                <div className="min-w-0">

                    <h3 className="font-semibold break-words">

                        {link.title || link.shortCode}

                    </h3>

                    <a
                        href={link.shortUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="mt-2 inline-flex items-center gap-1 text-sm font-medium break-all hover:underline"
                    >
                        {link.shortUrl}

                        <ExternalLink
                            size={14}
                            className="shrink-0"
                        />
                    </a>

                    <p
                        className="muted text-xs mt-1 truncate"
                        title={link.originalUrl}
                    >
                        {link.originalUrl}
                    </p>

                </div>


                <span
                    className={`link-status shrink-0 status-${status.toLowerCase()}`}
                >
                    {status}
                </span>

            </div>


            <div className="flex flex-wrap gap-x-5 gap-y-2 mt-4">

                <div className="flex items-center gap-2 text-sm">

                    <MousePointerClick
                        size={17}
                        className="muted"
                    />

                    <span className="font-medium">
                        {link.totalClicks.toLocaleString()} clicks
                    </span>

                </div>

                <span className="muted text-xs self-center">

                    Created {new Date(link.createdAt).toLocaleDateString()}

                </span>

                {link.expiresAt && (

                    <span className="muted text-xs self-center">
                        Expires {new Date(link.expiresAt).toLocaleString()}
                    </span>

                )}

            </div>


            <div
                className="mt-4 pt-4 flex flex-wrap items-center gap-2"
                style={{ borderTop: '1px solid var(--border)' }}
            >

                <button
                    type="button"
                    className="btn-secondary"
                    onClick={onCopy}
                >
                    <Copy size={15} /> Copy
                </button>


                <button
                    type="button"
                    className="btn-secondary"
                    onClick={onShare}
                >
                    <Share2 size={15} /> Share
                </button>


                <button
                    type="button"
                    className="btn-secondary"
                    onClick={onEdit}
                    disabled={disabled}
                >
                    <Pencil size={15} /> Edit
                </button>


                <button
                    type="button"
                    className="btn-secondary"
                    disabled={disabled}
                    onClick={onQrCode}
                >

                    <QrCode size={16} />

                    QR Code

                </button>


                <Link
                    to={`/links/${link.id}/analytics`}
                    className="btn-secondary"
                >

                    <ChartColumn size={16} />

                    Analytics

                </Link>


                <button
                    type="button"
                    className="btn-secondary"
                    onClick={onToggle}
                    disabled={disabled || expired}
                    title={expired
                        ? 'Edit the expiration date first'
                        : undefined}
                >
                    <Power size={15} />

                    {link.active ? 'Deactivate' : 'Activate'}
                </button>


                <button
                    type="button"
                    className="btn-secondary"
                    style={{ color: 'var(--error)' }}
                    onClick={onDelete}
                    disabled={disabled}
                >
                    <Trash2 size={15} /> Delete
                </button>

            </div>

        </article>
    )
}