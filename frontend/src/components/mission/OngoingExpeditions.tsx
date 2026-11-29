import { useState } from "react"
import { Users } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { api, type Expedition, type ExpeditionBoard } from "@/lib/api"

export function OngoingExpeditions({ board, explorerId, onChange, onOpenMission }: {
  board: ExpeditionBoard
  explorerId: number
  onChange: () => void
  onOpenMission: (missionId: number) => void
}) {
  const [joining, setJoining] = useState<Expedition | null>(null)
  const [showAll, setShowAll] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const ongoing = board.expeditions.filter((item) => item.status === "ACTIVE")

  async function join() {
    if (!joining) return
    setBusy(true)
    setError(null)
    try {
      await api.expeditionAction(joining.missionId, "join")
      setJoining(null)
      onChange()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not join this Expedition.")
    } finally {
      setBusy(false)
    }
  }

  function row(item: Expedition, compact = false) {
    const joined = item.participants.some((participant) => participant.explorerId === explorerId)
    const closed = item.participants.length >= 4 || item.participants.some((participant) => participant.confirmed)
    return (
      <div key={item.missionId} className={`flex items-center justify-between gap-2 border-b border-slate-800 last:border-0 ${compact ? "py-2" : "py-3"}`}>
        <div className="min-w-0 flex-1">
          <button type="button" className="text-left text-sm font-medium text-slate-100 hover:text-cyan-300 focus-visible:rounded focus-visible:outline-2 focus-visible:outline-cyan-400" onClick={() => { setShowAll(false); onOpenMission(item.missionId) }}>{item.title}</button>
          <p className="mt-1 text-xs text-slate-400">
            {item.participants.length} / 4 Explorers · {item.participants.map((participant) => participant.name).join(", ")}
          </p>
          {!compact && <p className="mt-1 text-xs text-slate-500">{item.milesReward} miles · {item.ticketsReward} tickets per Explorer</p>}
        </div>
        <div className="shrink-0">
          <Button size="sm" variant="outline" disabled={joined || closed || !board.eligible || busy} onClick={() => { setShowAll(false); setError(null); setJoining(item) }}>
            {joined ? "Joined" : closed ? "Unavailable" : "Join Expedition"}
          </Button>
        </div>
      </div>
    )
  }

  return <>
    <Card className="border-slate-800 bg-slate-900/70 text-slate-100 shadow-none" size="sm">
      <CardHeader>
        <div className="flex flex-wrap items-start justify-between gap-2">
          <div>
            <CardTitle className="flex items-center gap-2 text-base"><Users className="size-4 text-cyan-300" /> Ongoing Expeditions</CardTitle>
            <CardDescription className="mt-1">Missions underway across the platform.</CardDescription>
          </div>
          <Button variant="ghost" size="sm" onClick={onChange}>Refresh</Button>
        </div>
      </CardHeader>
      <CardContent>
        {ongoing.length === 0 ? <p className="text-sm text-slate-400">No Expeditions are underway yet.</p> : <div>{ongoing.slice(0, 5).map((item) => row(item, true))}</div>}
        {!board.eligible && ongoing.some((item) => !item.participants.some((participant) => participant.explorerId === explorerId)) && <p className="mt-3 text-xs text-slate-400">To join an Expedition, complete at least 1 Solo Mission</p>}
        {ongoing.length > 5 && <Button className="mt-3" variant="outline" size="sm" onClick={() => setShowAll(true)}>View all {ongoing.length} Expeditions</Button>}
      </CardContent>
    </Card>
    <Dialog open={showAll} onOpenChange={setShowAll}>
      <DialogContent className="dark max-h-[85vh] overflow-y-auto border-slate-700 bg-slate-900 text-slate-100">
        <DialogHeader><DialogTitle>Ongoing Expeditions</DialogTitle><DialogDescription>See Expeditions underway across the platform.</DialogDescription></DialogHeader>
        <div>{ongoing.map((item) => row(item))}</div>
        {!board.eligible && <p className="text-xs text-slate-400">To join an Expedition, complete at least 1 Solo Mission</p>}
      </DialogContent>
    </Dialog>
    <Dialog open={joining !== null} onOpenChange={(open) => { if (!open && !busy) { setJoining(null); setError(null) } }}>
      <DialogContent className="dark border-slate-700 bg-slate-900 text-slate-100">
        <DialogHeader><DialogTitle>Join this Expedition?</DialogTitle><DialogDescription>You’ll work with other Explorers and receive the listed reward when the team completes it.</DialogDescription></DialogHeader>
        {error && <p role="alert" className="text-sm text-rose-300">{error}</p>}
        <div className="flex justify-end gap-2"><Button variant="outline" disabled={busy} onClick={() => setJoining(null)}>Cancel</Button><Button disabled={busy} onClick={join}>{busy ? "Joining..." : "Join Expedition"}</Button></div>
      </DialogContent>
    </Dialog>
  </>
}
