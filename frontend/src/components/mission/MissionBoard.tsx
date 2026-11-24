import { useEffect, useState } from "react"
import { Button } from "@/components/ui/button"
import { api } from "@/lib/api"
import type { ExpeditionBoard, Label, Mission } from "@/lib/api"
import { LabelFilter } from "./LabelFilter"
import { MissionCard } from "./MissionCard"
import { MissionFilters } from "./MissionFilters"

export function MissionBoard({
  onOpenMission,
  onMissionAccepted,
  assignedMissionIds,
  expeditionBoard,
  explorerId,
  onExpeditionChanged,
}: {
  onOpenMission: (id: number) => void
  onMissionAccepted: (id: number) => void
  assignedMissionIds: number[]
  expeditionBoard: ExpeditionBoard | null
  explorerId: number
  onExpeditionChanged: () => void
}) {
  const [search, setSearch] = useState("")
  const [debouncedSearch, setDebouncedSearch] = useState("")
  const [difficulty, setDifficulty] = useState("")
  const [selectedLabels, setSelectedLabels] = useState<string[]>([])
  const [selectedTypes, setSelectedTypes] = useState<Mission["missionType"][]>([])
  const [missions, setMissions] = useState<Mission[]>([])
  const [labels, setLabels] = useState<Label[]>([])
  const [loading, setLoading] = useState(true)
  const [labelsLoading, setLabelsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [labelsError, setLabelsError] = useState<string | null>(null)
  const [attempt, setAttempt] = useState(0)
  const [labelsAttempt, setLabelsAttempt] = useState(0)

  useEffect(() => {
    const timer = window.setTimeout(() => setDebouncedSearch(search), 300)
    return () => window.clearTimeout(timer)
  }, [search])

  useEffect(() => {
    const controller = new AbortController()
    setLoading(true)
    setError(null)
    api
      .missions(
        { search: debouncedSearch, difficulty, labels: selectedLabels },
        controller.signal,
      )
      .then(setMissions)
      .catch((error) => {
        if (!controller.signal.aborted)
          setError(
            error instanceof Error ? error.message : "Could not load missions.",
          )
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [debouncedSearch, difficulty, selectedLabels, attempt])

  useEffect(() => {
    const controller = new AbortController()
    setLabelsLoading(true)
    setLabelsError(null)
    api
      .labels(controller.signal)
      .then(setLabels)
      .catch((error) => {
        if (!controller.signal.aborted)
          setLabelsError(
            error instanceof Error ? error.message : "Please try again.",
          )
      })
      .finally(() => {
        if (!controller.signal.aborted) setLabelsLoading(false)
      })
    return () => controller.abort()
  }, [labelsAttempt])

  const visibleMissions = selectedTypes.length
    ? missions.filter((mission) => selectedTypes.includes(mission.missionType))
    : missions
  const hasFilters = Boolean(search || difficulty || selectedLabels.length || selectedTypes.length)
  const clear = () => {
    setSearch("")
    setDebouncedSearch("")
    setDifficulty("")
    setSelectedLabels([])
    setSelectedTypes([])
  }
  return (
    <section aria-labelledby="board-heading">
      <div className="mb-5 flex items-end justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-cyan-400">
            Find your next challenge
          </p>
          <h2 id="board-heading" className="mt-1 text-xl font-semibold">
            Mission Board
          </h2>
        </div>
      </div>
      <div className="mb-6 space-y-5 rounded-xl border border-slate-800 bg-slate-900/50 p-4 sm:p-5">
        <MissionFilters
          search={search}
          difficulty={difficulty}
          onSearchChange={setSearch}
          onDifficultyChange={setDifficulty}
          onClear={clear}
          hasFilters={hasFilters}
        />
        <fieldset className="space-y-2">
          <legend className="mb-2 text-xs font-medium text-slate-300">
            Filter by mission type
          </legend>
          <div className="flex flex-wrap gap-2">
            {(["Solo", "Expedition"] as const).map((type) => (
              <button
                type="button"
                key={type}
                aria-pressed={selectedTypes.includes(type)}
                onClick={() => setSelectedTypes((current) =>
                  current.includes(type)
                    ? current.filter((item) => item !== type)
                    : [...current, type],
                )}
                className={`rounded-full border px-3 py-1 text-xs transition-colors focus-visible:outline-2 focus-visible:outline-cyan-400 ${selectedTypes.includes(type) ? "border-cyan-400 bg-cyan-400/15 text-cyan-200" : "border-slate-700 text-slate-400 hover:border-slate-500 hover:text-slate-100"}`}
              >
                {type}
              </button>
            ))}
          </div>
        </fieldset>
        <LabelFilter
          labels={labels}
          selected={selectedLabels}
          onToggle={(name) =>
            setSelectedLabels((current) =>
              current.includes(name)
                ? current.filter((item) => item !== name)
                : [...current, name],
            )
          }
          loading={labelsLoading}
          error={labelsError}
          onRetry={() => setLabelsAttempt((value) => value + 1)}
        />
      </div>
      {loading || search !== debouncedSearch ? (
        <div role="status" className="grid gap-4 sm:grid-cols-2">
          <span className="sr-only">Loading missions</span>
          {[0, 1, 2, 3].map((i) => (
            <div
              key={i}
              className="space-y-4 rounded-xl border border-slate-800 bg-slate-900/70 p-6"
            >
              <div className="h-10 w-10 animate-pulse rounded-xl bg-slate-800" />
              <div className="h-5 w-3/4 animate-pulse rounded bg-slate-800" />
              <div className="h-12 animate-pulse rounded bg-slate-800" />
              <div className="h-5 w-1/2 animate-pulse rounded bg-slate-800" />
            </div>
          ))}
        </div>
      ) : error ? (
        <div
          role="alert"
          className="space-y-3 rounded-xl border border-rose-900/50 bg-rose-950/20 p-5 text-sm text-rose-300"
        >
          <p>Could not load missions. {error}</p>
          <Button
            variant="outline"
            size="sm"
            onClick={() => setAttempt((value) => value + 1)}
          >
            Try again
          </Button>
        </div>
      ) : visibleMissions.length === 0 ? (
        <div className="rounded-xl border border-dashed border-slate-700 p-8 text-center">
          <p className="font-medium text-slate-200">
            {hasFilters
              ? "No missions match these filters."
              : "No missions are available right now."}
          </p>
          <p className="mt-2 text-sm text-slate-400">
            {hasFilters
              ? "Try another search or clear your filters."
              : "Check back later for new missions."}
          </p>
          {hasFilters && (
            <Button variant="outline" className="mt-4" onClick={clear}>
              Clear filters
            </Button>
          )}
        </div>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2">
          {visibleMissions.map((mission) => (
            <MissionCard
              key={mission.id}
              mission={mission}
              onOpen={onOpenMission}
              onAccepted={onMissionAccepted}
              isAssigned={assignedMissionIds.includes(mission.id)}
              expedition={expeditionBoard?.expeditions.find((item) => item.missionId === mission.id)}
              expeditionEligible={expeditionBoard?.eligible ?? false}
              expeditionLoaded={expeditionBoard !== null}
              explorerId={explorerId}
              onExpeditionChanged={onExpeditionChanged}
            />
          ))}
        </div>
      )}
    </section>
  )
}
