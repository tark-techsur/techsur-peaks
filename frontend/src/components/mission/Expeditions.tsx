import { useState } from "react"
import { CircleCheck } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { api, type Expedition, type ExpeditionBoard } from "@/lib/api"

export function Expeditions({ board, explorerId, onChange }: { board: ExpeditionBoard; explorerId: number; onChange: () => void }) {
  const [busy, setBusy] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [comments, setComments] = useState<Record<number, string>>({})
  const [leaving, setLeaving] = useState<Expedition | null>(null)
  const [joining, setJoining] = useState<Expedition | null>(null)
  const [showOngoing, setShowOngoing] = useState(false)
  const ongoing = board.expeditions.filter((item) => item.status === "ACTIVE")
  const mine = ongoing.filter((item) => item.participants.some((p) => p.explorerId === explorerId))

  async function act(item: Expedition, action: "join" | "leave" | "confirm" | "complete") {
    setBusy(item.missionId)
    setError(null)
    try {
      await api.expeditionAction(item.missionId, action, comments[item.missionId])
      setLeaving(null)
      setJoining(null)
      onChange()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not update this Expedition.")
      setLeaving(null)
      setJoining(null)
      onChange()
    } finally { setBusy(null) }
  }

  return <>
    <Button variant="outline" className="w-full" onClick={() => setShowOngoing(true)}>Ongoing Expeditions · {ongoing.length}</Button>
    <section className="rounded-xl border border-slate-800 bg-slate-900/70 p-5" aria-labelledby="active-expeditions">
      <div className="flex items-center justify-between gap-2"><h2 id="active-expeditions" className="font-semibold">Active Expeditions</h2><Button variant="ghost" size="sm" onClick={onChange}>Refresh</Button></div>
      <p className="mt-1 text-sm text-slate-400">Your shared missions</p>
      {error && <p role="alert" className="mt-3 text-sm text-rose-300">{error}</p>}
      {mine.length === 0 ? <p className="mt-4 text-sm text-slate-400">No active Expeditions yet.</p> : <div className="mt-4 space-y-5">{mine.map((item) => {
        const me = item.participants.find((p) => p.explorerId === explorerId)!
        const confirmed = item.participants.filter((p) => p.confirmed).length
        const locked = confirmed > 0
        const ready = item.participants.length >= 2 && confirmed === item.participants.length
        return <div key={item.missionId} className="space-y-3 border-b border-slate-800 pb-4 last:border-0 last:pb-0">
          <p className="text-sm font-medium">{item.title}</p>
          <p className="text-xs text-slate-400">{item.participants.length} / 4 Explorers · {confirmed} / {item.participants.length} confirmed</p>
          <ul className="space-y-1 text-xs text-slate-300">{item.participants.map((p) => <li key={p.explorerId}><CircleCheck aria-label={p.confirmed ? "Confirmed" : "Not confirmed"} className={`mr-1 inline size-4 ${p.confirmed ? "text-emerald-400" : "text-slate-600"}`} />{p.name}{p.comment && <p className="ml-5 text-slate-400">{p.comment}</p>}</li>)}</ul>
          {!me.confirmed && <><label className="block text-xs text-slate-300">Completion comment<textarea maxLength={2000} value={comments[item.missionId] ?? ""} onChange={(event) => setComments((old) => ({ ...old, [item.missionId]: event.target.value }))} className="mt-1 w-full rounded border border-slate-700 bg-slate-950 p-2 text-sm" /></label><Button size="sm" disabled={busy !== null || item.participants.length < 2 || !comments[item.missionId]?.trim()} onClick={() => act(item, "confirm")}><CircleCheck className="text-emerald-400" /> Confirm completion</Button>{item.participants.length < 2 && <p className="text-xs text-slate-400">At least 2 Explorers are needed to confirm.</p>}</>}
          {ready && <Button size="sm" disabled={busy !== null} onClick={() => act(item, "complete")}>Complete Expedition</Button>}
          <Button variant="outline" size="sm" disabled={busy !== null || locked} onClick={() => setLeaving(item)}>Leave Expedition</Button>
          {locked && <p className="text-xs text-slate-400">Membership is locked after a participant confirms.</p>}
        </div>
      })}</div>}
    </section>
    <Dialog open={leaving !== null} onOpenChange={(open) => { if (!open) setLeaving(null) }}><DialogContent className="dark border-slate-700 bg-slate-900 text-slate-100"><DialogHeader><DialogTitle>Leave this Expedition?</DialogTitle><DialogDescription>You can rejoin while there is space and confirmations have not started.</DialogDescription></DialogHeader><div className="flex justify-end gap-2"><Button variant="outline" onClick={() => setLeaving(null)}>Cancel</Button><Button disabled={busy !== null} onClick={() => leaving && act(leaving, "leave")}>Leave Expedition</Button></div></DialogContent></Dialog>
    <Dialog open={joining !== null} onOpenChange={(open) => { if (!open) setJoining(null) }}><DialogContent className="dark border-slate-700 bg-slate-900 text-slate-100"><DialogHeader><DialogTitle>Join this Expedition?</DialogTitle><DialogDescription>You’ll work with other Explorers and receive the listed reward when the team completes it.</DialogDescription></DialogHeader><div className="flex justify-end gap-2"><Button variant="outline" onClick={() => setJoining(null)}>Cancel</Button><Button disabled={busy !== null} onClick={() => joining && act(joining, "join")}>Join Expedition</Button></div></DialogContent></Dialog>
    <Dialog open={showOngoing} onOpenChange={setShowOngoing}><DialogContent className="dark max-h-[85vh] overflow-y-auto border-slate-700 bg-slate-900 text-slate-100"><DialogHeader><DialogTitle>Ongoing Expeditions</DialogTitle><DialogDescription>See Expeditions underway across the platform.</DialogDescription></DialogHeader>{ongoing.length === 0 ? <p className="text-sm text-slate-400">No Expeditions are underway yet.</p> : <div className="space-y-3">{ongoing.map((item) => { const joined = item.participants.some((p) => p.explorerId === explorerId); const closed = item.participants.length >= 4 || item.participants.some((p) => p.confirmed); return <div key={item.missionId} className="rounded-lg border border-slate-700 p-3"><p className="font-medium">{item.title}</p><p className="mt-1 text-sm text-slate-400">{item.participants.length} / 4 Explorers · {item.participants.map((p) => p.name).join(", ")}</p><p className="mt-1 text-xs text-slate-400">{item.milesReward} miles · {item.ticketsReward} tickets per Explorer</p><Button className="mt-3" size="sm" disabled={joined || closed || !board.eligible || busy !== null} onClick={() => { setShowOngoing(false); setJoining(item) }}>{joined ? "Joined" : closed ? "Unavailable" : "Join Expedition"}</Button>{!board.eligible && !joined && <p className="mt-2 text-xs text-slate-400">To join an Expedition, complete at least 1 Solo Mission</p>}</div> })}</div>}</DialogContent></Dialog>
  </>
}
