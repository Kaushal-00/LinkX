import { useEffect, useRef, useState } from 'react'
import { Download, X } from 'lucide-react'

import { qrService } from '../services/qr.service'
import { getErrorMessage } from '../services/api'

import type { LinkData } from '../types/link.types'

interface QrCodeDialogProps {

    link: LinkData
    onClose: () => void
}

export default function QrCodeDialog({
    link,
    onClose
}: QrCodeDialogProps) {

    const dialogRef = useRef<HTMLDialogElement>(null)

    const [previewUrl, setPreviewUrl] = useState('')
    const [loading, setLoading] = useState(true)
    const [downloading, setDownloading] = useState(false)
    const [error, setError] = useState('')


    // Open native HTML dialog

    useEffect(() => {

        const dialog = dialogRef.current

        dialog?.showModal()

        return () => {
            dialog?.close()
        }

    }, [])


    // Load QR code preview

    useEffect(() => {

        let active = true
        let objectUrl = ''

        async function loadQrCode() {

            setLoading(true)
            setError('')
            setPreviewUrl('')

            try {

                const image = await qrService.preview(link.id)

                if (active) {

                    objectUrl = URL.createObjectURL(image)

                    setPreviewUrl(objectUrl)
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

        loadQrCode()

        return () => {

            active = false

            if (objectUrl) {
                URL.revokeObjectURL(objectUrl)
            }
        }

    }, [link.id])


    // Download PNG file

    async function handleDownload() {

        setDownloading(true)
        setError('')

        try {

            const image = await qrService.download(link.id)

            const url = URL.createObjectURL(image)

            const anchor = document.createElement('a')

            anchor.href = url
            anchor.download = `linkx-qr-${link.id}.png`

            document.body.appendChild(anchor)

            anchor.click()

            anchor.remove()

            window.setTimeout(() => {
                URL.revokeObjectURL(url)
            }, 1000)

        } catch (error) {

            setError(getErrorMessage(error))

        } finally {

            setDownloading(false)
        }
    }


    return (

        <dialog
            ref={dialogRef}
            className="modal"
            aria-labelledby="qr-dialog-title"
            onCancel={event => {

                event.preventDefault()
                onClose()
            }}
        >

            <div className="flex items-center justify-between mb-5">

                <h2
                    id="qr-dialog-title"
                    className="text-xl font-semibold"
                >
                    QR Code
                </h2>

                <button
                    type="button"
                    className="btn-secondary"
                    onClick={onClose}
                    aria-label="Close"
                >
                    <X size={18} />
                </button>

            </div>


            <div className="text-center mb-5">

                <h3 className="font-semibold break-words">

                    {link.title || link.shortCode}

                </h3>

                <p className="muted text-sm break-all mt-1">

                    {link.shortUrl}

                </p>

            </div>


            {error && (

                <div className="error-message mb-4" role="alert">

                    {error}

                </div>
            )}


            {loading && (

                <div
                    className="py-16 text-center muted"
                    role="status"
                >
                    Generating QR code...
                </div>
            )}


            {previewUrl && (

                <div className="bg-white rounded-xl p-4 mb-5">

                    <img
                        src={previewUrl}
                        alt={`QR code for ${link.shortCode}`}
                        width={300}
                        height={300}
                        className="mx-auto max-w-full h-auto"
                    />

                </div>
            )}


            <p className="muted text-sm text-center mb-5">

                This QR code remains the same when you update
                the destination URL.

            </p>


            <button
                type="button"
                className="btn-primary w-full justify-center"
                disabled={loading || downloading || !previewUrl}
                onClick={handleDownload}
            >

                <Download size={18} />

                {downloading ? 'Downloading...' : 'Download PNG'}

            </button>

        </dialog>
    )
}