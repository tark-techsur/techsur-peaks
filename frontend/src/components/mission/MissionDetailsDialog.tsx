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
import type { Mission } from "@/lib/api"
import { DifficultyBadge, MissionLabels } from "./MissionCard"

export function MissionDetailsDialog({
  id,
  onClose,
}: {
  id: number
  onClose: () => void
}) {
  const [mission, setMission] = useState<Mission | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [attempt, setAttempt] = useState(0)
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
          <DialogTitle>Mission details</DialogTitle>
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
                <span className="text-xs text-slate-400">{mission.status}</span>
              </div>
              <div>
                <h3 className="text-xl font-semibold">{mission.title}</h3>
                <p className="mt-2 whitespace-pre-wrap leading-6 text-slate-400">
                  {mission.description}
                </p>
              </div>
              <div className="flex gap-5 text-sm font-medium text-amber-300">
                <span>{mission.milesReward.toLocaleString()} miles</span>
                <span>{mission.ticketsReward.toLocaleString()} tickets</span>
              </div>
              <MissionLabels labels={mission.labels} />
              <div className="border-t border-slate-800 pt-3 text-xs text-slate-500">
                <p>
                  Created {new Date(mission.createdAt).toLocaleDateString()}
                </p>
                <p>
                  Updated {new Date(mission.updatedAt).toLocaleDateString()}
                </p>
              </div>
            </div>
          )
        )}
      </DialogContent>
    </Dialog>
  )
}
