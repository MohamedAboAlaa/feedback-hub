"use client";

import Link from "next/link";
import {
  FormEvent,
  useCallback,
  useEffect,
  useMemo,
  useState
} from "react";
import {
  Edit3,
  ExternalLink,
  Loader2,
  MessageSquarePlus,
  Send,
  ThumbsUp,
  Trash2,
  User
} from "lucide-react";
import {
  useParams,
  useRouter
} from "next/navigation";
import { toast } from "sonner";
import {
  feedbackApi,
  projectsApi
} from "@/services/api";
import { useAuth } from "@/context/auth-context";
import {
  FeedbackResponse,
  FeedbackStatus,
  FeedbackType,
  ProjectResponse,
  ProjectStatus,
  VoteResponse
} from "@/types";
import {
  feedbackTypeLabel,
  formatDate,
  getErrorMessage,
  isFeedbackTerminal
} from "@/lib/utils";
import { PageLoader } from "@/components/ui/page-loader";
import { EmptyState } from "@/components/ui/empty-state";
import { ConfirmModal } from "@/components/ui/confirm-modal";
import { ResolveFeedbackModal } from "@/components/feedback/resolve-feedback-modal";
import { RejectFeedbackModal } from "@/components/feedback/reject-feedback-modal";
import { FeedbackStatusBadge } from "@/components/feedback/status-badge";
import { ProjectStatusBadge } from "@/components/projects/project-status-badge";

function isNotFoundError(error: unknown): boolean {
    const e = error as {
        status?: number;
        response?: { status?: number };
    } | undefined;

    const status = e?.response?.status ?? e?.status;
    if (status === 404) return true;

    return getErrorMessage(error)
        .toLowerCase()
        .includes("not found");
}

function isStatusConflictError(error: unknown): boolean {
    const e = error as {
        status?: number;
        response?: { status?: number };
    } | undefined;

    const status = e?.response?.status ?? e?.status;
    if (status === 409 || status === 400) return true;

    const message = getErrorMessage(error).toLowerCase();
    return (
        message.includes("only open") ||
        message.includes("cannot delete feedback when status") ||
        message.includes("status is")
    );
}

const FEEDBACK_TYPES: FeedbackType[] = [
  "BUG",
  "UI_UX",
  "FEATURE_REQUEST",
  "PERFORMANCE",
  "GENERAL"
];

const FEEDBACK_STATUSES: FeedbackStatus[] = [
  "OPEN",
  "IN_PROGRESS",
  "RESOLVED",
  "REJECTED"
];

const PROJECT_STATUSES: ProjectStatus[] = [
  "ACTIVE",
  "COMPLETED",
  "ARCHIVED"
];

