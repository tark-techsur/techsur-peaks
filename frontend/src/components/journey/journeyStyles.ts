import {
  Atom,
  BookOpen,
  BrainCircuit,
  ClipboardCheck,
  CodeXml,
  Coffee,
  Compass,
  Database,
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

export const journeyStyles: Record<string, { icon: LucideIcon; color: string }> = {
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

export const masteryColors: Record<Journey["mastery"], string> = {
  Unranked: "#94a3b8",
  Bronze: "#cd7f52",
  Silver: "#cbd5e1",
  Gold: "#facc70",
  Platinum: "#a5f3fc",
}

