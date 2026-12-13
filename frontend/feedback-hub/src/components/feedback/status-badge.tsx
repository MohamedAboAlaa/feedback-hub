import { FeedbackStatus } from "@/types";

interface FeedbackStatusBadgeProps {
  status: FeedbackStatus | null | undefined;
  className?: string;
}

const STATUS_CONFIG: Record<
    FeedbackStatus,
    { label: string; classes: string }
> = {
  OPEN: {
    label: "Open",
    classes: "bg-amber-50 text-amber-700 border-amber-200"
  },
  IN_PROGRESS: {
    label: "In Progress",
    classes: "bg-blue-50 text-blue-700 border-blue-200"
  },
  RESOLVED: {
    label: "Resolved (Locked)",
    classes: "bg-emerald-50 text-emerald-700 border-emerald-200"
  },
  REJECTED: {
    label: "Rejected (Locked)",
    classes: "bg-red-50 text-red-700 border-red-200"
  }
};

export function FeedbackStatusBadge({
                                      status,
                                      className
                                    }: FeedbackStatusBadgeProps) {
  const config = status
      ? STATUS_CONFIG[status]
      : undefined;

  if (!config) {
    return null;
  }

  return (
      <span
          className={[
            "inline-flex items-center rounded-full border px-3 py-1 text-xs font-bold",
            config.classes,
            className ?? ""
          ]
              .filter(Boolean)
              .join(" ")}
      >
      {config.label}
    </span>
  );
}