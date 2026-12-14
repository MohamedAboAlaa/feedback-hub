"use client";

import Link from "next/link";
import {
  useEffect,
  useState
} from "react";
import {
  ArrowLeft,
  Loader2,
  ThumbsUp,
  Trash2
} from "lucide-react";
import {
  useParams,
  useRouter
} from "next/navigation";
import { toast } from "sonner";
import { feedbackApi } from "@/services/api";
import { useAuth } from "@/context/auth-context";
import { FeedbackResponse } from "@/types";
import {
  feedbackTypeLabel,
  formatDate,
  getErrorMessage,
  isFeedbackTerminal
} from "@/lib/utils";
import { FeedbackStatusBadge } from "@/components/feedback/status-badge";
import { ConfirmModal } from "@/components/ui/confirm-modal";
import { PageLoader } from "@/components/ui/page-loader";
import { EmptyState } from "@/components/ui/empty-state";

export default function FeedbackDetailPage() {
  const params =
    useParams<{ publicId: string }>();

  const router = useRouter();
  const { user } = useAuth();

  const [voting, setVoting] = useState(false);

  const publicId =
    params.publicId;

  const [
    feedback,
    setFeedback
  ] = useState<FeedbackResponse | null>(null);

  const [
    loading,
    setLoading
  ] = useState(true);

  const [
    deleteOpen,
    setDeleteOpen
  ] = useState(false);

  const [
    deleting,
    setDeleting
  ] = useState(false);

  useEffect(() => {
    const load = async () => {
      try {
        const result =
          await feedbackApi.getFeedbackByPublicId(
            publicId
          );

        setFeedback(result);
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

  const toggleVote = async () => {
    if (!feedback?.publicId) return;
    try {
      setVoting(true);
      const result = await feedbackApi.toggleFeedbackVote(feedback.publicId);
      setFeedback((current) =>
          current
              ? {
                ...current,
                votesCount: result.votesCount,
                votedByCurrentUser: result.voted
              }
              : current
      );
    } catch (error) {
      toast.error(getErrorMessage(error));
    } finally {
      setVoting(false);
    }
  };

  const deleteFeedback =
    async () => {
      if (!feedback?.publicId) {
        return;
      }

      if (feedback.status !== "OPEN") {
        toast.error(
            "Only feedback with OPEN status can be deleted."
        );
        setDeleteOpen(false);
        return;
      }

      try {
        setDeleting(true);

        await feedbackApi.deleteFeedback(
          feedback.publicId
        );

        toast.success(
          "Feedback deleted."
        );

        router.replace(
          "/my-feedback"
        );
      } catch (error) {
        toast.error(
          getErrorMessage(error)
        );
      } finally {
        setDeleting(false);
      }
    };

  if (loading) {
    return <PageLoader />;
  }

  if (!feedback) {
    return (
      <EmptyState
        title="Feedback not found"
        description="The requested feedback could not be loaded."
      />
    );
  }

  const testerOwnsFeedback =
    Boolean(
      user?.publicId &&
      feedback.tester?.publicId &&
      user.publicId ===
        feedback.tester.publicId
    );

  const locked =
    isFeedbackTerminal(
      feedback.status
    );

  const canTesterDelete =
      testerOwnsFeedback &&
      feedback.status === "OPEN";

  return (
    <div className="mx-auto max-w-4xl">
      <Link
        href={
          feedback.projectPublicId
            ? `/projects/${feedback.projectPublicId}`
            : "/my-feedback"
        }
        className="mb-6 inline-flex items-center gap-1 text-sm font-bold text-slate-500 transition hover:text-indigo-600"
      >
        <ArrowLeft size={17} />
        Back
      </Link>

      <article className="rounded-3xl border border-slate-200 bg-white p-6 sm:p-8">
        <div className="flex flex-wrap items-center gap-2">
          <span className="rounded-full bg-violet-50 px-3 py-1 text-xs font-bold text-violet-700">
            {feedbackTypeLabel(
              feedback.feedbackType
            )}
          </span>

          <FeedbackStatusBadge
            status={feedback.status}
          />

          {!locked && (
              <button
                  type="button"
                  onClick={toggleVote}
                  disabled={voting}
                  aria-pressed={feedback.votedByCurrentUser ?? false}
                  className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 text-xs font-bold transition disabled:opacity-60 ${
                      feedback.votedByCurrentUser
                          ? "border-indigo-300 bg-indigo-50 text-indigo-700"
                          : "border-slate-300 bg-white text-slate-600 hover:bg-slate-50"
                  }`}
              >
                {voting ? (
                    <Loader2 size={14} className="animate-spin" />
                ) : (
                    <ThumbsUp size={14} />
                )}
                {feedback.votesCount ?? 0}
              </button>
          )}

        </div>

        <h1 className="mt-5 text-3xl font-black">
          {feedback.title}
        </h1>

        <p className="mt-4 whitespace-pre-wrap leading-7 text-slate-600">
          {feedback.description}
        </p>

        {feedback.status === "REJECTED" && feedback.rejectionReason && (
            <div className="mt-5 rounded-xl border border-red-200 bg-red-50 px-4 py-3">
              <p className="text-xs font-bold uppercase tracking-wider text-red-700">
                Rejection reason
              </p>
              <p className="mt-1 whitespace-pre-wrap text-sm leading-6 text-red-800">
                {feedback.rejectionReason}
              </p>
            </div>
        )}

        <div className="mt-7 grid gap-4 border-t border-slate-100 pt-6 text-sm sm:grid-cols-2">
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-slate-400">
              Project
            </p>

            {feedback.projectPublicId ? (
              <Link
                href={`/projects/${feedback.projectPublicId}`}
                className="mt-1 inline-block font-bold text-indigo-600"
              >
                {feedback.projectTitle ??
                  feedback.projectPublicId}
              </Link>
            ) : (
              <p className="mt-1">
                {feedback.projectTitle ??
                  "Unknown"}
              </p>
            )}
          </div>

          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-slate-400">
              Tester
            </p>

            {feedback.tester
              ?.publicId ? (
              <Link
                href={`/users/${feedback.tester.publicId}`}
                className="mt-1 inline-block font-bold text-indigo-600"
              >
                {feedback.tester
                  .fullName ??
                  feedback.tester
                    .publicId}
              </Link>
            ) : (
              <p className="mt-1">
                {feedback.tester
                  ?.fullName ??
                  "Unknown"}
              </p>
            )}
          </div>

          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-slate-400">
              Created
            </p>

            <p className="mt-1 font-semibold">
              {formatDate(
                feedback.createdAt
              )}
            </p>
          </div>
        </div>

        {locked && (
            <div
                className={`mt-7 rounded-xl border p-4 text-sm font-medium leading-6 ${
                    feedback.status === "REJECTED"
                        ? "border-red-200 bg-red-50 text-red-800"
                        : "border-emerald-200 bg-emerald-50 text-emerald-800"
                }`}
            >
              This feedback is{" "}
              {feedback.status === "REJECTED" ? "REJECTED" : "RESOLVED"} and
              permanently locked. Status changes and deletion controls are disabled.
            </div>
        )}

        {canTesterDelete && (
            <div className="mt-7 border-t border-slate-100 pt-6">
              <button
                  type="button"
                  onClick={() => setDeleteOpen(true)}
                  className="inline-flex items-center gap-2 rounded-xl border border-red-200 px-4 py-2.5 text-sm font-bold text-red-600 transition hover:bg-red-50"
              >
                <Trash2 size={17} />
                Delete Feedback
              </button>
            </div>
        )}

      </article>

      <ConfirmModal
          open={deleteOpen}
          loading={deleting}
          destructive
          title="Delete Feedback"
          message="Are you sure you want to delete this feedback? This action cannot be undone."
          confirmLabel="Delete Feedback"
          onCancel={() => {
            if (!deleting) setDeleteOpen(false);
          }}
          onConfirm={deleteFeedback}
      />
    </div>
  );
}
