import { useState } from "react"
import { Flag } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { api, type FeaturedMastery, type Journey } from "@/lib/api"
import { journeyStyles, masteryColors } from "./journeyStyles"

export function MasteryBadges({ masteries }: { masteries: FeaturedMastery[] }) {
  if (masteries.length === 0) return null
  return <div className="flex flex-wrap gap-2" aria-label="Featured Journey masteries">
    {masteries.map((mastery) => {
      const Icon = journeyStyles[mastery.label.toLowerCase()]?.icon ?? Flag
      const color = masteryColors[mastery.mastery]
      return <span key={mastery.labelId} title={`${mastery.label} — ${mastery.mastery} mastery`} className="inline-flex items-center gap-1.5 rounded-full border border-slate-700 bg-slate-900/60 px-2 py-1 text-xs text-slate-300">
        <Icon aria-hidden="true" className="size-3.5" style={{ color }} />
        <span>{mastery.label} · {mastery.mastery}</span>
      </span>
    })}
  </div>
}

export function FeaturedMasteries({ masteries, journeys, loading, onSaved }: {
  masteries: FeaturedMastery[]
  journeys: Journey[]
  loading: boolean
  onSaved: () => void
}) {
  const [open, setOpen] = useState(false)
  const [selected, setSelected] = useState<number[]>([])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const eligible = journeys.filter((journey) => journey.mastery !== "Unranked")

  function showManage() {
    setSelected(masteries.map((mastery) => mastery.labelId))
    setError(null)
    setOpen(true)
  }

  async function save() {
    setBusy(true)
    setError(null)
    try {
      await api.saveFeaturedMasteries(selected)
      setOpen(false)
      onSaved()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not save your Journey masteries.")
    } finally {
      setBusy(false)
    }
  }

  return <section className="mt-6 border-t border-slate-700 pt-5" aria-labelledby="journey-mastery-heading">
    <div className="flex items-center justify-between gap-3">
      <h3 id="journey-mastery-heading" className="text-base font-medium">Journey Mastery</h3>
      <Button variant="outline" size="sm" disabled={loading} onClick={showManage}>Manage</Button>
    </div>
    <div className="mt-4">
      {loading ? <p role="status" className="text-sm text-slate-400">Loading Journey mastery...</p> : masteries.length ? <MasteryBadges masteries={masteries} /> : <p className="text-sm text-slate-400">{eligible.length ? "Choose up to three earned Journeys to display." : "Reach Bronze in a Journey to display its mastery here."}</p>}
    </div>
    <Dialog open={open} onOpenChange={(value) => { if (!busy) setOpen(value) }}>
      <DialogContent className="dark max-h-[85vh] overflow-y-auto border-slate-700 bg-slate-900 text-slate-100 sm:max-w-lg">
        <DialogHeader><DialogTitle>Manage Journey Mastery</DialogTitle><DialogDescription>Choose up to three earned Journeys to display on your profile and Leaderboard card.</DialogDescription></DialogHeader>
        {eligible.length === 0 ? <p className="text-sm text-slate-400">Complete at least two Missions in a Journey to earn Bronze mastery.</p> : <fieldset className="space-y-2"><legend className="mb-2 text-xs text-slate-400">{selected.length} of 3 selected</legend>{eligible.map((journey) => {
          const checked = selected.includes(journey.labelId)
          const Icon = journeyStyles[journey.label.toLowerCase()]?.icon ?? Flag
          return <label key={journey.labelId} className={`flex items-center gap-3 rounded-lg border border-slate-700 p-3 ${!checked && selected.length >= 3 ? "opacity-50" : "cursor-pointer"}`}>
            <input type="checkbox" checked={checked} disabled={busy || (!checked && selected.length >= 3)} onChange={() => setSelected((current) => checked ? current.filter((id) => id !== journey.labelId) : [...current, journey.labelId])} />
            <Icon aria-hidden="true" className="size-5" style={{ color: masteryColors[journey.mastery] }} />
            <span className="text-sm">{journey.label} <span className="text-slate-400">· {journey.mastery}</span></span>
          </label>
        })}</fieldset>}
        {error && <p role="alert" className="text-sm text-rose-300">{error}</p>}
        <div className="flex justify-end gap-2"><Button variant="outline" disabled={busy} onClick={() => setOpen(false)}>Cancel</Button><Button disabled={busy} onClick={save}>{busy ? "Saving..." : "Save"}</Button></div>
      </DialogContent>
    </Dialog>
  </section>
}
