import { Search, SlidersHorizontal } from "lucide-react"
import { Button } from "@/components/ui/button"

export function MissionFilters({
  search,
  difficulty,
  onSearchChange,
  onDifficultyChange,
  onClear,
  hasFilters,
}: {
  search: string
  difficulty: string
  onSearchChange: (value: string) => void
  onDifficultyChange: (value: string) => void
  onClear: () => void
  hasFilters: boolean
}) {
  return (
    <div className="flex flex-wrap items-end gap-3">
      <label className="min-w-52 flex-1 space-y-2 text-xs font-medium text-slate-300">
        <span>Search missions</span>
        <span className="relative block">
          <Search
            aria-hidden="true"
            className="absolute left-3 top-1/2 size-4 -translate-y-1/2 text-slate-500"
          />
          <input
            type="search"
            value={search}
            onChange={(event) => onSearchChange(event.target.value)}
            placeholder="Search by title or description"
            className="h-10 w-full rounded-lg border border-slate-700 bg-slate-950/70 pl-10 pr-3 text-sm text-slate-100 outline-none placeholder:text-slate-500 focus:border-cyan-400"
          />
        </span>
      </label>
      <label className="w-40 space-y-2 text-xs font-medium text-slate-300">
        <span>Difficulty</span>
        <select
          value={difficulty}
          onChange={(event) => onDifficultyChange(event.target.value)}
          className="h-10 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 text-sm text-slate-100 outline-none focus:border-cyan-400"
        >
          <option value="">All levels</option>
          <option value="BEGINNER">Beginner</option>
          <option value="INTERMEDIATE">Intermediate</option>
          <option value="ADVANCED">Advanced</option>
        </select>
      </label>
      <Button
        variant="outline"
        className="h-10 border-slate-700"
        onClick={onClear}
        disabled={!hasFilters}
      >
        <SlidersHorizontal /> Clear filters
      </Button>
    </div>
  )
}
