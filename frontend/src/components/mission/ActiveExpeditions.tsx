import { useState } from "react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { api, type Expedition, type ExpeditionBoard } from "@/lib/api"

export function ActiveExpeditions({ board, explorerId, onView, onChange }: {
  board: ExpeditionBoard
  explorerId: number
  onView: () => void
  onChange: () => void
}) {
  const [leaving, setLeaving] = useState<Expedition | null>(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const mine = board.expeditions.filter((item) => item.status === "ACTIVE" && item.participants.some((participant) => participant.explorerId === explorerId))

  async function leave() {
    if (!leaving) return
    setBusy(true)
    setError(null)
    try {
      await api.expeditionAction(leaving.missionId, "leave")
      setLeaving(null)
      onChange()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not leave this Expedition.")
    } finally {
      setBusy(false)
    }
  }

  return <>
    <Card className="border-slate-800 bg-slate-900/70 text-slate-100 shadow-none">
      <CardHeader>
        <CardTitle className="text-base">Active Expeditions</CardTitle>
        <CardDescription>Your shared missions</CardDescription>
      </CardHeader>
      <CardContent>
        {mine.length === 0 ? <p className="text-sm text-slate-400">No active Expeditions yet.</p> : <div className="space-y-4">{mine.map((item) => {
          const confirmed = item.participants.filter((participant) => participant.confirmed).length
          return <div key={item.missionId} className="border-b border-slate-800 pb-3 last:border-0 last:pb-0">
            <button className="text-left text-sm font-medium text-slate-100 hover:text-cyan-300" onClick={onView}>{item.title}</button>
            <p className="mt-1 text-xs text-slate-400">{item.participants.length} / 4 Explorers</p>
            <p className="mt-1 text-xs text-slate-300">{item.participants.map((participant) => participant.name).join(", ")}</p>
            <div className="mt-3"><Button variant="outline" size="sm" disabled={confirmed > 0} onClick={() => { setError(null); setLeaving(item) }}>Leave</Button></div>
            {confirmed > 0 && <p className="mt-2 text-xs text-slate-400">Membership is locked after a participant confirms.</p>}
          </div>
        })}</div>}
      </CardContent>
    </Card>
    <Dialog open={leaving !== null} onOpenChange={(open) => { if (!open && !busy) { setLeaving(null); setError(null) } }}>
      <DialogContent className="dark border-slate-700 bg-slate-900 text-slate-100">
        <DialogHeader><DialogTitle>Leave this Expedition?</DialogTitle><DialogDescription>You can rejoin while there is space and confirmations have not started.</DialogDescription></DialogHeader>
        {error && <p role="alert" className="text-sm text-rose-300">{error}</p>}
        <div className="flex justify-end gap-2"><Button variant="outline" disabled={busy} onClick={() => setLeaving(null)}>Cancel</Button><Button disabled={busy} onClick={leave}>{busy ? "Leaving..." : "Leave Expedition"}</Button></div>
      </DialogContent>
    </Dialog>
  </>
}
