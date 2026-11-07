
import { useState } from "react"

import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Progress } from "@/components/ui/progress"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog"
import {
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger,
} from "@/components/ui/tabs"

function App() {
  const [progress, setProgress] = useState(35)

  return (
    <div className="min-h-screen bg-slate-950 px-6 py-12 text-white">
      <div className="mx-auto max-w-4xl space-y-8">

        {/* Page heading */}
        <div className="space-y-2">
          <h1 className="text-4xl font-bold">TechSur Tracks</h1>
          <p className="text-slate-400">
            Explore learning tracks, complete missions, and earn rewards.
          </p>
        </div>

        {/* Tabs */}
        <Tabs defaultValue="tracks">
          <TabsList>
            <TabsTrigger value="tracks">Tracks</TabsTrigger>
            <TabsTrigger value="profile">Traveler Profile</TabsTrigger>
          </TabsList>

          <TabsContent value="tracks" className="mt-6">
            <Card>
              <CardHeader>
                <div className="flex items-center justify-between gap-3">
                  <CardTitle>AI Engineering Track</CardTitle>
                  <Badge>Intermediate</Badge>
                </div>
                <CardDescription>
                  Build practical AI applications and intelligent agents.
                </CardDescription>
              </CardHeader>

              <CardContent className="space-y-6">
                {/* Progress */}
                <div className="space-y-2">
                  <div className="flex justify-between text-sm">
                    <span>Track Progress</span>
                    <span>{progress}%</span>
                  </div>
                  <Progress value={progress} />
                </div>

                {/* Buttons */}
                <div className="flex flex-wrap gap-3">
                  <Button
                    onClick={() =>
                      setProgress((previous) =>
                        Math.min(previous + 10, 100)
                      )
                    }
                  >
                    Complete Mission
                  </Button>

                  <Button
                    variant="outline"
                    onClick={() => setProgress(0)}
                  >
                    Reset Progress
                  </Button>
                </div>

                {/* Dialog */}
                <Dialog>
                  <DialogTrigger
                    render={<Button variant="secondary" />}
                  >
                    View Mission Details
                  </DialogTrigger>

                  <DialogContent>
                    <DialogHeader>
                      <DialogTitle>
                        Build Your First AI Agent
                      </DialogTitle>
                      <DialogDescription>
                        Learn how to create an AI agent that can
                        interact with tools and complete tasks.
                      </DialogDescription>
                    </DialogHeader>

                    <div className="space-y-3">
                      <Badge variant="secondary">
                        +150 Miles
                      </Badge>
                      <p className="text-sm text-muted-foreground">
                        This is a prototype mission. Later, we'll
                        load real missions from our Spring Boot API.
                      </p>
                    </div>
                  </DialogContent>
                </Dialog>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="profile" className="mt-6">
            <Card>
              <CardHeader>
                <CardTitle>Traveler Profile</CardTitle>
                <CardDescription>
                  Your learning journey at TechSur.
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <Badge variant="secondary">Explorer</Badge>
                <p>AI Engineering Progress: {progress}%</p>
                <Progress value={progress} />
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      </div>
    </div>
  )
}

export default App
