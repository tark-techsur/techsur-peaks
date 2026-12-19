import { useCallback, useEffect, useState } from "react"
import {
  ArrowRight,
  CircleCheck,
  MapPin,
  Sparkles,
  Ticket,
  Users,
} from "lucide-react"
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
import { api } from "@/lib/api"
import type { MissionAssignment, Explorer, ExplorerProgress } from "@/lib/api"
import { MissionBoard } from "@/components/mission/MissionBoard"
import { MissionDetailsDialog } from "@/components/mission/MissionDetailsDialog"
import { MissionRewardDialog } from "@/components/mission/MissionRewardDialog"
import { RankIcon } from "@/components/RankIcon"
import { JourneyCard } from "@/components/journey/JourneyCard"
import { FeaturedMasteries, MasteryBadges } from "@/components/journey/FeaturedMasteries"
import { Expeditions } from "@/components/mission/Expeditions"
import { OngoingExpeditions } from "@/components/mission/OngoingExpeditions"
import { ActiveExpeditions } from "@/components/mission/ActiveExpeditions"
import { MarketplacePage } from "@/components/marketplace/MarketplacePage"
import { MyItems } from "@/components/marketplace/MyItems"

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
    // Keep existing data visible during refreshes and ignore responses after cleanup.
    setState((previous) => ({ ...previous, error: null, loading: previous.data === null }))
    load(controller.signal)
      .then((data) => {
        if (!controller.signal.aborted) setState({ data, error: null, loading: false })
      })
      .catch((error) => {
        if (!controller.signal.aborted)
          setState((previous) => ({
            data: previous.data,
            error:
              error instanceof Error ? error.message : "Something went wrong.",
            loading: false,
          }))
      })
    return () => controller.abort()
  }, [load, attempt])
  return { ...state, retry: () => setAttempt((value) => value + 1) }
}

function Status({
  loading,
  error,
  retry,
  empty,
  children,
  data,
}: {
  loading: boolean
  error: string | null
  retry: () => void
  empty?: string
  children: React.ReactNode
  data?: unknown
}) {
  if (loading)
    return (
      <p role="status" className="py-6 text-sm text-slate-400">
        Loading€¦
      </p>
    )
  if (error && data == null)
    return (
      <div role="alert" className="space-y-3 py-5 text-sm text-rose-300">
        <p>{error}</p>
        <Button variant="outline" size="sm" onClick={retry}>
          Try again
        </Button>
      </div>
    )
  if (empty) return <p className="py-6 text-sm text-slate-400">{empty}</p>
  return <>{error && <p role="alert" className="mb-2 text-sm text-rose-300">Could not refresh. {error} <button className="underline" onClick={retry}>Try again</button></p>}{children}</>
}

const panel = "border-slate-800 bg-slate-900/70 text-slate-100 shadow-none"
const number = (value: number) => value.toLocaleString()

