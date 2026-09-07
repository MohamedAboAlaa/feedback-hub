"use client";

import Link from "next/link";
import {
  Award,
  FolderKanban,
  MessageSquareText,
  Shield,
  User
} from "lucide-react";
import {
  useEffect,
  useState
} from "react";
import { useParams } from "next/navigation";
import { toast } from "sonner";
import {
  feedbackApi,
  projectsApi,
  usersApi
} from "@/services/api";
import {
  FeedbackResponse,
  ProjectResponse,
  UserPublicResponse
} from "@/types";
import {
  formatDate,
  getErrorMessage
} from "@/lib/utils";
import { ProjectCard } from "@/components/projects/project-card";
import { FeedbackStatusBadge } from "@/components/feedback/status-badge";
import { PageLoader } from "@/components/ui/page-loader";

export default function PublicUserPage() {
  const params =
    useParams<{ publicId: string }>();

  const publicId =
    params.publicId;

  const [
    profile,
    setProfile
  ] = useState<UserPublicResponse | null>(
    null
  );

  const [
    projects,
    setProjects
  ] = useState<ProjectResponse[]>([]);

  const [
    feedbacks,
    setFeedbacks
  ] = useState<FeedbackResponse[]>([]);

  const [loading, setLoading] =
    useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const [
          userResult,
          projectsResult,
          feedbackResult
        ] = await Promise.all([
          usersApi.getUserByPublicId(
            publicId
          ),
          projectsApi.getProjectsByDeveloper(
            publicId,
            {
              page: 0,
              size: 6,
              sort: ["createdAt,desc"]
            }
          ),
          feedbackApi.getFeedbacksByTester(
            publicId,
            {
              page: 0,
              size: 6,
              sort: ["createdAt,desc"]
            }
          )
        ]);

        setProfile(userResult);

        setProjects(
          projectsResult.content ?? []
        );

        setFeedbacks(
          feedbackResult.content ?? []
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
  }, [publicId]);

  if (loading) {
    return <PageLoader />;
  }

  if (!profile) {
    return (
      <div className="rounded-2xl bg-white p-10 text-center text-slate-500">
        User not found.
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-6xl space-y-8">
      <section className="rounded-3xl border border-slate-200 bg-white p-7">
        <div className="flex flex-col gap-5 sm:flex-row sm:items-center">
          <span className="flex h-20 w-20 items-center justify-center rounded-3xl bg-indigo-100 text-indigo-700">
            <User size={34} />
          </span>

          <div>
            <h1 className="text-3xl font-black">
              {profile.fullName ??
                "User"}
            </h1>

            <p className="mt-1 text-sm text-slate-400">
              {profile.publicId}
            </p>

            <div className="mt-4 flex flex-wrap gap-3">
              <span className="inline-flex items-center gap-2 rounded-full bg-slate-100 px-3 py-1.5 text-xs font-bold text-slate-700">
                <Shield size={14} />
                {profile.role}
              </span>

              <span className="inline-flex items-center gap-2 rounded-full bg-amber-50 px-3 py-1.5 text-xs font-bold text-amber-700">
                <Award size={14} />
                {profile.points ?? 0}
                {" "}points
              </span>
            </div>
          </div>
        </div>
      </section>

      <section>
        <div className="mb-5 flex items-center gap-2">
          <FolderKanban
            className="text-indigo-600"
            size={22}
          />

          <h2 className="text-2xl font-black">
            Projects
          </h2>
        </div>

        {projects.length > 0 ? (
          <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
            {projects.map(
              (project) => (
                <ProjectCard
                  key={project.publicId}
                  project={project}
                />
              )
            )}
          </div>
        ) : (
          <p className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500">
            No projects returned for this user.
          </p>
        )}
      </section>

      <section>
        <div className="mb-5 flex items-center gap-2">
          <MessageSquareText
            className="text-indigo-600"
            size={22}
          />

          <h2 className="text-2xl font-black">
            Recent Feedback
          </h2>
        </div>

        <div className="space-y-4">
          {feedbacks.map(
            (feedback) => (
              <article
                key={
                  feedback.publicId
                }
                className="rounded-2xl border border-slate-200 bg-white p-5"
              >
                <div className="flex flex-col justify-between gap-4 sm:flex-row">
                  <div>
                    <h3 className="font-black">
                      {feedback.title}
                    </h3>

                    <p className="mt-1 text-sm text-slate-500">
                      {feedback.projectTitle ??
                        feedback.projectPublicId}
                    </p>

                    <p className="mt-2 text-xs text-slate-400">
                      {formatDate(
                        feedback.createdAt
                      )}
                    </p>
                  </div>

                  <div className="flex items-center gap-3">
                    <FeedbackStatusBadge
                      status={
                        feedback.status
                      }
                    />

                    {feedback.publicId && (
                      <Link
                        href={`/feedbacks/${feedback.publicId}`}
                        className="text-sm font-bold text-indigo-600"
                      >
                        View
                      </Link>
                    )}
                  </div>
                </div>
              </article>
            )
          )}

          {feedbacks.length === 0 && (
            <p className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500">
              No feedback returned for this user.
            </p>
          )}
        </div>
      </section>
    </div>
  );
}
