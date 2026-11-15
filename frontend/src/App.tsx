import { useEffect, useState } from "react"
import { MapPin, Sparkles, Ticket, Users } from "lucide-react"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Progress } from "@/components/ui/progress"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { api, explorerId } from "@/lib/api"
import type { MissionAssignment, Explorer, ExplorerProgress } from "@/lib/api"
import { MissionBoard } from "@/components/mission/MissionBoard"
import { MissionDetailsDialog } from "@/components/mission/MissionDetailsDialog"

type State<T> = { data: T | null; error: string | null; loading: boolean }
function useRemote<T>(load: (signal: AbortSignal) => Promise<T>) {
  const [state, setState] = useState<State<T>>({
    data: null,
    error: null,
    loading: true,
  })
  const [attempt, setAttempt] = useState(0)
  useEffect(() => {
    const controller = new AbortController()
    setState({ data: null, error: null, loading: true })
    load(controller.signal)
      .then((data) => setState({ data, error: null, loading: false }))
      .catch((error) => {
        if (!controller.signal.aborted)
          setState({
            data: null,
            error:
              error instanceof Error ? error.message : "Something went wrong.",
            loading: false,
          })
      })
    return () => controller.abort()
  }, [load, attempt])
  return { ...state, retry: () => setAttempt((value) => value + 1) }
}

const loadProfile = (signal: AbortSignal) => api.explorer(explorerId, signal)
const loadProgress = (signal: AbortSignal) => api.progress(explorerId, signal)
const loadAssignments = (signal: AbortSignal) =>
  api.activeAssignments(explorerId, signal)

function Status({
  loading,
  error,
  retry,
  empty,
  children,
}: {
  loading: boolean
  error: string | null
  retry: () => void
  empty?: string
  children: React.ReactNode
}) {
  if (loading)
    return (
      <p role="status" className="py-6 text-sm text-slate-400">
        Loading€¦
      </p>
    )
  if (error)
    return (
      <div role="alert" className="space-y-3 py-5 text-sm text-rose-300">
        <p>{error}</p>
        <Button variant="outline" size="sm" onClick={retry}>
          Try again
        </Button>
      </div>
    )
  if (empty) return <p className="py-6 text-sm text-slate-400">{empty}</p>
  return <>{children}</>
}

const panel = "border-slate-800 bg-slate-900/70 text-slate-100 shadow-none"
const number = (value: number) => value.toLocaleString()

function Profile({ data }: { data: Explorer }) {
  return (
    <div className="flex items-center gap-4">
      <div aria-hidden="true" className="grid size-14 shrink-0 place-items-center rounded-2xl bg-cyan-400/10 text-lg font-semibold text-cyan-300">
        {data.firstName[0]}
        {data.lastName[0]}
      </div>
      <div className="min-w-0">
        <p className="font-semibold text-white">
          {data.firstName} {data.lastName}
        </p>
        <p className="text-sm text-slate-400">{data.jobTitle || "Explorer"}</p>
        {data.location && (
          <p className="mt-1 flex items-center gap-1 text-xs text-slate-500">
            <MapPin className="size-3" />
            {data.location}
          </p>
        )}
      </div>
    </div>
  )
}

