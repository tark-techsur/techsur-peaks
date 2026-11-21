import { createAuthClient } from "@neon/neon-js/auth"
import { BetterAuthVanillaAdapter } from "@neon/neon-js/auth/vanilla/adapters"

export const authClient = createAuthClient(import.meta.env.VITE_NEON_AUTH_URL, { adapter: BetterAuthVanillaAdapter({ fetchOptions: { credentials: "include" } }) })

export const emailOtpClient = BetterAuthVanillaAdapter({ fetchOptions: { credentials: "include" } })(import.meta.env.VITE_NEON_AUTH_URL).getBetterAuthInstance().emailOtp

export async function authHeaders(): Promise<Record<string, string>> {
  const { data, error } = await authClient.getSession()
  if (error || !data?.session?.token) throw new Error("Your session has expired. Please sign in again.")
  return { Authorization: `Bearer ${data.session.token}` }
}
