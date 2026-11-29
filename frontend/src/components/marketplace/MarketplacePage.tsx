import { useCallback, useEffect, useState } from "react"
import { Gift, Ticket } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { api, type Marketplace, type MarketplaceItem, type MarketplacePurchaseResult } from "@/lib/api"

export function MarketplacePage({ onPurchase }: { onPurchase: () => void }) {
  const [marketplace, setMarketplace] = useState<Marketplace | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [selected, setSelected] = useState<MarketplaceItem | null>(null)
  const [result, setResult] = useState<MarketplacePurchaseResult | null>(null)
  const [purchaseError, setPurchaseError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const [revision, setRevision] = useState(0)
  const refresh = useCallback(() => setRevision((value) => value + 1), [])

  useEffect(() => {
    const controller = new AbortController()
    api.marketplace(controller.signal)
      .then((data) => { if (!controller.signal.aborted) { setMarketplace(data); setError(null) } })
      .catch((err) => { if (!controller.signal.aborted) setError(err instanceof Error ? err.message : "Could not load the Marketplace.") })
      .finally(() => { if (!controller.signal.aborted) setLoading(false) })
    return () => controller.abort()
  }, [revision])

  async function purchase() {
    if (!selected || busy) return
    setBusy(true)
    setPurchaseError(null)
    try {
      const purchaseResult = await api.purchaseItem(selected.id, selected.ticketPrice)
      setSelected(null)
      setResult(purchaseResult)
      refresh()
      onPurchase()
    } catch (err) {
      setPurchaseError(err instanceof Error ? err.message : "Could not complete your purchase.")
      refresh()
      onPurchase()
    } finally {
      setBusy(false)
    }
  }

  if (loading) return <p role="status" className="py-6 text-sm text-slate-400">Loading Marketplace...</p>
  if (!marketplace) return <div role="alert" className="space-y-3 text-sm text-rose-300"><p>{error ?? "Could not load the Marketplace."}</p><Button variant="outline" size="sm" onClick={refresh}>Try again</Button></div>

  return <section aria-labelledby="marketplace-heading" className="space-y-8">
    <div className="flex flex-wrap items-start justify-between gap-4">
      <div><h2 id="marketplace-heading" className="text-xl font-semibold">Tickets Marketplace</h2><p className="mt-1 text-sm text-slate-400">Use your tickets to collect items for your journey.</p></div>
      <div className="flex items-center gap-2 rounded-xl border border-amber-400/20 bg-amber-400/10 px-4 py-3 text-amber-200"><Ticket className="size-4" /><span className="text-sm font-semibold">{marketplace.ticketsBalance.toLocaleString()} tickets</span></div>
    </div>
    {error && <div role="alert" className="text-sm text-rose-300">Could not refresh the Marketplace. <button className="underline" onClick={refresh}>Try again</button></div>}
    <div>
      <h3 className="mb-4 text-base font-medium">Available items</h3>
      {marketplace.items.length === 0 ? <p className="text-sm text-slate-400">No items are available yet.</p> : <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">{marketplace.items.map((item) => <Card key={item.id} className="flex flex-col border-slate-800 bg-slate-900/70 text-slate-100 shadow-none">
        <CardHeader><div className="mb-2 grid size-11 place-items-center overflow-hidden rounded-xl bg-cyan-400/10 text-cyan-300">{item.imageUrl ? <img src={item.imageUrl} alt="" className="size-full object-cover" /> : <Gift className="size-5" />}</div><CardTitle>{item.name}</CardTitle><CardDescription>{item.description}</CardDescription></CardHeader>
        <CardContent className="mt-auto flex items-center justify-between gap-3"><span className="flex items-center gap-1 text-sm font-medium text-amber-300"><Ticket className="size-4" />{item.ticketPrice.toLocaleString()} tickets</span><Button size="sm" disabled={item.owned || item.ticketPrice > marketplace.ticketsBalance} onClick={() => { setPurchaseError(null); setSelected(item) }}>{item.owned ? "Owned" : "Purchase"}</Button></CardContent>
      </Card>)}</div>}
    </div>
    <Dialog open={selected !== null} onOpenChange={(open) => { if (!open && !busy) { setSelected(null); setPurchaseError(null) } }}>
      <DialogContent className="dark border-slate-700 bg-slate-900 text-slate-100"><DialogHeader><DialogTitle>Purchase {selected?.name}?</DialogTitle><DialogDescription>Review your purchase before spending your tickets.</DialogDescription></DialogHeader>
        {selected && <dl className="space-y-3 text-sm"><div className="flex justify-between gap-4"><dt className="text-slate-400">Your balance</dt><dd>{marketplace.ticketsBalance.toLocaleString()} tickets</dd></div><div className="flex justify-between gap-4"><dt className="text-slate-400">Price</dt><dd>{selected.ticketPrice.toLocaleString()} tickets</dd></div><div className="flex justify-between gap-4 border-t border-slate-700 pt-3 font-medium"><dt>Balance after</dt><dd>{Math.max(0, marketplace.ticketsBalance - selected.ticketPrice).toLocaleString()} tickets</dd></div></dl>}
        {purchaseError && <p role="alert" className="text-sm text-rose-300">{purchaseError}</p>}
        <div className="flex justify-end gap-2"><Button variant="outline" disabled={busy} onClick={() => setSelected(null)}>Cancel</Button><Button disabled={busy || !selected || selected.owned || selected.ticketPrice > marketplace.ticketsBalance} onClick={purchase}>{busy ? "Processing..." : "Confirm purchase"}</Button></div>
      </DialogContent>
    </Dialog>
    <Dialog open={result !== null} onOpenChange={(open) => { if (!open) setResult(null) }}><DialogContent className="dark border-slate-700 bg-slate-900 text-slate-100"><DialogHeader><DialogTitle>Purchase complete!</DialogTitle><DialogDescription>{result?.purchase.itemName} has been added to My Items.</DialogDescription></DialogHeader><p className="text-sm text-slate-300">Remaining balance: <span className="font-semibold text-amber-300">{result?.ticketsBalance.toLocaleString()} tickets</span></p><Button onClick={() => setResult(null)}>Continue exploring</Button></DialogContent></Dialog>
  </section>
}
