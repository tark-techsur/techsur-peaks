import { Binoculars, Crown, Flame, Map, Pickaxe, Tent } from "lucide-react"
import type { LucideIcon } from "lucide-react"

const ranks: Record<string, { icon: LucideIcon; color: string }> = {
  Rookie: { icon: Tent, color: "text-slate-400" },
  Scout: { icon: Binoculars, color: "text-emerald-400" },
  Pioneer: { icon: Pickaxe, color: "text-sky-400" },
  Pathfinder: { icon: Map, color: "text-purple-400" },
  Trailblazer: { icon: Flame, color: "text-amber-400" },
  Legend: { icon: Crown, color: "text-yellow-400" },
}

export function RankIcon({
  rank,
  className = "size-4",
}: {
  rank: string
  className?: string
}) {
  const entry = ranks[rank]
  if (!entry) return null
  const Icon = entry.icon
  return (
    <Icon aria-hidden="true" className={`shrink-0 ${entry.color} ${className}`} />
  )
}
