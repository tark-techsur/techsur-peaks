export type Mission = {
  id: number
  title: string
  description: string
  difficulty: string
  milesReward: number
  ticketsReward: number
  status: string
  labels: string[]
  createdAt: string
  updatedAt: string
}
export type Label = { id: number; name: string }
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
  mission: Pick<
    Mission,
    "id" | "title" | "difficulty" | "milesReward" | "ticketsReward"
  >
}

async function get<T>(path: string, signal?: AbortSignal): Promise<T> {
  let response: Response
  try {
    response = await fetch(`/api${path}`, {
      signal,
      headers: { Accept: "application/json" },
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
  resetAssignment: async (explorerId: number, assignmentId: number) => {
    let response: Response
    try {
      response = await fetch(
        `/api/explorers/${explorerId}/reset-assignment/${assignmentId}`,
        { method: "DELETE" },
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
  acceptMission: async (missionId: number, explorerId: number) => {
    let response: Response
    try {
      response = await fetch(`/api/missions/${missionId}/assign-mission`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Accept: "application/json",
        },
        body: JSON.stringify({ explorerId }),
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

const configuredExplorerId = Number(import.meta.env.VITE_EXPLORER_ID ?? 1)
export const explorerId =
  Number.isSafeInteger(configuredExplorerId) && configuredExplorerId > 0
    ? configuredExplorerId
    : 1
