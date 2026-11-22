import {
  Atom,
  BookOpen,
  BrainCircuit,
  ClipboardCheck,
  CodeXml,
  Coffee,
  Compass,
  Database,
  Flag,
  Handshake,
  Leaf,
  MessagesSquare,
  Monitor,
  Network,
  Server,
  ServerCog,
  ShieldCheck,
  TrendingUp,
  Users,
  Workflow,
} from "lucide-react"
import type { LucideIcon } from "lucide-react"
import type { Journey } from "@/lib/api"

const styles: Record<string, { icon: LucideIcon; color: string }> = {
  ai: { icon: BrainCircuit, color: "#c084fc" },
  api: { icon: CodeXml, color: "#38bdf8" },
  backend: { icon: ServerCog, color: "#60a5fa" },
  "career development": { icon: TrendingUp, color: "#fb923c" },
  collaboration: { icon: Users, color: "#2dd4bf" },
  communication: { icon: MessagesSquare, color: "#f472b6" },
  data: { icon: Database, color: "#818cf8" },
  devops: { icon: Workflow, color: "#fbbf24" },
  infrastructure: { icon: Server, color: "#22d3ee" },
  java: { icon: Coffee, color: "#fb923c" },
  "knowledge sharing": { icon: BookOpen, color: "#facc15" },
  leadership: { icon: Compass, color: "#fb923c" },
  mentorship: { icon: Handshake, color: "#fb7185" },
  quality: { icon: ClipboardCheck, color: "#4ade80" },
  react: { icon: Atom, color: "#22d3ee" },
  security: { icon: ShieldCheck, color: "#f87171" },
  "spring boot": { icon: Leaf, color: "#4ade80" },
  "technical leadership": { icon: Network, color: "#c084fc" },
  ui: { icon: Monitor, color: "#34d399" },
}

const masteryColors: Record<Journey["mastery"], string> = {
  Unranked: "#94a3b8",
  Bronze: "#cd7f52",
  Silver: "#cbd5e1",
  Gold: "#facc70",
  Platinum: "#a5f3fc",
}

// The first point starts the route; the remaining ten are mission checkpoints.
const points = [
  [12, 132],
  [40, 125],
  [68, 117],
  [96, 105],
  [124, 98],
  [152, 90],
  [180, 78],
  [208, 67],
  [236, 55],
  [264, 35],
  [292, 16],
]
const route = points.map((point) => point.join(",")).join(" ")

export function JourneyCard({ journey }: { journey: Journey }) {
  const { icon: Icon, color } = styles[journey.label.toLowerCase()] ?? {
    icon: Flag,
    color: "#94a3b8",
  }
  const masteryColor = masteryColors[journey.mastery]
  const completed = Math.min(journey.completedMissions, journey.missionGoal)
  const position = Math.min(10, Math.max(0, journey.progressPercentage / 10))
  const index = Math.min(9, Math.floor(position))
  const fraction = position - index
  const marker = [0, 1].map(
    (axis) =>
      points[index][axis] +
      (points[index + 1][axis] - points[index][axis]) * fraction,
  )
  const highlighted = [...points.slice(0, index + 1), marker]
    .map((point) => point.join(","))
    .join(" ")

  return (
    <article className="rounded-xl border border-slate-700 bg-[#102840] p-3 shadow-sm">
      <div className="flex items-start gap-2.5">
        <span
          className="relative mt-0.5 shrink-0"
          aria-hidden="true"
          style={{ color: masteryColor }}
        >
          <Icon className="size-5" />
          {journey.mastery !== "Unranked" && (
            <svg
              viewBox="0 0 16 16"
              className="absolute -top-1.5 -right-1.5 size-2.5"
              fill="currentColor"
            >
              <path d="M8 0 C8.8 5.2 10.8 7.2 16 8 C10.8 8.8 8.8 10.8 8 16 C7.2 10.8 5.2 8.8 0 8 C5.2 7.2 7.2 5.2 8 0 Z" />
            </svg>
          )}
        </span>
        <div className="min-w-0">
          <h3 className="text-sm font-semibold text-white">
            {journey.label} Journey
          </h3>
          <p className="text-xs" style={{ color: masteryColor }}>
            {journey.mastery} mastery
          </p>
        </div>
      </div>
      <svg
        viewBox="0 0 310 155"
        className="mt-1 h-24 w-full"
        aria-hidden="true"
      >
        <path
          d="M0 153 L0 131 L40 113 L64 121 L104 87 L126 102 L184 53 L210 68 L244 42 L292 16 L310 64 L310 153 Z"
          fill={color}
          opacity="0.2"
        />
        <polyline
          points={route}
          fill="none"
          stroke="#647b91"
          strokeWidth="4"
          strokeLinecap="round"
          strokeLinejoin="round"
          strokeDasharray="5 6"
        />
        {journey.progressPercentage > 0 && (
          <polyline
            points={highlighted}
            fill="none"
            stroke={color}
            strokeWidth="4"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        )}
        {points.slice(1).map(([x, y], i) => (
          <circle
            key={i}
            cx={x}
            cy={y}
            r="5"
            fill={i < completed ? color : "#17354e"}
            stroke={i < completed ? "#fff" : "#8397aa"}
            strokeWidth="2"
          />
        ))}
        <path
          d="M292 16 V2 L305 6 L292 10"
          fill="#adc0d0"
          stroke="#adc0d0"
          strokeWidth="1.5"
        />
      </svg>
      <div
        role="progressbar"
        aria-label={`${journey.label} Journey progress`}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={journey.progressPercentage}
        aria-valuetext={`${journey.completedMissions} of ${journey.missionGoal} missions, ${journey.mastery} mastery`}
        className="text-center"
      >
        <p className="text-sm font-semibold" style={{ color }}>
          {journey.progressPercentage}% to Summit
        </p>
        <p className="mt-1 text-xs text-slate-400">
          {journey.completedMissions} of {journey.missionGoal} missions
          completed
        </p>
      </div>
    </article>
  )
}
