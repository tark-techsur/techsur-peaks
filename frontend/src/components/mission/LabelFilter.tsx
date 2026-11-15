import { Button } from "@/components/ui/button"
import type { Label } from "@/lib/api"

export function LabelFilter({
  labels,
  selected,
  onToggle,
  loading,
  error,
  onRetry,
}: {
  labels: Label[]
  selected: string[]
  onToggle: (label: string) => void
  loading: boolean
  error: string | null
  onRetry: () => void
}) {
  return (
    <fieldset className="space-y-2">
      <legend className="mb-2 text-xs font-medium text-slate-300">
        Filter by labels{" "}
        <span className="font-normal text-slate-500">
          · matches any selected
        </span>
      </legend>
      {loading ? (
        <div role="status" className="flex gap-2">
          <span className="sr-only">Loading labels</span>
          {[0, 1, 2, 3].map((i) => (
            <span
              key={i}
              className="h-7 w-16 animate-pulse rounded-full bg-slate-800"
            />
          ))}
        </div>
      ) : error ? (
        <div
          role="alert"
          className="flex flex-wrap items-center gap-3 text-sm text-rose-300"
        >
          <span>Could not load labels. {error}</span>
          <Button variant="outline" size="sm" onClick={onRetry}>
            Try again
          </Button>
        </div>
      ) : labels.length === 0 ? (
        <p className="text-sm text-slate-500">No labels available.</p>
      ) : (
        <div className="flex flex-wrap gap-2">
          {labels.map((label) => (
            <button
              type="button"
              key={label.id}
              aria-pressed={selected.includes(label.name)}
              onClick={() => onToggle(label.name)}
              className={`rounded-full border px-3 py-1 text-xs transition-colors focus-visible:outline-2 focus-visible:outline-cyan-400 ${selected.includes(label.name) ? "border-cyan-400 bg-cyan-400/15 text-cyan-200" : "border-slate-700 text-slate-400 hover:border-slate-500 hover:text-slate-100"}`}
            >
              {label.name}
            </button>
          ))}
        </div>
      )}
    </fieldset>
  )
}
