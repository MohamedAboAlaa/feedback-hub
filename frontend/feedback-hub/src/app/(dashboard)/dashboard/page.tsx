"use client";

import Link from "next/link";
import {
  useEffect,
  useState
} from "react";
import {
  ArrowRight,
  FolderKanban,
  MessageSquareText,
  PlusCircle,
  Trophy
} from "lucide-react";
import { toast } from "sonner";
import { useAuth } from "@/context/auth-context";
import {
  feedbackApi,
  projectsApi
} from "@/services/api";
import {
  FeedbackResponse,
  ProjectResponse
} from "@/types";
import { getErrorMessage } from "@/lib/utils";
import { PageLoader } from "@/components/ui/page-loader";

export default function DashboardPage() {
  const { user } = useAuth();

  const [
    projects,
    setProjects
  ] = useState<ProjectResponse[]>([]);

  const [
    feedbacks,
    setFeedbacks
  ] = useState<FeedbackResponse[]>([]);

  const [
    myProjectsCount,
    setMyProjectsCount
  ] = useState(0);

  const [loading, setLoading] =
    useState(true);

  useEffect(() => {
    const load = async () => {
      if (!user?.publicId) {
        return;
      }

      try {
        const [
          activeProjects,
          testerFeedback,
          developerProjects
        ] = await Promise.all([
          projectsApi.getActiveProjects({
            page: 0,
            size: 5,
            sort: ["createdAt,desc"]
          }),
          feedbackApi.getFeedbacksByTester(
            user.publicId,
            {
              page: 0,
              size: 5,
              sort: ["createdAt,desc"]
            }
          ),
          projectsApi.getProjectsByDeveloper(
            user.publicId,
            {
              page: 0,
              size: 1
            }
          )
        ]);

        setProjects(
          activeProjects.content ?? []
        );

        setFeedbacks(
          testerFeedback.content ?? []
        );

        setMyProjectsCount(
          developerProjects.page
            ?.totalElements ?? 0
        );
      } catch (error) {
        toast.error(
          getErrorMessage(error)
        );
      } finally {
        setLoading(false);
      }
    };

    load();
  }, [user?.publicId]);

  if (loading) {
    return <PageLoader />;
  }

  const resolvedCount =
    feedbacks.filter(
      (feedback) =>
        feedback.status === "RESOLVED"
    ).length;

  return (
    <div className="space-y-8">
      <section className="overflow-hidden rounded-3xl bg-gradient-to-br from-indigo-600 to-violet-700 p-7 text-white sm:p-10">
        <p className="text-sm font-semibold text-indigo-100">
          Welcome back
        </p>

        <h1 className="mt-2 text-3xl font-black sm:text-4xl">
          {user?.fullName ??
            "Feedback Hub User"} 👋
        </h1>

        <p className="mt-4 max-w-2xl leading-7 text-indigo-100">
          Publish your projects, explore
          community applications and submit
          useful feedback.
        </p>

        <div className="mt-7 flex flex-wrap gap-3">
          <Link
            href="/projects"
            className="rounded-xl bg-white px-5 py-3 text-sm font-bold text-indigo-700 transition hover:bg-indigo-50"
          >
            Explore Projects
          </Link>

          <Link
            href="/projects/new"
            className="inline-flex items-center gap-2 rounded-xl border border-white/30 px-5 py-3 text-sm font-bold transition hover:bg-white/10"
          >
            <PlusCircle size={18} />
            Create Project
          </Link>
        </div>
      </section>

      <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          label="My Projects"
          value={myProjectsCount}
          icon={<FolderKanban size={21} />}
        />

        <StatCard
          label="Recent Feedback"
          value={feedbacks.length}
          icon={<MessageSquareText size={21} />}
        />

        <StatCard
          label="Recent Resolved"
          value={resolvedCount}
          icon={<Trophy size={21} />}
        />

        <StatCard
          label="Points"
          value={user?.points ?? 0}
          icon={<Trophy size={21} />}
        />
      </section>

      <section className="overflow-hidden rounded-2xl border border-slate-200 bg-white">
        <div className="flex items-center justify-between border-b border-slate-100 p-5">
          <div>
            <h2 className="font-bold">
              Active Projects
            </h2>

            <p className="mt-1 text-sm text-slate-500">
              Recently available projects.
            </p>
          </div>

          <Link
            href="/projects"
            className="inline-flex items-center gap-1 text-sm font-bold text-indigo-600"
          >
            View all
            <ArrowRight size={16} />
          </Link>
        </div>

        <div className="divide-y divide-slate-100">
          {projects.map((project) => (
            <Link
              key={project.publicId}
              href={`/projects/${project.publicId}`}
              className="block p-5 transition hover:bg-slate-50"
            >
              <div className="flex items-center justify-between gap-5">
                <div className="min-w-0">
                  <h3 className="truncate font-bold">
                    {project.title}
                  </h3>

                  <p className="mt-1 line-clamp-1 text-sm text-slate-500">
                    {project.description}
                  </p>
                </div>

                <ArrowRight
                  size={18}
                  className="shrink-0 text-slate-400"
                />
              </div>
            </Link>
          ))}

          {projects.length === 0 && (
            <p className="p-8 text-center text-sm text-slate-500">
              No active projects are currently
              available.
            </p>
          )}
        </div>
      </section>
    </div>
  );
}

function StatCard({
  label,
  value,
  icon
}: {
  label: string;
  value: number;
  icon: React.ReactNode;
}) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5">
      <div className="flex items-center justify-between text-indigo-600">
        <span className="text-sm font-medium text-slate-500">
          {label}
        </span>

        {icon}
      </div>

      <p className="mt-4 text-3xl font-black">
        {value}
      </p>
    </div>
  );
}
