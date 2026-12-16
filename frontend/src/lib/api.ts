import { authHeaders } from "./auth"

export type Mission = {
  id: number
  title: string
  description: string
  difficulty: string
  missionType: "Solo" | "Expedition"
  milesReward: number
  ticketsReward: number
  status: string
  labels: string[]
  createdAt: string
  updatedAt: string
}
export type Label = { id: number; name: string }
export type MarketplaceItem = { id: number; name: string; description: string; ticketPrice: number; imageUrl: string | null; owned: boolean }
export type MarketplacePurchase = { id: number; itemId: number; itemName: string; description: string; imageUrl: string | null; ticketsPaid: number; purchasedAt: string }
export type Marketplace = { ticketsBalance: number; items: MarketplaceItem[]; purchases: MarketplacePurchase[] }
export type MarketplacePurchaseResult = { purchase: MarketplacePurchase; ticketsBalance: number }
export type Expedition = {
  missionId: number
  title: string
  milesReward: number
  ticketsReward: number
  assignmentId: number | null
  status: "ACTIVE" | "APPROVED" | null
  participants: { explorerId: number; name: string; confirmed: boolean; comment: string | null }[]
}
export type ExpeditionBoard = { eligible: boolean; expeditions: Expedition[] }
export type Journey = {
  labelId: number
  label: string
  completedMissions: number
  missionGoal: number
  progressPercentage: number
  mastery: "Unranked" | "Bronze" | "Silver" | "Gold" | "Platinum"
}
export type FeaturedMastery = {
  explorerId: number
  labelId: number
  label: string
  mastery: Exclude<Journey["mastery"], "Unranked">
}
export type MissionFilters = {
  search?: string
  difficulty?: string
  labels?: string[]
}
export type Explorer = {
  id: number
  firstName: string
  lastName: string
  jobTitle: string | null
  location: string | null
  profileImageUrl: string | null
  bio: string | null
  totalMiles: number
  rank: string
  ticketsBalance: number
  labels: string[]
  createdAt: string
  updatedAt: string
}
export type ExplorerProgress = {
  explorerId: number
  level: number
  rank: string
  totalMiles: number
  currentLevelMiles: number
  nextLevelMiles: number | null
  progressPercentage: number
}
export type MissionAssignment = {
  id: number
  explorerId: number
  status: string
  acceptedAt: string
  approvedAt: string | null
  mission: Pick<
    Mission,
    "id" | "title" | "difficulty" | "missionType" | "milesReward" | "ticketsReward"
  >
}

async function get<T>(path: string, signal?: AbortSignal): Promise<T> {
  let response: Response
  try {
    response = await fetch(`/api${path}`, {
      signal,
      headers: { Accept: "application/json", ...await authHeaders() },
    })
  } catch (error) {
    if (signal?.aborted) throw error
    throw new Error(
      "Could not reach the server. Check that the backend is running.",
    )
  }
  if (!response.ok)
    throw new Error(`Request failed (${response.status}). Please try again.`)
  return response.json() as Promise<T>
}