export default function ProjectDetailPage() {
  const params =
      useParams<{ publicId: string }>();

  const router = useRouter();

  const projectPublicId =
      params.publicId;

  const {
    user,
    refreshUser
  } = useAuth();

  const [votingFeedbackId, setVotingFeedbackId] = useState<string | null>(null);

  const [
    project,
    setProject
  ] = useState<ProjectResponse | null>(null);

  const [
    feedbacks,
    setFeedbacks
  ] = useState<FeedbackResponse[]>([]);

  const [
    feedbackFilter,
    setFeedbackFilter
  ] = useState<
      FeedbackStatus | "ALL"
  >("ALL");

  const [
    loading,
    setLoading
  ] = useState(true);

  const [
    submitting,
    setSubmitting
  ] = useState(false);

  const [
    changingStatusId,
    setChangingStatusId
  ] = useState<string | null>(null);

  const [
    resolveTarget,
    setResolveTarget
  ] = useState<FeedbackResponse | null>(null);

  const [
    resolveLoading,
    setResolveLoading
  ] = useState(false);

  const [
    rejectTarget,
    setRejectTarget
  ] = useState<FeedbackResponse | null>(null);

  const [
    rejectLoading,
    setRejectLoading
  ] = useState(false);

  const [
      deleteFeedbackTarget,
      setDeleteFeedbackTarget
  ] = useState<FeedbackResponse | null>(null);

  const [
      deletingFeedback,
      setDeletingFeedback
  ] = useState(false);

  const [
    deletingProject,
    setDeletingProject
  ] = useState(false);

  const [form, setForm] =
      useState({
        title: "",
        description: "",
        feedbackType:
            "BUG" as FeedbackType
      });

  const isOwner =
      useMemo(
          () =>
              Boolean(
                  user?.publicId &&
                  project?.developer?.publicId &&
                  user.publicId ===
                  project.developer.publicId
              ),
          [
            user?.publicId,
            project?.developer?.publicId
          ]
      );

  const loadProject =
      useCallback(async () => {
        const result =
            await projectsApi.getProjectByPublicId(
                projectPublicId
            );

        setProject(result);
      }, [projectPublicId]);

  const loadFeedbacks =
      useCallback(async () => {
        const response =
            await feedbackApi.getFeedbacksByProject(
                projectPublicId,
                {
                  page: 0,
                  size: 100,
                  sort: ["createdAt,desc"],
                  ...(feedbackFilter !== "ALL"
                      ? {
                        status:
                        feedbackFilter
                      }
                      : {})
                }
            );

        setFeedbacks(
            response.content ?? []
        );
      }, [
        projectPublicId,
        feedbackFilter
      ]);

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true);

        await Promise.all([
          loadProject(),
          loadFeedbacks()
        ]);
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
    loadProject,
    loadFeedbacks
  ]);

  const submitFeedback = async (
      event: FormEvent
  ) => {
    event.preventDefault();

    if (isOwner) {
      toast.error(
          "Developers cannot submit feedback on their own projects."
      );
      return;
    }

    const title =
        form.title.trim();

    const description =
        form.description.trim();

    if (
        title.length < 3 ||
        title.length > 150
    ) {
      toast.error(
          "Feedback title must be between 3 and 150 characters."
      );
      return;
    }

    if (description.length < 10) {
      toast.error(
          "Feedback description must contain at least 10 characters."
      );
      return;
    }

    try {
      setSubmitting(true);

      await feedbackApi.createFeedback(
          projectPublicId,
          {
            title,
            description,
            feedbackType:
            form.feedbackType
          }
      );

      setForm({
        title: "",
        description: "",
        feedbackType: "BUG"
      });

      toast.success(
          "Feedback submitted successfully."
      );

      await loadFeedbacks();
    } catch (error) {
      toast.error(
          getErrorMessage(error)
      );
    } finally {
      setSubmitting(false);
    }
  };

  const executeStatusChange =
      async (
          feedback: FeedbackResponse,
          status: FeedbackStatus
      ) => {
        if (!feedback.publicId) {
          return;
        }

        if (
            isFeedbackTerminal(
                feedback.status
            )
        ) {
          toast.error(
              "This feedback is locked and cannot be changed."
          );
          return;
        }

        try {
          setChangingStatusId(
              feedback.publicId
          );

            const updated =
                await feedbackApi.updateFeedbackStatus(
                    feedback.publicId,
                    {
                        feedbackStatus: status,
                        rejectionReason: null
                    }
                );

          setFeedbacks((current) =>
              current.map((item) =>
                  item.publicId ===
                  feedback.publicId
                      ? updated
                      : item
              )
          );

          toast.success(
              "Feedback status updated."
          );
        } catch (error) {
          toast.error(
              getErrorMessage(error)
          );
          if (isNotFoundError(error)) {
              await loadFeedbacks();
          }
        } finally {
          setChangingStatusId(null);
        }
      };

  const requestStatusChange = (
      feedback: FeedbackResponse,
      status: FeedbackStatus
  ) => {
    if (
        isFeedbackTerminal(
            feedback.status
        )
    ) {
      toast.error(
          "This feedback is permanently locked."
      );
      return;
    }

    if (
        status === feedback.status
    ) {
      return;
    }

    if (
        status === "RESOLVED"
    ) {
      setResolveTarget(feedback);
      return;
    }

    if (
        status === "REJECTED"
    ) {
      setRejectTarget(feedback);
      return;
    }

    executeStatusChange(
        feedback,
        status
    );
  };

  const confirmResolve =
      async () => {
        if (
            !resolveTarget?.publicId ||
            isFeedbackTerminal(
                resolveTarget.status
            )
        ) {
          setResolveTarget(null);
          return;
        }

        try {
          setResolveLoading(true);

            const updated =
                await feedbackApi.updateFeedbackStatus(
                    resolveTarget.publicId,
                    {
                        feedbackStatus: "RESOLVED",
                        rejectionReason: null
                    }
                );

          setFeedbacks((current) =>
              current.map((item) =>
                  item.publicId ===
                  resolveTarget.publicId
                      ? updated
                      : item
              )
          );

          setResolveTarget(null);

          await refreshUser();

          toast.success(
              "Feedback resolved. The tester has been awarded +10 points."
          );
        } catch (error) {
          toast.error(
              getErrorMessage(error)
          );
          if (isNotFoundError(error)) {
              setResolveTarget(null);
              await loadFeedbacks();
          }
        } finally {
          setResolveLoading(false);
        }
      };

    const confirmReject =
        async (reason: string) => {
            if (
                !rejectTarget?.publicId ||
                isFeedbackTerminal(
                    rejectTarget.status
                )
            ) {
                setRejectTarget(null);
                return;
            }

            try {
                setRejectLoading(true);

                const updated =
                    await feedbackApi.updateFeedbackStatus(
                        rejectTarget.publicId,
                        {
                            feedbackStatus: "REJECTED",
                            rejectionReason: reason
                        }
                    );

                setFeedbacks((current) =>
                    current.map((item) =>
                        item.publicId ===
                        rejectTarget.publicId
                            ? updated
                            : item
                    )
                );

                setRejectTarget(null);

                toast.success(
                    "Feedback rejected."
                );
            } catch (error) {
                toast.error(
                    getErrorMessage(error)
                );
                if (isNotFoundError(error)) {
                    setRejectTarget(null);
                    await loadFeedbacks();
                }
            } finally {
                setRejectLoading(false);
            }
        };

    const deleteFeedbackFromCard =
        async () => {
            if (
                !deleteFeedbackTarget?.publicId ||
                deleteFeedbackTarget.status !== "OPEN"
            ) {
                setDeleteFeedbackTarget(null);
                return;
            }

            try {
                setDeletingFeedback(true);

                await feedbackApi.deleteFeedback(
                    deleteFeedbackTarget.publicId
                );

                setFeedbacks((current) =>
                    current.filter(
                        (item) =>
                            item.publicId !==
                            deleteFeedbackTarget.publicId
                    )
                );

                setDeleteFeedbackTarget(null);

                toast.success("Feedback deleted.");
            } catch (error) {
                toast.error(getErrorMessage(error));

                setDeleteFeedbackTarget(null);

                if (
                    isNotFoundError(error) ||
                    isStatusConflictError(error)
                ) {
                    await loadFeedbacks();
                }
            } finally {
                setDeletingFeedback(false);
            }
        };

    const toggleVote =
        async (feedback: FeedbackResponse) => {
            if (!feedback.publicId) return;

            try {
                setVotingFeedbackId(feedback.publicId);

                const result =
                    await feedbackApi.toggleFeedbackVote(
                        feedback.publicId
                    );

                setFeedbacks((current) =>
                    current.map((item) =>
                        item.publicId === feedback.publicId
                            ? {
                                ...item,
                                votesCount: result.votesCount,
                                votedByCurrentUser: result.voted
                            }
                            : item
                    )
                );
            } catch (error) {
                toast.error(getErrorMessage(error));
            } finally {
                setVotingFeedbackId(null);
            }
        };

    const updateProjectStatus =
      async (
          status: ProjectStatus
      ) => {
        if (
            !project?.publicId ||
            status === project.status
        ) {
          return;
        }

        try {
          const updated =
              await projectsApi.updateProjectStatus(
                  project.publicId,
                  status
              );

          setProject(updated);

          toast.success(
              "Project status updated."
          );
        } catch (error) {
          toast.error(
              getErrorMessage(error)
          );
        }
      };

  if (loading) {
    return <PageLoader />;
  }

  if (!project) {
    return (
        <EmptyState
            title="Project not found"
            description="The requested project could not be loaded."
        />
    );
  }

  return (
      <div className="mx-auto max-w-6xl space-y-8">
        <section className="rounded-3xl border border-slate-200 bg-white p-6 sm:p-8">
          <div className="flex flex-col justify-between gap-7 lg:flex-row">
            <div className="min-w-0">
              <div className="flex flex-wrap items-center gap-3">
                <ProjectStatusBadge
                    status={project.status}
                />

                <span className="text-sm text-slate-400">
                {formatDate(
                    project.createdAt
                )}
              </span>
              </div>

              <h1 className="mt-5 break-words text-3xl font-black">
                {project.title}
              </h1>

              <p className="mt-4 max-w-3xl whitespace-pre-wrap leading-7 text-slate-600">
                {project.description}
              </p>

              <div className="mt-6 flex flex-wrap items-center gap-4 text-sm">
                {project.developer?.publicId ? (
                    <Link
                        href={`/users/${project.developer.publicId}`}
                        className="inline-flex items-center gap-2 font-semibold text-slate-600 transition hover:text-indigo-600"
                    >
                      <User size={17} />
                      {project.developer.fullName ??
                          "Developer"}
                    </Link>
                ) : (
                    <span className="inline-flex items-center gap-2 text-slate-500">
                  <User size={17} />
                  Unknown Developer
                </span>
                )}
              </div>
            </div>

            <div className="flex h-fit flex-wrap gap-3">
              {project.liveUrl && (
                  <a
                      href={project.liveUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-3 text-sm font-bold text-white transition hover:bg-indigo-700"
                  >
                    Open Live App
                    <ExternalLink size={17} />
                  </a>
              )}

              {isOwner &&
                  project.publicId && (
                      <Link
                          href={`/projects/${project.publicId}/edit`}
                          className="inline-flex items-center gap-2 rounded-xl border border-slate-300 px-5 py-3 text-sm font-bold text-slate-700 transition hover:bg-slate-50"
                      >
                        <Edit3 size={17} />
                        Edit
                      </Link>
                  )}
            </div>
          </div>

          {isOwner && (
              <div className="mt-7 flex flex-col gap-4 border-t border-slate-100 pt-6 sm:flex-row sm:items-end sm:justify-between">
                <div>
                  <label className="mb-2 block text-sm font-bold">
                    Project Status
                  </label>

                  <select
                      value={
                          project.status ??
                          "ACTIVE"
                      }
                      onChange={(event) =>
                          updateProjectStatus(
                              event.target
                                  .value as ProjectStatus
                          )
                      }
                      className="rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-sm"
                  >
                    {PROJECT_STATUSES.map(
                        (status) => (
                            <option
                                key={status}
                                value={status}
                            >
                              {status}
                            </option>
                        )
                    )}
                  </select>
                </div>
              </div>
          )}
        </section>

        {!isOwner && (
            <section className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8">
              <div className="flex items-start gap-3">
            <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
              <MessageSquarePlus
                  size={21}
              />
            </span>

                <div>
                  <h2 className="text-xl font-black">
                    Submit Feedback
                  </h2>

                  <p className="mt-1 text-sm text-slate-500">
                    Share a useful bug report,
                    suggestion or observation.
                  </p>
                </div>
              </div>

              <form
                  onSubmit={submitFeedback}
                  className="mt-6 space-y-5"
              >
                <div className="grid gap-5 md:grid-cols-[1fr_230px]">
                  <div>
                    <label className="mb-2 block text-sm font-bold">
                      Title
                    </label>

                    <input
                        maxLength={150}
                        value={form.title}
                        onChange={(event) =>
                            setForm(
                                (previous) => ({
                                  ...previous,
                                  title:
                                  event.target
                                      .value
                                })
                            )
                        }
                        className="w-full rounded-xl border border-slate-300 px-4 py-3"
                        placeholder="Short feedback title"
                    />
                  </div>

                  <div>
                    <label className="mb-2 block text-sm font-bold">
                      Type
                    </label>

                    <select
                        value={
                          form.feedbackType
                        }
                        onChange={(event) =>
                            setForm(
                                (previous) => ({
                                  ...previous,
                                  feedbackType:
                                      event.target
                                          .value as FeedbackType
                                })
                            )
                        }
                        className="w-full rounded-xl border border-slate-300 px-4 py-3"
                    >
                      {FEEDBACK_TYPES.map(
                          (type) => (
                              <option
                                  key={type}
                                  value={type}
                              >
                                {feedbackTypeLabel(
                                    type
                                )}
                              </option>
                          )
                      )}
                    </select>
                  </div>
                </div>

                <div>
                  <label className="mb-2 block text-sm font-bold">
                    Description
                  </label>

                  <textarea
                      rows={6}
                      value={
                        form.description
                      }
                      onChange={(event) =>
                          setForm(
                              (previous) => ({
                                ...previous,
                                description:
                                event.target
                                    .value
                              })
                          )
                      }
                      className="w-full resize-none rounded-xl border border-slate-300 px-4 py-3"
                      placeholder="Describe what you found and how it can be reproduced or improved..."
                  />
                </div>

                <button
                    type="submit"
                    disabled={submitting}
                    className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-3 text-sm font-bold text-white transition hover:bg-indigo-700 disabled:opacity-60"
                >
                  {submitting ? (
                      <Loader2
                          size={18}
                          className="animate-spin"
                      />
                  ) : (
                      <Send size={18} />
                  )}

                  Submit Feedback
                </button>
              </form>
            </section>
        )}

        {isOwner && (
            <div className="rounded-2xl border border-indigo-200 bg-indigo-50 p-5 text-sm leading-6 text-indigo-800">
              You own this project, so feedback
              submission is disabled. You can manage
              submitted feedback statuses below.
            </div>
        )}

        <section>
          <div className="mb-5 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
            <div>
              <h2 className="text-2xl font-black">
                Project Feedback
              </h2>

              <p className="mt-1 text-slate-500">
                Feedback returned by this
                project&apos;s feedback endpoint.
              </p>
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold uppercase tracking-wider text-slate-400">
                Filter status
              </label>

              <select
                  value={feedbackFilter}
                  onChange={(event) =>
                      setFeedbackFilter(
                          event.target.value as
                              | FeedbackStatus
                              | "ALL"
                      )
                  }
                  className="rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-sm"
              >
                <option value="ALL">
                  All
                </option>

                {FEEDBACK_STATUSES.map(
                    (status) => (
                        <option
                            key={status}
                            value={status}
                        >
                          {status}
                        </option>
                    )
                )}
              </select>
            </div>
          </div>

          {feedbacks.length === 0 ? (
              <EmptyState
                  title="No feedback"
                  description="No feedback matches the current project and status filter."
              />
          ) : (
              <div className="space-y-4">
                {feedbacks.map(
                    (feedback) => {
                      const locked =
                          isFeedbackTerminal(
                              feedback.status
                          );

                      const changing =
                          changingStatusId ===
                          feedback.publicId;

                      const isTester = Boolean(
                          user?.publicId &&
                          feedback.tester?.publicId &&
                          user.publicId === feedback.tester.publicId
                      );

                        const canDelete =
                            isTester && feedback.status === "OPEN";

                        const voting =
                            votingFeedbackId === feedback.publicId;

                        const votingLocked =
                            feedback.status === "RESOLVED" ||
                            feedback.status === "REJECTED";

                        const canVote =
                            !isOwner && !votingLocked;

                      return (
                          <article
                              key={
                                feedback.publicId
                              }
                              className={`rounded-2xl border bg-white p-5 ${
                                  locked
                                      ? "border-emerald-200"
                                      : "border-slate-200"
                              }`}
                          >
                            <div className="flex flex-col justify-between gap-5 lg:flex-row">
                              <div className="min-w-0 flex-1">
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

                                {feedback.publicId ? (
                                    <Link
                                        href={`/feedbacks/${feedback.publicId}`}
                                        className="mt-4 inline-block text-lg font-black text-slate-950 transition hover:text-indigo-600"
                                    >
                                      {feedback.title}
                                    </Link>
                                ) : (
                                    <h3 className="mt-4 text-lg font-black">
                                      {feedback.title}
                                    </h3>
                                )}

                                <p className="mt-2 whitespace-pre-wrap text-sm leading-6 text-slate-600">
                                  {
                                    feedback.description
                                  }
                                </p>

                                  {feedback.status === "REJECTED" && feedback.rejectionReason && (
                                      <p className="mt-3 whitespace-pre-wrap rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm italic text-red-700">
                                          Rejection reason: {feedback.rejectionReason}
                                      </p>
                                  )}

                                <div className="mt-5 flex flex-wrap gap-x-4 gap-y-2 text-xs text-slate-400">
                                  {feedback.tester
                                      ?.publicId ? (
                                      <Link
                                          href={`/users/${feedback.tester.publicId}`}
                                          className="font-semibold transition hover:text-indigo-600"
                                      >
                                        By{" "}
                                        {feedback
                                                .tester
                                                .fullName ??
                                            "Tester"}
                                      </Link>
                                  ) : (
                                      <span>
                              By{" "}
                                        {feedback
                                                .tester
                                                ?.fullName ??
                                            "Unknown Tester"}
                            </span>
                                  )}

                                  <span>
                            {formatDate(
                                feedback.createdAt
                            )}
                          </span>
                            {canVote && (
                                <button
                                    type="button"
                                    onClick={() => toggleVote(feedback)}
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

                            {!canVote && (feedback.votesCount ?? 0) > 0 && (
                                <span className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-500">
                                <ThumbsUp size={14} /> {feedback.votesCount}
                                </span>
                                    )}
                                </div>
                              </div>

                              {isOwner && (
                                  <div className="w-full lg:w-56">
                                    {locked ? (
                                        <div
                                            className={`rounded-2xl border bg-white p-5 ${
                                                feedback.status === "REJECTED"
                                                    ? "border-red-200"
                                                    : locked
                                                        ? "border-emerald-200"
                                                        : "border-slate-200"
                                            }`}
                                        >
                                            This feedback is permanently{" "}
                                            {feedback.status === "REJECTED" ? "rejected" : "resolved"} and
                                            cannot be changed.
                                        </div>
                                    ) : (
                                        <>
                                          <label className="mb-2 block text-xs font-bold uppercase tracking-wider text-slate-400">
                                            Change status
                                          </label>

                                          <select
                                              disabled={
                                                  changing ||
                                                  locked
                                              }
                                              value={
                                                  feedback.status ??
                                                  "OPEN"
                                              }
                                              onChange={(
                                                  event
                                              ) =>
                                                  requestStatusChange(
                                                      feedback,
                                                      event
                                                          .target
                                                          .value as FeedbackStatus
                                                  )
                                              }
                                              className="w-full rounded-xl border border-slate-300 bg-white px-3 py-2.5 text-sm disabled:cursor-not-allowed disabled:bg-slate-100 disabled:opacity-60"
                                          >
                                            {FEEDBACK_STATUSES.map(
                                                (
                                                    status
                                                ) => (
                                                    <option
                                                        key={
                                                          status
                                                        }
                                                        value={
                                                          status
                                                        }
                                                    >
                                                      {
                                                        status
                                                      }
                                                    </option>
                                                )
                                            )}
                                          </select>

                                          {changing && (
                                              <p className="mt-2 text-xs text-slate-400">
                                                Updating...
                                              </p>
                                          )}
                                        </>
                                    )}
                                  </div>
                              )}
                                {!isOwner && canDelete && (
                                    <div className="w-full lg:w-56">
                                        <button
                                            type="button"
                                            onClick={() =>
                                                setDeleteFeedbackTarget(feedback)
                                            }
                                            className="inline-flex w-full items-center justify-center gap-2 rounded-xl border border-red-200 px-4 py-2.5 text-sm font-bold text-red-600 transition hover:bg-red-50"
                                        >
                                            <Trash2 size={17} />
                                            Delete
                                        </button>
                                    </div>
                                )}
                            </div>
                          </article>
                      );
                    }
                )}
              </div>
          )}
        </section>

        <ResolveFeedbackModal
            open={
                resolveTarget !== null
            }
            loading={resolveLoading}
            onCancel={() => {
              if (!resolveLoading) {
                setResolveTarget(null);
              }
            }}
            onConfirm={confirmResolve}
        />

        <RejectFeedbackModal
            open={
                rejectTarget !== null
            }
            loading={rejectLoading}
            onCancel={() => {
              if (!rejectLoading) {
                setRejectTarget(null);
              }
            }}
            onConfirm={confirmReject}
        />
          <ConfirmModal
              open={deleteFeedbackTarget !== null}
              loading={deletingFeedback}
              destructive
              title="Delete Feedback"
              message="Are you sure you want to delete this feedback? This action cannot be undone."
              confirmLabel="Delete Feedback"
              onCancel={() => {
                  if (!deletingFeedback) {
                      setDeleteFeedbackTarget(null);
                  }
              }}
              onConfirm={deleteFeedbackFromCard}
          />
      </div>
  );
}