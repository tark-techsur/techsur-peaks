import { Footprints, Sparkles, Ticket } from "lucide-react"
import { Button } from "@/components/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogTitle,
} from "@/components/ui/dialog"
import type { MissionAssignment } from "@/lib/api"

export function MissionRewardDialog({
  assignment,
  onClose,
}: {
  assignment: MissionAssignment
  onClose: () => void
}) {
  return (
    <Dialog
      open
      onOpenChange={(open) => {
        if (!open) onClose()
      }}
    >
      <DialogContent className="dark overflow-hidden border border-cyan-400/20 bg-slate-900 p-8 text-center text-slate-100 sm:max-w-md">
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-x-0 top-0 h-40 bg-gradient-to-b from-cyan-400/10 to-transparent"
        />
        <div className="relative flex flex-col items-center gap-5">
          <div className="grid size-20 place-items-center rounded-full border border-amber-300/30 bg-amber-300/10 text-amber-300 motion-safe:animate-in motion-safe:zoom-in-50 motion-safe:duration-700">
            <img
              src="/techsur-peaks-logo.png"
              alt=""
              className="size-14 object-contain"
            />
          </div>
          <div className="space-y-2">
            <DialogTitle className="text-2xl font-bold text-white">
              Mission Completed!
            </DialogTitle>
            <DialogDescription className="text-slate-400">
              {assignment.mission.title}
            </DialogDescription>
          </div>
          <div className="grid w-full grid-cols-2 gap-3 motion-safe:animate-in motion-safe:fade-in motion-safe:slide-in-from-bottom-4 motion-safe:duration-700">
            <div className="rounded-xl border border-cyan-400/20 bg-cyan-400/5 p-4">
              <Footprints
                className="mx-auto mb-2 size-5 text-cyan-300"
                aria-hidden="true"
              />
              <p className="text-2xl font-bold text-white">
                {assignment.mission.milesReward.toLocaleString()}
              </p>
              <p className="text-sm text-cyan-300">Miles</p>
            </div>
            <div className="rounded-xl border border-amber-300/20 bg-amber-300/5 p-4">
              <Ticket
                className="mx-auto mb-2 size-5 text-amber-300"
                aria-hidden="true"
              />
              <p className="text-2xl font-bold text-white">
                {assignment.mission.ticketsReward.toLocaleString()}
              </p>
              <p className="text-sm text-amber-300">Tickets</p>
            </div>
          </div>
          <Button
            className="w-full bg-cyan-400 text-slate-950 hover:bg-cyan-300"
            onClick={onClose}
          >
            <Sparkles aria-hidden="true" /> Continue exploring
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  )
}