export const api = {
  me: (signal?: AbortSignal) => get<Explorer>("/me", signal),
  marketplace: (signal?: AbortSignal) => get<Marketplace>("/marketplace", signal),
  purchaseItem: async (itemId: number, expectedPrice: number) => {
    const response = await fetch(`/api/marketplace/items/${itemId}/purchase`, {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json", ...await authHeaders() },
      body: JSON.stringify({ expectedPrice }),
    })
    if (!response.ok) {
      if (response.status === 409) throw new Error("Your balance or the item price has changed. Please refresh the Marketplace and try again.")
      if (response.status === 404) throw new Error("This item is no longer available.")
      throw new Error("Could not complete your purchase. Please try again.")
    }
    return response.json() as Promise<MarketplacePurchaseResult>
  },
  expeditions: (signal?: AbortSignal) => get<ExpeditionBoard>("/expeditions", signal),
  expeditionAction: async (missionId: number, action: "join" | "leave" | "confirm" | "complete", comment?: string) => {
    const response = await fetch(`/api/expeditions/${missionId}/${action}`, {
      method: "POST",
      headers: { ...await authHeaders(), ...(action === "confirm" ? { "Content-Type": "application/json" } : {}) },
      body: action === "confirm" ? JSON.stringify({ comment }) : undefined,
    })
    if (!response.ok) throw new Error(response.status === 403 ? "Complete at least 1 Solo Mission before joining an Expedition." : response.status === 409 ? "This Expedition has changed. Please refresh and try again." : "Could not update this Expedition. Please try again.")
  },
  journeys: (signal?: AbortSignal) => get<Journey[]>("/me/journeys", signal),
  featuredMasteries: (signal?: AbortSignal) => get<FeaturedMastery[]>("/journey-masteries", signal),
  saveFeaturedMasteries: async (labelIds: number[]) => {
    const response = await fetch("/api/journey-masteries/me", {
      method: "PUT",
      headers: { "Content-Type": "application/json", ...await authHeaders() },
      body: JSON.stringify({ labelIds }),
    })
    if (!response.ok) throw new Error(response.status === 400 ? "Choose up to three Journeys with Bronze mastery or higher." : "Could not save your Journey masteries. Please try again.")
  },
  uploadPhoto: async (file: File) => {
    const data = new FormData()
    data.append("file", file)
    const response = await fetch("/api/me/photo", { method: "POST", headers: await authHeaders(), body: data })
    if (response.status === 503) throw new Error("Photo storage is not configured yet.")
    if (response.status === 400 || response.status === 413) throw new Error("Choose a valid JPEG or PNG under 5 MB and 4096 pixels.")
    if (!response.ok) throw new Error("Could not upload your photo. Please try again.")
  },
  photo: async (id: number, signal: AbortSignal) => {
    const response = await fetch(`/api/explorers/${id}/photo`, { headers: await authHeaders(), signal })
    if (!response.ok) throw new Error("Could not load photo")
    return response.blob()
  },
  onboard: async (profile: { firstName: string; lastName: string; jobTitle: string; location: string; bio: string }) => {
    const response = await fetch("/api/me", { method: "POST", headers: { "Content-Type": "application/json", ...await authHeaders() }, body: JSON.stringify(profile) })
    if (!response.ok) throw new Error("Could not create your profile. Please try again.")
    return response.json() as Promise<Explorer>
  },
  missions: (filters: MissionFilters = {}, signal?: AbortSignal) => {
    const query = new URLSearchParams()
    if (filters.search?.trim()) query.set("search", filters.search.trim())
    if (filters.difficulty) query.set("difficulty", filters.difficulty)
    filters.labels?.forEach((label) => query.append("label", label))
    const suffix = query.toString()
    return get<Mission[]>(`/missions${suffix ? `?${suffix}` : ""}`, signal)
  },
  mission: (id: number, signal?: AbortSignal) =>
    get<Mission>(`/missions/${id}`, signal),
  labels: (signal?: AbortSignal) => get<Label[]>("/labels", signal),
  explorer: (id: number, signal?: AbortSignal) =>
    get<Explorer>(`/explorers/${id}`, signal),
  progress: (id: number, signal?: AbortSignal) =>
    get<ExplorerProgress>(`/explorers/${id}/progress`, signal),
  explorers: (signal?: AbortSignal) => get<Explorer[]>("/explorers", signal),
  activeAssignments: (id: number, signal?: AbortSignal) =>
    get<MissionAssignment[]>(
      `/explorers/${id}/get-assignments?status=ACTIVE`,
      signal,
    ),
  completedAssignments: (id: number, signal?: AbortSignal) =>
    get<MissionAssignment[]>(`/explorers/${id}/get-assignments?status=APPROVED`, signal),
  completeAssignment: async (assignmentId: number) => {
    const response = await fetch(`/api/assignments/${assignmentId}/complete`, {
      method: "POST", headers: { Accept: "application/json", ...await authHeaders() },
    })
    if (!response.ok) throw new Error(response.status === 409
      ? "Only active missions can be completed."
      : `Could not complete the mission (${response.status}). Please try again.`)
    return response.json() as Promise<MissionAssignment>
  },
  resetAssignment: async (explorerId: number, assignmentId: number) => {
    let response: Response
    try {
      response = await fetch(
        `/api/explorers/${explorerId}/reset-assignment/${assignmentId}`,
        { method: "DELETE", headers: await authHeaders() },
      )
    } catch {
      throw new Error("Could not reach the server. Please try again.")
    }
    if (!response.ok) {
      throw new Error(
        response.status === 409
          ? "Only active assignments can be reset."
          : `Could not reset the mission (${response.status}). Please try again.`,
      )
    }
  },
  acceptMission: async (missionId: number) => {
    let response: Response
    try {
      response = await fetch(`/api/missions/${missionId}/assign-mission`, {
        method: "POST",
        headers: {
          Accept: "application/json",
          ...await authHeaders(),
        },
      })
    } catch {
      throw new Error("Could not reach the server. Please try again.")
    }
    if (response.status === 409) {
      throw new Error("This mission is no longer available for acceptance.")
    }
    if (!response.ok) {
      throw new Error(
        `Could not accept this mission (${response.status}). Please try again.`,
      )
    }
    return response.json() as Promise<MissionAssignment>
  },
}