function Profile({
  data,
  photoRevision = 0,
}: {
  data: Explorer
  photoRevision?: number
}) {
  const [photo, setPhoto] = useState<string | null>(null)
  useEffect(() => {
    if (data.profileImageUrl !== `/api/explorers/${data.id}/photo`) return
    const controller = new AbortController()
    let objectUrl: string | null = null
    setPhoto(null)
    api
      .photo(data.id, controller.signal)
      .then((blob) => {
        if (!controller.signal.aborted) {
          objectUrl = URL.createObjectURL(blob)
          setPhoto(objectUrl)
        }
      })
      .catch(() => {
        /* Fall back to initials if the image cannot be loaded. */
      })
    return () => {
      controller.abort()
      if (objectUrl) URL.revokeObjectURL(objectUrl)
    }
  }, [data.id, data.profileImageUrl, photoRevision])
  return (
    <div className="flex items-center gap-4">
      <div
        aria-hidden="true"
        className="grid size-14 shrink-0 place-items-center rounded-2xl bg-cyan-400/10 text-lg font-semibold text-cyan-300"
      >
        {photo ? (
          <img
            src={photo}
            alt=""
            className="size-14 rounded-2xl object-cover"
          />
        ) : (
          <>
            {data.firstName[0]}
            {data.lastName[0]}
          </>
        )}
      </div>
      <div className="min-w-0">
        <p className="font-semibold text-white">
          {data.firstName} {data.lastName}
        </p>
        <p className="flex items-center gap-1.5 text-s text-slate-400">
          {data.rank} <RankIcon rank={data.rank} />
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

function App({
  explorerId,
  onSignOut,
}: {
  explorerId: number
  onSignOut: () => void
}) {
  const loadProfile = useCallback(
    (signal: AbortSignal) => api.explorer(explorerId, signal),
    [explorerId],
  )
  const loadProgress = useCallback(
    (signal: AbortSignal) => api.progress(explorerId, signal),
    [explorerId],
  )
  const loadAssignments = useCallback(
    (signal: AbortSignal) => api.activeAssignments(explorerId, signal),
    [explorerId],
  )
  const loadCompleted = useCallback(
    (signal: AbortSignal) => api.completedAssignments(explorerId, signal),
    [explorerId],
  )
  const profile = useRemote(loadProfile)
  const progress = useRemote(loadProgress)
  const directory = useRemote(api.explorers)
  const assignments = useRemote(loadAssignments)
  const completed = useRemote(loadCompleted)
  const journeys = useRemote(api.journeys)
  const featuredMasteries = useRemote(api.featuredMasteries)
  const expeditions = useRemote(api.expeditions)
  const [boardRevision, setBoardRevision] = useState(0)
  const [completingId, setCompletingId] = useState<number | null>(null)
  const [selectedMission, setSelectedMission] = useState<number | null>(null)
  const [rewardedMission, setRewardedMission] =
    useState<MissionAssignment | null>(null)
  const [acceptedIds, setAcceptedIds] = useState<number[]>([])
  const [resettingId, setResettingId] = useState<number | null>(null)
  const [resetError, setResetError] = useState<string | null>(null)
  const [photoRevision, setPhotoRevision] = useState(0)
  const [photoBusy, setPhotoBusy] = useState(false)
  const [photoError, setPhotoError] = useState<string | null>(null)
  const [activeTab, setActiveTab] = useState("peaks")
  const [itemsRevision, setItemsRevision] = useState(0)

  async function uploadPhoto(file: File) {
    setPhotoBusy(true)
    setPhotoError(null)
    try {
      await api.uploadPhoto(file)
      setPhotoRevision((value) => value + 1)
      profile.retry()
      directory.retry()
    } catch (error) {
      setPhotoError(
        error instanceof Error ? error.message : "Could not upload your photo.",
      )
    } finally {
      setPhotoBusy(false)
    }
  }

  async function completeAssignment(assignment: MissionAssignment) {
    setCompletingId(assignment.id)
    setResetError(null)
    try {
      const completedAssignment = await api.completeAssignment(assignment.id)
      setSelectedMission(null)
      setRewardedMission(completedAssignment)
      assignments.retry()
      completed.retry()
      profile.retry()
      progress.retry()
      directory.retry()
      journeys.retry()
      featuredMasteries.retry()
      expeditions.retry()
      setBoardRevision((value) => value + 1)
      return null
    } catch (error) {
      const message =
        error instanceof Error
          ? error.message
          : "Could not complete the mission."
      setResetError(message)
      return message
    } finally {
      setCompletingId(null)
    }
  }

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
    <div className="dark mountain-page min-h-screen text-slate-100">
      <header className="border-b border-slate-800/80 bg-[#0b1426]">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center gap-x-6 gap-y-4 px-5 py-5 sm:px-8">
          <div className="flex items-center gap-3">
            <img
              src="/techsur-peaks-logo.png"
              alt=""
              className="h-10 w-auto object-contain"
            />
            <div>
              <p className="text-xl font-bold tracking-tight">
                TechSur <span className="text-cyan-300">Peaks</span>
              </p>
              <p className="text-[10px] font-semibold uppercase tracking-[0.22em] text-slate-500">
                Reach the summit
              </p>
            </div>
          </div>
          <nav aria-label="Explorer navigation" className="flex flex-wrap items-center gap-x-4 gap-y-2 text-sm text-slate-400 sm:gap-x-5">
            <button
              className={activeTab === "profile" ? "text-cyan-300" : "hover:text-slate-100"}
              aria-current={activeTab === "profile" ? "page" : undefined}
              onClick={() => setActiveTab("profile")}
            >
              Explorer Profile
            </button>
            <button
              className={activeTab === "directory" ? "text-cyan-300" : "hover:text-slate-100"}
              aria-current={activeTab === "directory" ? "page" : undefined}
              onClick={() => setActiveTab("directory")}
            >
              Leaderboard
            </button>
          </nav>
          <button
            className="ml-auto text-xs text-slate-400 hover:text-slate-100 hover:underline"
            onClick={onSignOut}
          >
            Sign out
          </button>
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-5 py-9 sm:px-8 sm:py-12">
        <div className="mb-8 grid items-start gap-6 lg:grid-cols-[minmax(0,1fr)_400px]">
          <div>
            <p className="mb-2 text-xs font-semibold uppercase tracking-[0.2em] text-cyan-400">
              Explore · Build · Ascend
            </p>
            <h1 className="text-3xl font-semibold tracking-tight sm:text-4xl">
              Your next journey starts here.
            </h1>
            <p className="mt-2 text-sm text-slate-400">
              Complete missions, build your skills, and make your way to the
              summit.
            </p>
          </div>
          <Status {...expeditions}>
            {expeditions.data && <OngoingExpeditions board={expeditions.data} explorerId={explorerId} onOpenMission={setSelectedMission} onChange={() => {
              expeditions.retry()
              assignments.retry()
            }} />}
          </Status>
        </div>
        <Tabs value={activeTab} onValueChange={(value) => { if (value) setActiveTab(value) }}>
          <TabsList className="h-auto w-full flex-wrap justify-start gap-2 bg-transparent p-0">
            <div className="flex flex-wrap items-center gap-1 rounded-lg bg-slate-900 p-1">
            <TabsTrigger className="flex-none px-4 py-2" value="peaks">
              Mission Board
            </TabsTrigger>
            <TabsTrigger className="flex-none px-4 py-2" value="journeys">
              Your Journeys
            </TabsTrigger>
            <TabsTrigger className="flex-none px-4 py-2" value="marketplace">
              Marketplace
            </TabsTrigger>
            </div>
            <span className="hidden flex-1 sm:block" />
            <TabsTrigger className="h-auto flex-none rounded-lg bg-slate-900 px-4 py-2" value="expeditions">
              Your Expeditions
            </TabsTrigger>
          </TabsList>
          <TabsContent value="peaks" className="mt-7">
            <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_320px]">
              <MissionBoard
                key={boardRevision}
                onOpenMission={setSelectedMission}
                expeditionBoard={expeditions.data}
                explorerId={explorerId}
                onExpeditionChanged={() => {
                  expeditions.retry()
                  assignments.retry()
                  completed.retry()
                  profile.retry()
                  progress.retry()
                  journeys.retry()
                  directory.retry()
                }}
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
              <aside className="space-y-5 lg:pt-[68px]">
                <Card className={panel}>
                  <CardHeader>
                    <CardTitle className="text-base">Your profile</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <Status {...profile}>
                      {profile.data && <Profile data={profile.data} />}
                    </Status>
                    {featuredMasteries.data && <div className="mt-4"><MasteryBadges masteries={featuredMasteries.data.filter((item) => item.explorerId === explorerId)} /></div>}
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
                    <CardDescription>Your current missions</CardDescription>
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
                        assignments.data?.filter((item) => item.mission.missionType === "Solo").length === 0
                          ? "No active missions yet."
                          : undefined
                      }
                    >
                      <div className="space-y-4">
                        {assignments.data?.filter((item) => item.mission.missionType === "Solo").map(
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
                                size="sm"
                                className="mt-3 mr-2"
                                disabled={
                                  resettingId !== null || completingId !== null
                                }
                                onClick={() => completeAssignment(assignment)}
                              >
                                {completingId === assignment.id
                                  ? "Completing..."
                                  : "Complete"}
                              </Button>
                              <Button
                                variant="outline"
                                size="sm"
                                className="mt-3"
                                disabled={
                                  resettingId !== null || completingId !== null
                                }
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
                <Status {...expeditions}>
                  {expeditions.data && <ActiveExpeditions board={expeditions.data} explorerId={explorerId} onView={() => setActiveTab("expeditions")} onChange={() => {
                    expeditions.retry()
                    assignments.retry()
                  }} />}
                </Status>
                <Card className={panel}>
                  <CardHeader>
                    <CardTitle className="text-base">
                      Completed Missions
                    </CardTitle>
                    <CardDescription>Your completed missions</CardDescription>
                  </CardHeader>
                  <CardContent>
                    <Status
                      {...completed}
                      empty={
                        completed.data?.filter((item) => item.mission.missionType === "Solo").length === 0 && !expeditions.data?.expeditions.some((item) => item.status === "APPROVED" && item.participants.some((p) => p.explorerId === explorerId))
                          ? "No completed missions yet."
                          : undefined
                      }
                    >
                      <div className="space-y-3">
                        {completed.data?.filter((item) => item.mission.missionType === "Solo").map((assignment) => (
                          <div
                            key={assignment.id}
                            className="border-b border-slate-800 pb-3 last:border-0"
                          >
                            <div className="flex items-center gap-2">
                              <p className="flex min-w-0 items-center gap-2 text-sm font-medium">
                                <CircleCheck
                                  aria-hidden="true"
                                  className="size-4 shrink-0 text-emerald-400"
                                />
                                {assignment.mission.title}
                              </p>
                              <Button
                                variant="ghost"
                                size="sm"
                                className="shrink-0 text-cyan-300"
                                aria-label={`View details for ${assignment.mission.title}`}
                                onClick={() =>
                                  setSelectedMission(assignment.mission.id)
                                }
                              >
                                <ArrowRight />
                              </Button>
                            </div>
                            <p className="mt-1 text-xs text-slate-400">
                              {assignment.approvedAt
                                ? new Date(
                                    assignment.approvedAt,
                                  ).toLocaleDateString()
                                : "Completed"}
                            </p>
                          </div>
                        ))}
                        {expeditions.data?.expeditions.filter((item) => item.status === "APPROVED" && item.participants.some((p) => p.explorerId === explorerId)).map((item) => <div key={`expedition-${item.missionId}`} className="flex items-center gap-2 text-sm"><CircleCheck className="size-4 text-emerald-400" />{item.title}</div>)}
                      </div>
                    </Status>
                  </CardContent>
                </Card>
              </aside>
            </div>
          </TabsContent>
          <TabsContent value="marketplace" className="mt-7">
            <MarketplacePage onPurchase={() => { profile.retry(); directory.retry(); setItemsRevision((value) => value + 1) }} />
          </TabsContent>
          <TabsContent value="expeditions" className="mt-7">
            <Status {...expeditions}>
              {expeditions.data && <Expeditions board={expeditions.data} explorerId={explorerId} onChange={(action) => {
                expeditions.retry()
                assignments.retry()
                if (action === "complete") {
                  completed.retry()
                  profile.retry()
                  progress.retry()
                  journeys.retry()
                  featuredMasteries.retry()
                  directory.retry()
                  setBoardRevision((value) => value + 1)
                }
              }} />}
            </Status>
          </TabsContent>
          <TabsContent value="journeys" className="mt-7">
            <section aria-labelledby="journeys-heading">
              <h2 id="journeys-heading" className="text-xl font-semibold">
                Your Journeys
              </h2>
              <p className="mt-1 mb-5 text-sm text-slate-400">
                Complete missions to build mastery and reach each summit.
              </p>
              <Status
                {...journeys}
                empty={
                  journeys.data?.length === 0
                    ? "No Journeys are available yet."
                    : undefined
                }
              >
                <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
                  {journeys.data
                    ?.slice()
                    .sort((a, b) => b.progressPercentage - a.progressPercentage)
                    .map((journey) => (
                      <JourneyCard key={journey.labelId} journey={journey} />
                    ))}
                </div>
              </Status>
            </section>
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
                        <div className="grid grid-cols-2 items-center gap-4">
                          <div className="min-w-0 space-y-5">
                            <Profile
                              data={profile.data}
                              photoRevision={photoRevision}
                            />
                            <div>
                              <label className="inline-block cursor-pointer rounded-md border border-slate-700 px-3 py-2 text-sm text-slate-200 hover:border-cyan-400">
                                {photoBusy
                                  ? "Uploading..."
                                  : "Upload profile photo"}
                                <input
                                  type="file"
                                  accept="image/jpeg,image/png"
                                  disabled={photoBusy}
                                  className="sr-only"
                                  onChange={(event) => {
                                    const file = event.currentTarget.files?.[0]
                                    event.currentTarget.value = ""
                                    if (file) void uploadPhoto(file)
                                  }}
                                />
                              </label>
                              <p className="mt-2 text-xs text-slate-500">
                                JPEG or PNG, up to 5 MB.
                              </p>
                            </div>
                          </div>
                          <div className="flex items-center justify-center">
                            <RankIcon
                              rank={profile.data.rank}
                              className="size-28"
                            />
                          </div>
                        </div>
                        {photoError && (
                          <p role="alert" className="text-sm text-rose-300">
                            {photoError}
                          </p>
                        )}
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
                  <Status {...featuredMasteries}>
                    <Status {...journeys}>
                      {featuredMasteries.data && journeys.data && <FeaturedMasteries
                        masteries={featuredMasteries.data.filter((item) => item.explorerId === explorerId)}
                        journeys={journeys.data}
                        loading={featuredMasteries.loading || journeys.loading}
                        onSaved={() => featuredMasteries.retry()}
                      />}
                    </Status>
                  </Status>
                </CardContent>
              </Card>
            </div>
            <MyItems revision={itemsRevision} />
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
                        <div className="flex items-center justify-between gap-3">
                        <div className="min-w-0 flex-1">
                          <Profile
                            data={explorer}
                            photoRevision={photoRevision}
                          />
                        </div>
                        <div className="shrink-0 text-right">
                          <p className="text-sm font-semibold text-cyan-300">{number(explorer.totalMiles)}</p>
                          <p className="text-xs text-slate-400">miles</p>
                        </div>
                        </div>
                        {featuredMasteries.data && featuredMasteries.data.some((item) => item.explorerId === explorer.id) && <div className="mt-3 border-t border-slate-800 pt-3"><MasteryBadges masteries={featuredMasteries.data.filter((item) => item.explorerId === explorer.id)} /></div>}
                      </CardContent>
                    </Card>
                  ))}
                </div>
              </Status>
            </section>
          </TabsContent>
        </Tabs>
      </main>
      {rewardedMission && (
        <MissionRewardDialog
          assignment={rewardedMission}
          onClose={() => setRewardedMission(null)}
        />
      )}
      {selectedMission !== null && (
        <MissionDetailsDialog
          key={selectedMission}
          id={selectedMission}
          expedition={expeditions.data?.expeditions.find((item) => item.missionId === selectedMission)}
          activeAssignment={assignments.data?.find(
            (assignment) => assignment.mission.id === selectedMission && assignment.mission.missionType === "Solo",
          )}
          completing={completingId !== null || resettingId !== null}
          onComplete={completeAssignment}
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
              <p className="mt-1 flex items-center gap-1.5 text-xs text-slate-400">
                Level {state.data.level} · {state.data.rank}{" "}
                <RankIcon rank={state.data.rank} />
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
