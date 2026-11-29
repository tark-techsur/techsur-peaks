import { useEffect, useState } from "react"
import { Button } from "@/components/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog"
import { api } from "@/lib/api"
import type { Expedition, Mission, MissionAssignment } from "@/lib/api"
import { DifficultyBadge, MissionLabels } from "./MissionCard"
import { Footprints, Ticket, User, Users } from "lucide-react"

export function MissionDetailsDialog({
  id,
  onClose,
  activeAssignment,
  expedition,
  completing,
  onComplete,
}: {
  id: number
  onClose: () => void
  activeAssignment?: MissionAssignment
  expedition?: Expedition
  completing: boolean
  onComplete: (assignment: MissionAssignment) => Promise<string | null>
}) {
  const [mission, setMission] = useState<Mission | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [attempt, setAttempt] = useState(0)
  const [completionError, setCompletionError] = useState<string | null>(null)
  useEffect(() => {
    const controller = new AbortController()
    setLoading(true)
    setError(null)
    setMission(null)
    api
      .mission(id, controller.signal)
      .then(setMission)
      .catch((error) => {
        if (!controller.signal.aborted)
          setError(
            error instanceof Error
              ? error.message
              : "Could not load mission details.",
          )
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [id, attempt])
  return (
    <Dialog
      open
      onOpenChange={(open) => {
        if (!open) onClose()
      }}
    >
      <DialogContent className="dark max-h-[90vh] overflow-y-auto border border-slate-700 bg-slate-900 text-slate-100 sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Mission Details</DialogTitle>
          <DialogDescription>
            Explore the mission and its rewards.
          </DialogDescription>
        </DialogHeader>
        {loading ? (
          <div role="status" className="space-y-3 py-4">
            <span className="sr-only">Loading mission details</span>
            <div className="h-6 w-2/3 animate-pulse rounded bg-slate-800" />
            <div className="h-16 animate-pulse rounded bg-slate-800" />
          </div>
        ) : error ? (
          <div role="alert" className="space-y-3 text-rose-300">
            <p>{error}</p>
            <Button
              variant="outline"
              size="sm"
              onClick={() => setAttempt((value) => value + 1)}
            >
              Try again
            </Button>
          </div>
        ) : (
          mission && (
            <div className="space-y-5 pt-2">
              <div className="flex gap-2">
                <DifficultyBadge difficulty={mission.difficulty} />
                <span className="flex items-center gap-1 text-xs text-slate-300">
                  {mission.missionType === "Expedition" ? <><Users className="size-4" /> Expedition</> : <><User className="size-4" /> Solo</>}
                </span>
              </div>
              <div>
                <h3 className="text-xl font-semibold">{mission.title}</h3>
                <p className="mt-2 whitespace-pre-wrap leading-6 text-slate-400">
                  {mission.description}
                </p>
              </div>
              <div className="flex gap-5 text-sm font-medium text-amber-300">
                <span className="flex items-center gap-1">
                  <Footprints className="size-3.5" />
                  {mission.milesReward.toLocaleString()} miles
                </span>
                <span className="flex items-center gap-1">
                  <Ticket className="size-3.5" />
                  {mission.ticketsReward.toLocaleString()} tickets
                </span>
              </div>
              <MissionLabels labels={mission.labels} />
              {mission.missionType === "Expedition" && expedition && (
                <div>
                  <h4 className="text-sm font-medium text-slate-200">Explorers ({expedition.participants.length} / 4)</h4>
                  {expedition.participants.length === 0 ? <p className="mt-2 text-sm text-slate-400">No Explorers have joined yet.</p> : (
                    <ul className="mt-2 space-y-1 text-sm text-slate-400">
                      {expedition.participants.map((participant) => <li key={participant.explorerId}>{participant.name}</li>)}
                    </ul>
                  )}
                </div>
              )}
              <div className="flex items-center justify-between gap-4 border-t border-slate-800 pt-3">
                <div className="text-xs text-slate-500">
                  <p>
                    Created {new Date(mission.createdAt).toLocaleDateString()}
                  </p>
                  <p>
                    Updated {new Date(mission.updatedAt).toLocaleDateString()}
                  </p>
                </div>
                {mission.missionType === "Expedition" ? <p className="text-xs text-slate-400">Manage your Expedition from Active Expeditions.</p> : <Button
                  size="sm"
                  disabled={!activeAssignment || completing}
                  onClick={async () => {
                    if (!activeAssignment) return
                    setCompletionError(null)
                    const error = await onComplete(activeAssignment)
                    if (error) setCompletionError(error)
                    else onClose()
                  }}
                >
                  {completing ? "Completing..." : "Complete"}
                </Button>}
              </div>
              {completionError && (
                <p role="alert" className="text-sm text-rose-300">
                  {completionError}
                </p>
              )}
            </div>
          )
        )}
      </DialogContent>
    </Dialog>
  )
}
