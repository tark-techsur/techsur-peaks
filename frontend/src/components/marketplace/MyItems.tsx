import { useEffect, useState } from "react"
import { ShoppingBag } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { api, type MarketplacePurchase } from "@/lib/api"

export function MyItems({ revision }: { revision: number }) {
  const [items, setItems] = useState<MarketplacePurchase[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    api.marketplace(controller.signal)
      .then((marketplace) => {
        if (!controller.signal.aborted) {
          setItems(marketplace.purchases)
          setError(null)
        }
      })
      .catch((err) => {
        if (!controller.signal.aborted) setError(err instanceof Error ? err.message : "Could not load your items.")
      })
    return () => controller.abort()
  }, [revision, attempt])

  return <section aria-labelledby="my-items-heading" className="mt-8">
    <h2 id="my-items-heading" className="mb-4 flex items-center gap-2 text-base font-medium"><ShoppingBag className="size-4 text-cyan-300" /> My Items</h2>
    {error && <p role="alert" className="mb-3 text-sm text-rose-300">Could not load your items. <Button variant="link" size="sm" onClick={() => setAttempt((value) => value + 1)}>Try again</Button></p>}
    {items === null ? !error && <p role="status" className="text-sm text-slate-400">Loading your items...</p> : items.length === 0 ? <p className="text-sm text-slate-400">Your purchased items will appear here.</p> : <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">{items.map((item) => <Card key={item.id} className="border-slate-800 bg-slate-900/70 text-slate-100 shadow-none"><CardHeader><CardTitle>{item.itemName}</CardTitle><CardDescription>{item.description}</CardDescription></CardHeader><CardContent><p className="text-xs text-slate-400">{item.ticketsPaid.toLocaleString()} tickets · Purchased {new Date(item.purchasedAt).toLocaleDateString()}</p></CardContent></Card>)}</div>}
  </section>
}
