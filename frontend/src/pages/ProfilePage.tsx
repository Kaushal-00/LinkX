import { useState } from 'react'
import type { FormEvent } from 'react'

import { Link } from 'react-router-dom'

import { ArrowLeft, UserRound, LockKeyhole } from 'lucide-react'

import { useAuth } from '../context/AuthContext'

import { profileService } from '../services/profile.service'

import { getErrorMessage } from '../services/api'


export default function ProfilePage() {

    const { user, refreshUser } = useAuth()

    const [name, setName] =
        useState(user?.name ?? '')

    const [username, setUsername] =
        useState(user?.username ?? '')

    const [currentPassword, setCurrentPassword] =
        useState('')

    const [newPassword, setNewPassword] =
        useState('')

    const [confirmPassword, setConfirmPassword] =
        useState('')


    const [saving, setSaving] = useState(false)

    const [checking, setChecking] = useState(false)

    const [changing, setChanging] = useState(false)

    const [profileError, setProfileError] = useState('')

    const [profileMessage, setProfileMessage] = useState('')

    const [passwordError, setPasswordError] = useState('')


    // Check Username Availability

    async function checkUsername() {

        setChecking(true)
        setProfileError('')
        setProfileMessage('')

        try {

            const result =
                await profileService.checkUsername(
                    username.trim()
                )

            if (result.available) {

                setProfileMessage('Username is available.')

            } else {

                setProfileError('Username is already taken.')
            }

        } catch (error) {

            setProfileError(getErrorMessage(error))

        } finally {

            setChecking(false)
        }
    }


    // Update Profile

    async function saveProfile(
        event: FormEvent<HTMLFormElement>
    ) {

        event.preventDefault()

        setSaving(true)
        setProfileError('')
        setProfileMessage('')

        try {

            const updated =
                await profileService.updateProfile({
                    name: name.trim(),
                    username: username.trim()
                })

            setName(updated.name)
            setUsername(updated.username)

            await refreshUser()

            setProfileMessage(
                'Profile updated successfully.'
            )

        } catch (error) {

            setProfileError(getErrorMessage(error))

        } finally {

            setSaving(false)
        }
    }


    // Change Password

    async function changePassword(
        event: FormEvent<HTMLFormElement>
    ) {

        event.preventDefault()

        setPasswordError('')

        if (newPassword !== confirmPassword) {

            setPasswordError('New passwords do not match.')

            return
        }

        setChanging(true)

        try {

            await profileService.changePassword({
                currentPassword,
                newPassword
            })

            // Backend Invalidates Existing Sessions

            window.location.assign(
                '/login?passwordChanged=1'
            )

        } catch (error) {

            setPasswordError(getErrorMessage(error))

        } finally {

            setChanging(false)
        }
    }


    return (

        <div className="max-w-2xl mx-auto space-y-6">

            <Link
                to="/dashboard"
                className="muted inline-flex items-center gap-2 text-sm hover:underline"
            >
                <ArrowLeft size={17} />
                Back to dashboard
            </Link>


            <div>

                <h1 className="text-2xl sm:text-3xl font-bold">

                    Account settings

                </h1>

                <p className="muted text-sm mt-1">
                    Manage your profile and password.
                </p>

            </div>


            {/* User Profile */}

            <section className="panel p-5 sm:p-7">

                <div className="flex items-center gap-2 mb-6">

                    <UserRound size={21} />

                    <h2 className="text-lg font-semibold">

                        Profile information

                    </h2>

                </div>


                {profileError && (

                    <div className="error-message mb-4" role="alert">
                        {profileError}
                    </div>

                )}


                {profileMessage && (

                    <div className="success-message mb-4" role="status">
                        {profileMessage}
                    </div>

                )}


                <form
                    onSubmit={saveProfile}
                    className="space-y-5"
                >

                    <div>

                        <label
                            htmlFor="profile-name"
                            className="text-sm font-medium"
                        >
                            Full name
                        </label>

                        <input
                            id="profile-name"
                            className="input-field mt-1.5"
                            autoComplete="name"
                            value={name}
                            onChange={e => {
                                setName(e.target.value)
                                setProfileMessage('')
                            }}
                            required
                        />

                    </div>


                    <div>

                        <label
                            htmlFor="profile-username"
                            className="text-sm font-medium"
                        >
                            Username
                        </label>

                        <div className="flex gap-2 mt-1.5">

                            <input
                                id="profile-username"
                                className="input-field min-w-0"
                                autoComplete="username"
                                value={username}
                                onChange={e => {
                                    setUsername(e.target.value)
                                    setProfileMessage('')
                                }}
                                disabled={checking}
                                required
                            />

                            <button
                                type="button"
                                className="btn-secondary"
                                onClick={checkUsername}
                                disabled={
                                    checking
                                    || saving
                                    || !username.trim()
                                }
                            >
                                {checking ? 'Checking...' : 'Check'}
                            </button>

                        </div>

                    </div>


                    <div>

                        <label
                            htmlFor="profile-email"
                            className="text-sm font-medium"
                        >
                            Email address
                        </label>

                        <input
                            id="profile-email"
                            className="input-field mt-1.5 opacity-70"
                            type="email"
                            value={user?.email ?? ''}
                            readOnly
                        />

                        <p className="muted text-xs mt-2">
                            Your email address cannot be changed here.
                        </p>

                    </div>


                    <button
                        type="submit"
                        className="btn-primary"
                        disabled={saving || checking}
                    >
                        {saving ? 'Saving...' : 'Save changes'}
                    </button>

                </form>

            </section>


            {/* Password Management */}

            <section className="panel p-5 sm:p-7">

                <div className="flex items-center gap-2 mb-6">

                    <LockKeyhole size={21} />

                    <h2 className="text-lg font-semibold">

                        Change password

                    </h2>

                </div>


                {passwordError && (

                    <div className="error-message mb-4" role="alert">
                        {passwordError}
                    </div>

                )}


                <form
                    onSubmit={changePassword}
                    className="space-y-5"
                >

                    <div>

                        <label
                            htmlFor="current-password"
                            className="text-sm font-medium"
                        >
                            Current password
                        </label>

                        <input
                            id="current-password"
                            type="password"
                            className="input-field mt-1.5"
                            autoComplete="current-password"
                            value={currentPassword}
                            onChange={e => setCurrentPassword(e.target.value)}
                            required
                        />

                    </div>


                    <div>

                        <label
                            htmlFor="new-password"
                            className="text-sm font-medium"
                        >
                            New password
                        </label>

                        <input
                            id="new-password"
                            type="password"
                            className="input-field mt-1.5"
                            autoComplete="new-password"
                            value={newPassword}
                            onChange={e => setNewPassword(e.target.value)}
                            minLength={15}
                            required
                        />

                        <p className="muted text-xs mt-2">
                            Use at least 15 characters.
                        </p>

                    </div>


                    <div>

                        <label
                            htmlFor="confirm-password"
                            className="text-sm font-medium"
                        >
                            Confirm new password
                        </label>

                        <input
                            id="confirm-password"
                            type="password"
                            className="input-field mt-1.5"
                            autoComplete="new-password"
                            value={confirmPassword}
                            onChange={e => setConfirmPassword(e.target.value)}
                            required
                        />

                    </div>


                    <p className="muted text-sm">

                        Changing your password will sign you out.
                        You must log in again with your new password.

                    </p>


                    <button
                        type="submit"
                        className="btn-primary"
                        disabled={changing}
                    >

                        {changing
                            ? 'Changing password...'
                            : 'Change password'}

                    </button>

                </form>

            </section>

        </div>
    )
}