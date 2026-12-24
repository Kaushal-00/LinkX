import { apiRequest } from './api'

import type { User } from '../types/auth.types'


interface UpdateProfileRequest {
    name: string
    username: string
}


interface ChangePasswordRequest {
    currentPassword: string
    newPassword: string
}


export const profileService = {

    updateProfile(
        data: UpdateProfileRequest
    ): Promise<User> {

        return apiRequest<User>('/auth/profile', {
            method: 'PUT',
            body: JSON.stringify(data)
        })
    },


    checkUsername(
        username: string
    ): Promise<{ username: string; available: boolean }> {

        return apiRequest(
            `/auth/username-availability?username=${encodeURIComponent(username)}`
        )
    },


    changePassword(
        data: ChangePasswordRequest
    ): Promise<void> {

        return apiRequest<void>('/auth/password', {
            method: 'PUT',
            body: JSON.stringify(data)
        })
    }
}