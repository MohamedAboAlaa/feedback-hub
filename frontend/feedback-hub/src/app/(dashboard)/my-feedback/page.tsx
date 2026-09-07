"use client";

import Link from "next/link";
import {
  useEffect,
  useState
} from "react";
import { ArrowRight } from "lucide-react";
import { toast } from "sonner";
import { useAuth } from "@/context/auth-context";
import { feedbackApi } from "@/services/api";
import {
  FeedbackResponse,
  PageMetadata
} from "@/types";
import {
  feedbackTypeLabel,
  formatDate,
  getErrorMessage
} from "@/lib/utils";
import { FeedbackStatusBadge } from "@/components/feedback/status-badge";
import { Pagination } from "@/components/pagination";
import { EmptyState } from "@/components/ui/empty-state";
import { PageLoader } from "@/components/ui/page-loader";

export default function MyFeedbackPage() {
  const { user } = useAuth();

  const [
    feedbacks,
    setFeedbacks
  ] = useState<FeedbackResponse[]>([]);

  const [
    metadata,
    setMetadata
  ] = useState<PageMetadata>();

  const [page, setPage] =
    useState(0);

  const [loading, setLoading] =
    useState(true);

  useEffect(() => {
    const load = async () => {
      if (!user?.publicId) {
        return;
      }

      try {
        setLoading(true);

        const response =
          await feedbackApi.getFeedbacksByTester(
            user.publicId,
            {
              page,
              size: 12,
              sort: ["createdAt,desc"]
            }
          );

        setFeedbacks(
          response.content ?? []
        );

        setMetadata(response.page);
      } catch (error) {
        toast.error(
          getErrorMessage(error)
        );
      } finally {
        setLoading(false);
      }
    };

    load();
  }, [
    user?.publicId,
    page
  ]);

  return (
    <div>
      <header className="mb-8">
        <p className="text-sm font-bold uppercase tracking-wider text-indigo-600">
          Tester
        </p>

        <h1 className="mt-2 text-3xl font-black">
          My Feedback
        </h1>

        <p className="mt-2 text-slate-500">
          Feedback submitted using your tester
          public ID.
        </p>
      </header>

      {loading ? (
        <PageLoader />
      ) : feedbacks.length === 0 ? (
        <EmptyState
          title="No feedback submitted"
          description="Explore projects and submit your first piece of feedback."
        />
      ) : (
        <>
          <div className="space-y-4">
            {feedbacks.map(
              (feedback) => (
                <article
                  key={
                    feedback.publicId
                  }
                  className="rounded-2xl border border-slate-200 bg-white p-5"
                >
                  <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="rounded-full bg-violet-50 px-3 py-1 text-xs font-bold text-violet-700">
                          {feedbackTypeLabel(
                            feedback.feedbackType
                          )}
                        </span>

                        <FeedbackStatusBadge
                          status={
                            feedback.status
                          }
                        />
                      </div>

                      <h2 className="mt-3 font-black">
                        {feedback.title}
                      </h2>

                      <p className="mt-1 text-sm text-slate-500">
                        {feedback.projectTitle ??
                          feedback.projectPublicId ??
                          "Unknown project"}
                      </p>

                      <p className="mt-2 text-xs text-slate-400">
                        {formatDate(
                          feedback.createdAt
                        )}
                      </p>
                    </div>

                    {feedback.publicId && (
                      <Link
                        href={`/feedbacks/${feedback.publicId}`}
                        className="inline-flex items-center justify-center gap-1 rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-bold text-slate-700 transition hover:bg-slate-50"
                      >
                        Details
                        <ArrowRight size={16} />
                      </Link>
                    )}
                  </div>
                </article>
              )
            )}
          </div>

          <Pagination
            page={metadata}
            onPageChange={setPage}
          />
        </>
      )}
    </div>
  );
}
