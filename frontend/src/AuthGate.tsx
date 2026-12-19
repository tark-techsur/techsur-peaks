import { useEffect, useState, type FormEvent } from "react"
import App from "./App"
import { authClient, emailOtpClient } from "./lib/auth"
import { api, type Explorer } from "./lib/api"

const states = [
  "AL",
  "AK",
  "AZ",
  "AR",
  "CA",
  "CO",
  "CT",
  "DE",
  "DC",
  "FL",
  "GA",
  "HI",
  "ID",
  "IL",
  "IN",
  "IA",
  "KS",
  "KY",
  "LA",
  "ME",
  "MD",
  "MA",
  "MI",
  "MN",
  "MS",
  "MO",
  "MT",
  "NE",
  "NV",
  "NH",
  "NJ",
  "NM",
  "NY",
  "NC",
  "ND",
  "OH",
  "OK",
  "OR",
  "PA",
  "RI",
  "SC",
  "SD",
  "TN",
  "TX",
  "UT",
  "VT",
  "VA",
  "WA",
  "WV",
  "WI",
  "WY",
]
const draftKey = (address: string) =>
  `peaks-profile-draft:${address.trim().toLowerCase()}`

export function AuthGate() {
  const [signedIn, setSignedIn] = useState(false)
  const [loading, setLoading] = useState(true)
  const [profile, setProfile] = useState<Explorer | null>(null)
  const [needsProfile, setNeedsProfile] = useState(false)
  const [signup, setSignup] = useState(false)
  const [verifying, setVerifying] = useState(false)
  const [code, setCode] = useState("")
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [firstName, setFirstName] = useState("")
  const [lastName, setLastName] = useState("")
  const [jobTitle, setJobTitle] = useState("")
  const [city, setCity] = useState("")
  const [state, setState] = useState("")
  const [bio, setBio] = useState("")
  const [photo, setPhoto] = useState<File | null>(null)
  const [error, setError] = useState("")
  const [message, setMessage] = useState("")
  const [busy, setBusy] = useState(false)

  async function loadSession(createSignupProfile = false) {
    const result = await authClient.getSession()
    if (result.error)
      throw new Error(result.error.message || "Could not check your session.")
    if (!result.data?.session) {
      setSignedIn(false)
      setProfile(null)
      return
    }
    setSignedIn(true)
    const address = result.data.user?.email
    if (address) {
      try {
        const draft = JSON.parse(
          localStorage.getItem(draftKey(address)) || "null",
        )
        if (draft) {
          setFirstName(draft.firstName || "")
          setLastName(draft.lastName || "")
          setJobTitle(draft.jobTitle || "")
          setCity(draft.city || "")
          setState(draft.state || "")
          setBio(draft.bio || "")
        }
      } catch {
        /* Profile details can be entered again if local storage is unavailable. */
      }
    }
    try {
      setProfile(await api.me())
      setNeedsProfile(false)
    } catch (err) {
      if (!(err instanceof Error && err.message.includes("(404)"))) throw err
      // A valid Auth account may still need its separate Peaks Explorer profile.
      setNeedsProfile(true)
      if (
        !createSignupProfile ||
        address?.toLowerCase() !== email.trim().toLowerCase() ||
        !firstName.trim() ||
        !lastName.trim()
      )
        return
      const createdProfile = await api.onboard({
        firstName,
        lastName,
        jobTitle,
        location: [city.trim(), state].filter(Boolean).join(", "),
        bio,
      })
      if (photo) {
        try {
          await api.uploadPhoto(photo)
        } catch (error) {
          throw new Error(
            `Your profile was created, but the photo could not be uploaded. ${error instanceof Error ? error.message : "Please try again."} You can remove the photo to continue without it.`,
          )
        }
      }
      setProfile(createdProfile)
      setNeedsProfile(false)
      setPhoto(null)
      try {
        localStorage.removeItem(draftKey(address))
      } catch {
        /* The profile has already been saved. */
      }
    }
  }
  useEffect(() => {
    loadSession()
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  async function submit(event: FormEvent) {
    event.preventDefault()
    setBusy(true)
    setError("")
    setMessage("")
    try {
      if (verifying) {
        const result = await emailOtpClient.verifyEmail({
          email,
          otp: code.trim(),
        })
        if (result.error)
          throw new Error(result.error.message || "Could not verify your code.")
        const createSignupProfile = signup
        setVerifying(false)
        setSignup(false)
        setCode("")
        const session = await authClient.getSession()
        if (session.data?.session) {
          await loadSession(createSignupProfile)
          return
        }
        if (password) {
          const signIn = await authClient.signIn.email({ email, password })
          if (!signIn.error) {
            await loadSession(createSignupProfile)
            return
          }
        }
        setMessage("Email verified. Please sign in to continue.")
      } else if (signedIn && needsProfile) {
        const createdProfile = await api.onboard({
          firstName,
          lastName,
          jobTitle,
          location: [city.trim(), state].filter(Boolean).join(", "),
          bio,
        })
        if (photo) {
          try {
            await api.uploadPhoto(photo)
          } catch (err) {
            throw new Error(
              `Your profile was created, but the photo could not be uploaded. ${err instanceof Error ? err.message : "Please try again."} You can remove the photo to continue without it.`,
            )
          }
        }
        setProfile(createdProfile)
        setNeedsProfile(false)
        setPhoto(null)
        try {
          const session = await authClient.getSession()
          if (session.data?.user?.email)
            localStorage.removeItem(draftKey(session.data.user.email))
        } catch {
          /* The profile has already been saved. */
        }
      } else {
        if (signup) {
          try {
            localStorage.setItem(
              draftKey(email),
              JSON.stringify({
                firstName,
                lastName,
                jobTitle,
                city,
                state,
                bio,
              }),
            )
          } catch {
            /* The profile can be completed after sign-in. */
          }
        }
        const result = signup
          ? await authClient.signUp.email({
              name: `${firstName} ${lastName}`.trim(),
              email,
              password,
            })
          : await authClient.signIn.email({ email, password })
        if (result.error)
          throw new Error(result.error.message || "Authentication failed.")
        if (signup) {
          setVerifying(true)
          setMessage("A verification code has been sent to your email.")
        } else await loadSession()
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : "Please try again.")
    } finally {
      setBusy(false)
    }
  }
  async function resendCode() {
    setBusy(true)
    setError("")
    setMessage("")
    try {
      const result = await authClient.sendVerificationEmail({ email })
      if (result.error)
        throw new Error(
          result.error.message || "Could not send the verification code.",
        )
      setMessage("A verification code has been sent to your email.")
    } catch (err) {
      setError(err instanceof Error ? err.message : "Please try again.")
    } finally {
      setBusy(false)
    }
  }
  async function signOut() {
    const result = await authClient.signOut()
    if (result.error) {
      setError(result.error.message || "Could not sign out.")
      return
    }
    setSignedIn(false)
    setProfile(null)
    setNeedsProfile(false)
    setPassword("")
    setPhoto(null)
  }
  if (loading)
    return (
      <main className="min-h-screen bg-slate-950 p-8 text-white">
        Loading...
      </main>
    )
  if (profile)
    return <App explorerId={profile.id} onSignOut={() => void signOut()} />
  const onboarding = signedIn && needsProfile
  return (
    <main className="dark flex min-h-screen items-center justify-center bg-[#080f1f] px-5 text-slate-100">
      <section className="w-full max-w-md rounded-2xl border border-slate-800 bg-slate-900/70 p-8 shadow-xl">
        <div className="mb-8 flex items-center gap-3">
          <img src="/techsur-peaks-logo.png" alt="" className="h-12 w-auto" />
          <span className="text-2xl font-bold tracking-tight">
            TechSur <span className="text-cyan-300">Peaks</span>
          </span>
        </div>
        <h1 className="text-2xl font-semibold">
          {verifying
            ? "Verify your email"
            : onboarding
              ? "Create your explorer profile"
              : signup
                ? "Create your account"
                : "Welcome back"}
        </h1>
        <p className="mt-2 text-sm text-slate-400">
          {verifying
            ? `Enter the code sent to ${email}.`
            : onboarding
              ? "Tell us what to call you on your journey."
              : "Sign in to reach your summit."}
        </p>
        <form onSubmit={submit} className="mt-6 space-y-4">
          {!verifying && (signup || onboarding) && (
            <div className="grid grid-cols-2 gap-3">
              <label className="text-sm">
                First name
                <input
                  required
                  maxLength={100}
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                />
              </label>
              <label className="text-sm">
                Last name
                <input
                  required
                  maxLength={100}
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                />
              </label>
            </div>
          )}
          {!verifying && (signup || onboarding) && (
            <>
              <div>
                <label htmlFor="signup-photo" className="block text-sm">
                  Profile photo{" "}
                  <span className="text-slate-500">(optional)</span>
                </label>
                <input
                  id="signup-photo"
                  type="file"
                  accept="image/jpeg,image/png"
                  className="mt-2 block w-full text-sm text-slate-400 file:mr-3 file:rounded-lg file:border-0 file:bg-slate-800 file:px-3 file:py-2 file:text-slate-100"
                  onChange={(event) => {
                    const file = event.currentTarget.files?.[0] ?? null
                    if (
                      file &&
                      (!["image/jpeg", "image/png"].includes(file.type) ||
                        file.size > 5 * 1024 * 1024)
                    ) {
                      setPhoto(null)
                      event.currentTarget.value = ""
                      setError("Choose a JPEG or PNG under 5 MB.")
                      return
                    }
                    setPhoto(file)
                    setError("")
                  }}
                />
                <p className="mt-1 text-xs text-slate-500">
                  JPEG or PNG, up to 5 MB.
                </p>
                {photo && (
                  <p className="mt-1 text-xs text-slate-300">
                    Selected: {photo.name}{" "}
                    <button
                      type="button"
                      className="ml-2 text-cyan-300 hover:underline"
                      onClick={() => {
                        setPhoto(null)
                        const input = document.getElementById(
                          "signup-photo",
                        ) as HTMLInputElement | null
                        if (input) input.value = ""
                      }}
                    >
                      Remove
                    </button>
                  </p>
                )}
              </div>
              <label className="block text-sm">
                Job title <span className="text-slate-500">(optional)</span>
                <input
                  maxLength={150}
                  value={jobTitle}
                  onChange={(e) => setJobTitle(e.target.value)}
                  className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                />
              </label>
              <div className="grid grid-cols-2 gap-3">
                <label className="text-sm">
                  City <span className="text-slate-500">(optional)</span>
                  <input
                    maxLength={145}
                    value={city}
                    onChange={(e) => setCity(e.target.value)}
                    className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                  />
                </label>
                <label className="text-sm">
                  State <span className="text-slate-500">(optional)</span>
                  <select
                    value={state}
                    onChange={(e) => setState(e.target.value)}
                    className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                  >
                    <option value="">Select state</option>
                    {states.map((code) => (
                      <option key={code} value={code}>
                        {code}
                      </option>
                    ))}
                  </select>
                </label>
              </div>
              <label className="block text-sm">
                Bio <span className="text-slate-500">(optional)</span>
                <textarea
                  maxLength={2000}
                  rows={3}
                  value={bio}
                  onChange={(e) => setBio(e.target.value)}
                  className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                />
              </label>
            </>
          )}
          {verifying && (
            <label className="block text-sm">
              Verification code
              <input
                required
                autoComplete="one-time-code"
                inputMode="numeric"
                value={code}
                onChange={(e) => setCode(e.target.value)}
                className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
              />
            </label>
          )}
          {!verifying && !onboarding && (
            <>
              <label className="block text-sm">
                Email
                <input
                  type="email"
                  required
                  autoComplete="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                />
              </label>
              <label className="block text-sm">
                Password
                <input
                  type="password"
                  required
                  autoComplete={signup ? "new-password" : "current-password"}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="mt-2 w-full rounded-lg border border-slate-700 bg-slate-950 p-3"
                />
              </label>
            </>
          )}
          {error && (
            <p role="alert" className="text-sm text-rose-300">
              {error}
            </p>
          )}
          {message && (
            <p role="status" className="text-sm text-cyan-300">
              {message}
            </p>
          )}
          <button
            disabled={busy}
            className="w-full rounded-lg bg-cyan-400 p-3 font-semibold text-slate-950 disabled:opacity-50"
          >
            {busy
              ? "Please wait..."
              : verifying
                ? "Verify email"
                : onboarding
                  ? "Continue"
                  : signup
                    ? "Create account"
                    : "Sign in"}
          </button>
        </form>
        {verifying && (
          <button
            type="button"
            disabled={busy}
            className="mt-5 block text-sm text-cyan-300 hover:underline disabled:opacity-50"
            onClick={() => void resendCode()}
          >
            Resend code
          </button>
        )}
        {verifying && (
          <button
            type="button"
            disabled={busy}
            className="mt-3 block text-sm text-cyan-300 hover:underline disabled:opacity-50"
            onClick={() => {
              setVerifying(false)
              setSignup(false)
              setCode("")
              setError("")
              setMessage("")
            }}
          >
            Back to sign in
          </button>
        )}
        {!signedIn && !verifying && (
          <button
            className="mt-5 text-sm text-cyan-300 hover:underline"
            onClick={() => {
              setSignup(!signup)
              setError("")
              setMessage("")
            }}
          >
            {signup
              ? "Already have an account? Sign in"
              : "Need an account? Sign up"}
          </button>
        )}
        {!signedIn && !verifying && !signup && (
          <button
            type="button"
            className="mt-3 block text-sm text-cyan-300 hover:underline"
            onClick={() => {
              if (!email.trim()) {
                setError("Enter your email address first.")
                return
              }
              setVerifying(true)
              setError("")
              void resendCode()
            }}
          >
            Verify your email
          </button>
        )}
        {signedIn && (
          <button
            className="mt-5 text-sm text-cyan-300 hover:underline"
            onClick={() => void signOut()}
          >
            Sign out
          </button>
        )}
      </section>
    </main>
  )
}
