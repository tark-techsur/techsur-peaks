import { ArrowRight, User, Users, Ticket, Footprints } from "lucide-react"
import { useState } from "react"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import type { Expedition, Mission } from "@/lib/api"
import { api } from "@/lib/api"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"

const difficultyColors: Record<string, string> = {
  Beginner: "border-emerald-400/30 bg-emerald-400/10 text-emerald-300",
  Intermediate: "border-amber-400/30 bg-amber-400/10 text-amber-300",
  Advanced: "border-rose-400/30 bg-rose-400/10 text-rose-300",
}

export function DifficultyBadge({ difficulty }: { difficulty: string }) {
  return (
    <Badge
      variant="outline"
      className={
        difficultyColors[difficulty] ?? "border-slate-700 text-slate-300"
      }
    >
      {difficulty}
    </Badge>
  )
}

export function MissionLabels({ labels }: { labels: string[] }) {
  return (
    <div className="flex flex-wrap gap-1.5">
      {labels.map((label) => (
        <Badge
          key={label}
          variant="outline"
          className="border-slate-700 text-slate-300"
        >
          {label}
        </Badge>
      ))}
    </div>
  )
}

export function MissionCard({
  mission,
  onOpen,
  onAccepted,
  isAssigned,
  expedition,
  expeditionEligible,
  expeditionLoaded,
  explorerId,
  onExpeditionChanged,
}: {
  mission: Mission
  onOpen: (id: number) => void
  onAccepted: (id: number) => void
  isAssigned: boolean
  expedition?: Expedition
  expeditionEligible: boolean
  expeditionLoaded: boolean
  explorerId: number
  onExpeditionChanged: () => void
}) {
  const [accepting, setAccepting] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [confirmJoin, setConfirmJoin] = useState(false)
  const joined = expedition?.participants.some((p) => p.explorerId === explorerId) ?? false
  const closed = expedition?.status === "APPROVED" || (expedition?.participants.length ?? 0) >= 4 || (expedition?.participants.some((p) => p.confirmed) ?? false)

  async function acceptMission() {
    setAccepting(true)
    setError(null)
    try {
      await api.acceptMission(mission.id)
      onAccepted(mission.id)
    } catch (error) {
      setError(
        error instanceof Error
          ? error.message
          : "Could not accept this mission.",
      )
    } finally {
      setAccepting(false)
    }
  }

  async function joinExpedition() {
    setAccepting(true)
    setError(null)
    try {
      await api.expeditionAction(mission.id, "join")
      setConfirmJoin(false)
      onExpeditionChanged()
    } catch (error) {
      setError(error instanceof Error ? error.message : "Could not join Expedition.")
      setConfirmJoin(false)
      onExpeditionChanged()
    } finally { setAccepting(false) }
  }

  return (
    <Card className="flex h-full flex-col border-slate-800 bg-slate-900/70 text-slate-100 shadow-none transition-colors hover:border-slate-600">
      <CardHeader>
        <div className="flex items-start justify-between gap-3">
          <div className="grid size-10 place-items-center rounded-xl bg-cyan-400/10 text-cyan-300">
            {mission.missionType === "Expedition" ? <Users className="size-5" /> : <User className="size-5" />}
          </div>
          <div className="flex items-center gap-2"><span className="text-xs text-slate-300">{mission.missionType === "Expedition" ? "Expedition" : "Solo"}</span><DifficultyBadge difficulty={mission.difficulty} /></div>
        </div>
        <CardTitle className="mt-3 text-base leading-snug">
          <button
            type="button"
            className="text-left hover:text-cyan-300 focus-visible:rounded focus-visible:outline-2 focus-visible:outline-cyan-400"
            onClick={() => onOpen(mission.id)}
          >
            {mission.title}
          </button>
        </CardTitle>
        <CardDescription className="line-clamp-2 min-h-10 text-slate-400">
          {mission.description}
        </CardDescription>
      </CardHeader>
      <CardContent className="mt-auto space-y-5">
        <div className="flex items-start justify-between gap-2">
          <MissionLabels labels={mission.labels} />
          <Button
            variant="ghost"
            size="sm"
            className="shrink-0 text-cyan-300"
            onClick={() => onOpen(mission.id)}
          >
            Details <ArrowRight />
          </Button>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-800 pt-4">
          <div className="flex flex-wrap gap-3 text-xs font-medium text-amber-300">
            <span className="flex items-center gap-1">
              <Footprints className="size-3.5" />
              {mission.milesReward.toLocaleString()} miles
            </span>
            <span className="flex items-center gap-1">
              <Ticket className="size-3.5" />
              {mission.ticketsReward.toLocaleString()} tickets
            </span>
          </div>
          <Button
            size="sm"
            className="bg-cyan-400 text-slate-950 hover:bg-cyan-300"
            disabled={accepting || (mission.missionType === "Expedition" ? !expeditionLoaded || !expeditionEligible || joined || closed : isAssigned)}
            onClick={() => mission.missionType === "Expedition" ? setConfirmJoin(true) : void acceptMission()}
          >
            {mission.missionType === "Expedition" ? joined ? "Joined" : closed ? "Unavailable" : "Join Expedition" : accepting
              ? "Accepting..."
              : isAssigned
                ? "Accepted"
                : "Accept Mission"}
          </Button>
        </div>
        {mission.missionType === "Expedition" && expeditionLoaded && !expeditionEligible && <p className="text-xs text-slate-400">To join an Expedition, complete at least 1 Solo Mission</p>}
        {mission.missionType === "Expedition" && expedition && <p className="text-xs text-slate-400">{expedition.participants.length} / 4 Explorers · Rewards per Explorer</p>}
        {error && (
          <p role="alert" className="text-sm text-rose-300">
            {error}
          </p>
        )}
      </CardContent>
      <Dialog open={confirmJoin} onOpenChange={setConfirmJoin}>
        <DialogContent className="dark border-slate-700 bg-slate-900 text-slate-100">
          <DialogHeader><DialogTitle>Join this Expedition?</DialogTitle><DialogDescription>You’ll work with other Explorers and receive the listed reward when the team completes it.</DialogDescription></DialogHeader>
          <div className="flex justify-end gap-2"><Button variant="outline" onClick={() => setConfirmJoin(false)}>Cancel</Button><Button disabled={accepting} onClick={joinExpedition}>{accepting ? "Joining..." : "Join Expedition"}</Button></div>
        </DialogContent>
      </Dialog>
    </Card>
  )
}
