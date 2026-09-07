import Link from "next/link";
import {
  ArrowRight,
  ExternalLink,
  FolderKanban,
  User
} from "lucide-react";
import { ProjectResponse } from "@/types";
import { formatDate } from "@/lib/utils";
import { ProjectStatusBadge } from "@/components/projects/project-status-badge";

export function ProjectCard({
  project
}: {
  project: ProjectResponse;
}) {
  return (
    <article className="flex h-full flex-col rounded-2xl border border-slate-200 bg-white p-5 transition hover:-translate-y-0.5 hover:border-indigo-200 hover:shadow-lg">
      <div className="flex items-start justify-between gap-3">
        <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
          <FolderKanban size={21} />
        </span>

        <ProjectStatusBadge
          status={project.status}
        />
      </div>

      <h2 className="mt-5 text-lg font-bold text-slate-950">
        {project.title ?? "Untitled Project"}
      </h2>

      <p className="mt-2 line-clamp-3 flex-1 text-sm leading-6 text-slate-600">
        {project.description ??
          "No description available."}
      </p>

      <div className="mt-5 border-t border-slate-100 pt-4">
        {project.developer?.publicId ? (
          <Link
            href={`/users/${project.developer.publicId}`}
            className="inline-flex items-center gap-2 text-sm text-slate-500 transition hover:text-indigo-600"
          >
            <User size={15} />
            {project.developer.fullName ??
              "Unknown Developer"}
          </Link>
        ) : (
          <span className="inline-flex items-center gap-2 text-sm text-slate-500">
            <User size={15} />
            Unknown Developer
          </span>
        )}

        <div className="mt-4 flex items-center justify-between gap-3">
          <span className="text-xs text-slate-400">
            {formatDate(project.createdAt)}
          </span>

          <div className="flex items-center gap-2">
            {project.liveUrl && (
              <a
                href={project.liveUrl}
                target="_blank"
                rel="noopener noreferrer"
                title="Open live application"
                className="rounded-lg border border-slate-200 p-2 text-slate-500 transition hover:border-indigo-200 hover:text-indigo-600"
              >
                <ExternalLink size={16} />
              </a>
            )}

            {project.publicId && (
              <Link
                href={`/projects/${project.publicId}`}
                className="inline-flex items-center gap-1 rounded-lg bg-indigo-600 px-3 py-2 text-xs font-bold text-white transition hover:bg-indigo-700"
              >
                View
                <ArrowRight size={14} />
              </Link>
            )}
          </div>
        </div>
      </div>
    </article>
  );
}
