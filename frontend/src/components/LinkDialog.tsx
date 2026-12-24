import { useEffect, useRef, useState } from 'react'
import type { FormEvent } from 'react'

import { X, RefreshCw } from 'lucide-react'

import { linkService } from '../services/link.service'
import { getErrorMessage } from '../services/api'

import type { LinkData } from '../types/link.types'


interface LinkDialogProps {
    link?: LinkData
    onClose: () => void
    onSaved: () => void
}


// Convert Backend Timestamp to Local Input Value

function toLocalDateTime(value: string | null): string {

    if (!value) {
        return ''
    }

    const date = new Date(value)

    const local = new Date(
        date.getTime() - date.getTimezoneOffset() * 60_000
    )

    return local.toISOString().slice(0, 16)
}


export default function LinkDialog({
    link,
    onClose,
    onSaved
}: LinkDialogProps) {

    const isEdit = Boolean(link)

    const dialogRef = useRef<HTMLDialogElement>(null)

    const [originalUrl, setOriginalUrl] =
        useState(link?.originalUrl ?? '')

    const [title, setTitle] =
        useState(link?.title ?? '')

    const [alias, setAlias] =
        useState(link?.shortCode ?? '')

    const [expiresAt, setExpiresAt] =
        useState(toLocalDateTime(link?.expiresAt ?? null))

    const [loading, setLoading] = useState(false)

    const [aliasLoading, setAliasLoading] = useState(false)

    const [error, setError] = useState('')

    const [aliasMessage, setAliasMessage] = useState('')

    const [aliasAvailable, setAliasAvailable] =
        useState<boolean | null>(null)


    // Open Dialog

    useEffect(() => {

        const dialog = dialogRef.current

        dialog?.showModal()

        return () => {
            dialog?.close()
        }

    }, [])


    // Automatically Suggest Alias for New Links

    useEffect(() => {

        if (link) {
            return
        }

        let active = true

        setAliasLoading(true)

        linkService.suggestAlias()
            .then(result => {

                if (active) {
                    setAlias(previous =>
                        previous || result.alias
                    )
                }
            })
            .catch(() => {

                if (active) {
                    setAliasMessage(
                        'Leave blank to generate an alias automatically.'
                    )
                }
            })
            .finally(() => {

                if (active) {
                    setAliasLoading(false)
                }
            })

        return () => {
            active = false
        }

    }, [link])


    // Suggest Another Random Alias

    async function generateAlias() {

        setAliasLoading(true)
        setAliasMessage('')
        setAliasAvailable(null)

        try {

            const result = await linkService.suggestAlias()

            setAlias(result.alias)

        } catch (error) {

            setAliasMessage(getErrorMessage(error))

        } finally {

            setAliasLoading(false)
        }
    }


    // Check Custom Alias Availability

    async function checkAlias() {

        if (!alias.trim()) {
            return
        }

        setAliasLoading(true)
        setAliasMessage('')
        setAliasAvailable(null)

        try {

            const result =
                await linkService.checkAlias(alias.trim())

            setAliasAvailable(result.available)

            setAliasMessage(
                result.available
                    ? 'Alias is available.'
                    : 'This alias is already taken.'
            )

        } catch (error) {

            setAliasMessage(getErrorMessage(error))

        } finally {

            setAliasLoading(false)
        }
    }


    // Create or Update Link

    async function handleSubmit(
        event: FormEvent<HTMLFormElement>
    ) {

        event.preventDefault()

        setLoading(true)
        setError('')

        try {

            const data = {

                originalUrl: originalUrl.trim(),

                title: title.trim() || null,

                expiresAt: expiresAt
                    ? new Date(expiresAt).toISOString()
                    : null
            }

            if (link) {

                await linkService.updateLink(link.id, data)

            } else {

                await linkService.createLink({
                    ...data,
                    customAlias: alias.trim() || null
                })
            }

            onSaved()

        } catch (error) {

            setError(getErrorMessage(error))

        } finally {

            setLoading(false)
        }
    }


    return (

        <dialog
            ref={dialogRef}
            className="modal"
            aria-labelledby="link-dialog-title"
            onCancel={event => {
                event.preventDefault()
                if (!loading) onClose()
            }}
        >

            <div className="flex items-center justify-between mb-6">

                <h2
                    id="link-dialog-title"
                    className="text-xl font-bold"
                >
                    {isEdit ? 'Edit link' : 'Create link'}
                </h2>

                <button
                    type="button"
                    className="muted"
                    disabled={loading}
                    onClick={onClose}
                    aria-label="Close dialog"
                >
                    <X size={22} />
                </button>

            </div>


            {error && (
                <div className="error-message mb-4" role="alert">
                    {error}
                </div>
            )}


            <form
                onSubmit={handleSubmit}
                className="space-y-5"
            >

                <div>
                    <label
                        htmlFor="destination"
                        className="text-sm font-medium"
                    >
                        Destination URL
                    </label>

                    <input
                        id="destination"
                        className="input-field mt-1.5"
                        type="url"
                        placeholder="https://example.com/long-url"
                        value={originalUrl}
                        onChange={e => setOriginalUrl(e.target.value)}
                        maxLength={2048}
                        required
                    />
                </div>


                <div>
                    <label
                        htmlFor="link-title"
                        className="text-sm font-medium"
                    >
                        Title (optional)
                    </label>

                    <input
                        id="link-title"
                        className="input-field mt-1.5"
                        placeholder="My Portfolio"
                        value={title}
                        onChange={e => setTitle(e.target.value)}
                        maxLength={255}
                    />
                </div>


                <div>

                    <label
                        htmlFor="alias"
                        className="text-sm font-medium"
                    >
                        Short alias
                    </label>

                    <div className="flex gap-2 mt-1.5">

                        <input
                            id="alias"
                            className="input-field min-w-0"
                            placeholder="Automatic alias"
                            value={alias}
                            onChange={e => {
                                setAlias(e.target.value)
                                setAliasMessage('')
                                setAliasAvailable(null)
                            }}
                            readOnly={isEdit}
                            disabled={aliasLoading}
                            maxLength={50}
                        />

                        {!isEdit && (

                            <button
                                type="button"
                                className="btn-secondary"
                                onClick={generateAlias}
                                disabled={aliasLoading || loading}
                                title="Generate another alias"
                                aria-label="Generate another alias"
                            >
                                <RefreshCw
                                    size={18}
                                    className={aliasLoading
                                        ? 'animate-spin'
                                        : ''}
                                />
                            </button>

                        )}

                    </div>


                    {isEdit ? (

                        <p className="muted text-xs mt-2">
                            The existing alias cannot be changed.
                        </p>

                    ) : (

                        <div className="mt-2">

                            <button
                                type="button"
                                className="text-sm font-medium underline"
                                onClick={checkAlias}
                                disabled={!alias.trim() || aliasLoading}
                            >
                                Check availability
                            </button>

                            {aliasMessage && (

                                <p
                                    role="status"
                                    className="text-xs mt-2"
                                    style={{
                                        color: aliasAvailable === true
                                            ? 'var(--success)'
                                            : aliasAvailable === false
                                                ? 'var(--error)'
                                                : 'var(--muted)'
                                    }}
                                >
                                    {aliasMessage}
                                </p>

                            )}

                        </div>

                    )}

                </div>


                <div>

                    <label
                        htmlFor="expiration"
                        className="text-sm font-medium"
                    >
                        Expiration date (optional)
                    </label>

                    <input
                        id="expiration"
                        className="input-field mt-1.5"
                        type="datetime-local"
                        value={expiresAt}
                        onChange={e => setExpiresAt(e.target.value)}
                    />

                    <p className="muted text-xs mt-2">
                        Leave empty for no expiration.
                    </p>

                </div>


                <div className="flex justify-end gap-2 pt-2">

                    <button
                        type="button"
                        className="btn-secondary"
                        onClick={onClose}
                        disabled={loading}
                    >
                        Cancel
                    </button>

                    <button
                        type="submit"
                        className="btn-primary"
                        disabled={loading || aliasLoading}
                    >
                        {loading
                            ? 'Saving...'
                            : isEdit
                                ? 'Save changes'
                                : 'Create link'}
                    </button>

                </div>

            </form>

        </dialog>
    )
}