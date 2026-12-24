import { apiBlob } from './api'

export const qrService = {

    preview(id: number): Promise<Blob> {

        return apiBlob(`/links/${id}/qr-code`)
    },

    download(id: number): Promise<Blob> {

        return apiBlob(`/links/${id}/qr-code/download`)
    }
}