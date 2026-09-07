import { ProjectStatus } from "@/types";
import { projectStatusLabel } from "@/lib/utils";

export function ProjectStatusBadge({
  status
}: {
  status?: ProjectStatus;
}) {
  const classes: Record<ProjectStatus, string> = {
    ACTIVE: "bg-emerald-50 text-emerald-700",
    COMPLETED: "bg-blue-50 text-blue-700",
    ARCHIVED: "bg-slate-100 text-slate-600"
  };

  return (
    <span
      className={`inline-flex rounded-full px-3 py-1 text-xs font-bold ${
        status
          ? classes[status]
          : "bg-slate-100 text-slate-600"
      }`}
    >
      {projectStatusLabel(status)}
    </span>
  );
}