function App() {
  const profile = useRemote(loadProfile)
  const progress = useRemote(loadProgress)
  const directory = useRemote(api.explorers)
  const assignments = useRemote(loadAssignments)
  const [selectedMission, setSelectedMission] = useState<number | null>(null)
  const [acceptedIds, setAcceptedIds] = useState<number[]>([])
  const [resettingId, setResettingId] = useState<number | null>(null)
  const [resetError, setResetError] = useState<string | null>(null)

  async function resetAssignment(assignment: MissionAssignment) {
    setResettingId(assignment.id)
    setResetError(null)
    try {
      await api.resetAssignment(explorerId, assignment.id)
      setAcceptedIds((ids) => ids.filter((id) => id !== assignment.mission.id))
      assignments.retry()
    } catch (error) {
      setResetError(
        error instanceof Error ? error.message : "Could not reset the mission.",
      )
    } finally {
      setResettingId(null)
    }
  }

  return (
    <div className="dark min-h-screen bg-[#080f1f] text-slate-100">
      <header className="border-b border-slate-800/80 bg-[#0b1426]">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-5 sm:px-8">
          <div className="flex items-center gap-3">
            <img
              src="/techsur-peaks-logo.png"
              alt=""
              className="h-10 w-auto object-contain"
            />
            <div>
              <p className="text-lg font-bold tracking-tight">
                TechSur <span className="text-cyan-300">Peaks</span>
              </p>
              <p className="text-[10px] font-semibold uppercase tracking-[0.22em] text-slate-500">
                Your journey starts here
              </p>
            </div>
          </div>
          <div className="hidden items-center gap-2 text-xs text-slate-400 sm:flex">
            <span className="size-2 rounded-full bg-emerald-400" /> Your
            learning journey
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-5 py-9 sm:px-8 sm:py-12">
        <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
          <div>
            <p className="mb-2 text-xs font-semibold uppercase tracking-[0.2em] text-cyan-400">
              Explore · Build · Ascend
            </p>
            <h1 className="text-3xl font-semibold tracking-tight sm:text-4xl">
              Your next journey starts here.
            </h1>
            <p className="mt-2 text-sm text-slate-400">
              Complete missions, build your skills, and make your way to the summit.
            </p>
          </div>
        </div>
        <Tabs defaultValue="peaks">
          <TabsList className="h-auto w-full justify-start gap-1 overflow-x-auto bg-slate-900 p-1 sm:w-fit">
            <TabsTrigger className="px-4 py-2" value="peaks">
              Mission Board
            </TabsTrigger>
            <TabsTrigger className="px-4 py-2" value="profile">
              Explorer Profile
            </TabsTrigger>
            <TabsTrigger className="px-4 py-2" value="directory">
              Explorers
            </TabsTrigger>
          </TabsList>
          <TabsContent value="peaks" className="mt-7">
            <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_320px]">
              <MissionBoard
                onOpenMission={setSelectedMission}
                onMissionAccepted={(id) => {
                  setAcceptedIds((ids) => [...ids, id])
                  assignments.retry()
                }}
                assignedMissionIds={[
                  ...acceptedIds,
                  ...(assignments.data?.map(
                    (assignment) => assignment.mission.id,
                  ) ?? []),
                ]}
              />
              <aside className="space-y-5">
                <Card className={panel}>
                  <CardHeader>
                    <CardTitle className="text-base">Your profile</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <Status {...profile}>
                      {profile.data && <Profile data={profile.data} />}
                    </Status>
                  </CardContent>
                </Card>
                <Card className={panel}>
                  <CardHeader>
                    <div className="flex items-center gap-2">
                      <Sparkles className="size-4 text-cyan-300" />
                      <CardTitle className="text-base">Miles & Level</CardTitle>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <ProgressSection state={progress} />
                  </CardContent>
                </Card>
                <Card className={panel}>
                  <CardHeader>
                    <CardTitle className="text-base">Active Missions</CardTitle>
                    <CardDescription>Your current adventures</CardDescription>
                  </CardHeader>
                  <CardContent>
                    {resetError && (
                      <p role="alert" className="mb-3 text-sm text-rose-300">
                        {resetError}
                      </p>
                    )}
                    <Status
                      {...assignments}
                      empty={
                        assignments.data?.length === 0
                          ? "No active missions yet."
                          : undefined
                      }
                    >
                      <div className="space-y-4">
                        {assignments.data?.map(
                          (assignment: MissionAssignment) => (
                            <div
                              key={assignment.id}
                              className="border-b border-slate-800 pb-3 last:border-0 last:pb-0"
                            >
                              <button
                                className="text-left text-sm font-medium text-slate-100 hover:text-cyan-300"
                                onClick={() =>
                                  setSelectedMission(assignment.mission.id)
                                }
                              >
                                {assignment.mission.title}
                              </button>
                              <p className="mt-1 text-xs text-slate-400">
                                {assignment.mission.difficulty} ·{" "}
                                {number(assignment.mission.milesReward)} miles
                              </p>
                              <Button
                                variant="outline"
                                size="sm"
                                className="mt-3"
                                disabled={resettingId !== null}
                                onClick={() => resetAssignment(assignment)}
                              >
                                {resettingId === assignment.id
                                  ? "Resetting..."
                                  : "Reset"}
                              </Button>
                            </div>
                          ),
                        )}
                      </div>
                    </Status>
                  </CardContent>
                </Card>
              </aside>
            </div>
          </TabsContent>
          <TabsContent value="profile" className="mt-7">
            <div className="grid gap-5 md:grid-cols-2">
              <Card className={panel}>
                <CardHeader>
                  <CardTitle>Explorer Profile</CardTitle>
                  <CardDescription>Your journey at TechSur.</CardDescription>
                </CardHeader>
                <CardContent>
                  <Status {...profile}>
                    {profile.data && (
                      <div className="space-y-5">
                        <Profile data={profile.data} />
                        {profile.data.bio && (
                          <p className="text-sm leading-6 text-slate-400">
                            {profile.data.bio}
                          </p>
                        )}
                        <div className="flex flex-wrap gap-2">
                          {profile.data.labels.map((label) => (
                            <Badge key={label} variant="outline">
                              {label}
                            </Badge>
                          ))}
                        </div>
                        <p className="flex items-center gap-2 text-sm text-amber-300">
                          <Ticket className="size-4" />
                          {number(profile.data.ticketsBalance)} tickets
                        </p>
                      </div>
                    )}
                  </Status>
                </CardContent>
              </Card>
              <Card className={panel}>
                <CardHeader>
                  <CardTitle>Miles & Level</CardTitle>
                </CardHeader>
                <CardContent>
                  <ProgressSection state={progress} />
                </CardContent>
              </Card>
            </div>
          </TabsContent>
          <TabsContent value="directory" className="mt-7">
            <section>
              <div className="mb-5 flex items-center gap-2">
                <Users className="size-5 text-cyan-300" />
                <h2 className="text-xl font-semibold">Explorer Directory</h2>
              </div>
              <Status
                {...directory}
                empty={
                  directory.data?.length === 0
                    ? "No explorers found."
                    : undefined
                }
              >
                <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                  {directory.data?.map((explorer) => (
                    <Card key={explorer.id} className={panel}>
                      <CardContent>
                        <Profile data={explorer} />
                      </CardContent>
                    </Card>
                  ))}
                </div>
              </Status>
            </section>
          </TabsContent>
        </Tabs>
      </main>
      {selectedMission !== null && (
        <MissionDetailsDialog
          key={selectedMission}
          id={selectedMission}
          onClose={() => setSelectedMission(null)}
        />
      )}
    </div>
  )
}

function ProgressSection({
  state,
}: {
  state: State<ExplorerProgress> & { retry: () => void }
}) {
  return (
    <Status {...state}>
      {state.data && (
        <div className="space-y-4">
          <div className="flex items-end justify-between">
            <div>
              <p className="text-2xl font-semibold">
                {number(state.data.totalMiles)}{" "}
                <span className="text-sm font-normal text-slate-400">
                  miles
                </span>
              </p>
              <p className="mt-1 text-xs text-slate-400">
                Level {state.data.level} · {state.data.rank}
              </p>
            </div>
            <span className="text-sm text-cyan-300">
              {Math.round(state.data.progressPercentage)}%
            </span>
          </div>
          <Progress value={state.data.progressPercentage} />
          <p className="text-xs text-slate-500">
            {state.data.nextLevelMiles === null
              ? "Maximum level reached"
              : `${number(Math.max(0, state.data.nextLevelMiles - state.data.totalMiles))} miles to level ${state.data.level + 1}`}
          </p>
        </div>
      )}
    </Status>
  )
}

export default App
