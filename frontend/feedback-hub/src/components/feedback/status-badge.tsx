import { Lock } from "lucide-react";
import { FeedbackStatus } from "@/types";
import {
  feedbackStatusLabel,
  isFeedbackTerminal
} from "@/lib/utils";

export function FeedbackStatusBadge({
  status
}: {
  status?: FeedbackStatus;
}) {
  if (isFeedbackTerminal(status)) {
    return (
      <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-100 px-3 py-1 text-xs font-bold text-emerald-800">
        <Lock size={12} />
        Resolved (Locked)
      </span>
    );
  }

  const classes: Record<FeedbackStatus, string> = {
    OPEN: "bg-blue-50 text-blue-700",
    IN_PROGRESS: "bg-amber-50 text-amber-700",
    RESOLVED: "bg-emerald-100 text-emerald-800",
    CLOSED: "bg-slate-100 text-slate-700",
    REJECTED: "bg-red-50 text-red-700"
  };

  return (
    <span
      className={`inline-flex rounded-full px-3 py-1 text-xs font-bold ${
        status
          ? classes[status]
          : "bg-slate-100 text-slate-600"
      }`}
    >
      {feedbackStatusLabel(status)}
    </span>
  );
}
