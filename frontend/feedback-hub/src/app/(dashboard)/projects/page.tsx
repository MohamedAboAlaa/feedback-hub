"use client";

import {
  useEffect,
  useMemo,
  useState
} from "react";
import { Search } from "lucide-react";
import { toast } from "sonner";
import { projectsApi } from "@/services/api";
import {
  PageMetadata,
  ProjectResponse
} from "@/types";
import { getErrorMessage } from "@/lib/utils";
import { ProjectCard } from "@/components/projects/project-card";
import { Pagination } from "@/components/pagination";
import { PageLoader } from "@/components/ui/page-loader";
import { EmptyState } from "@/components/ui/empty-state";

export default function ProjectsPage() {
  const [
    projects,
    setProjects
  ] = useState<ProjectResponse[]>([]);

  const [
    pageMetadata,
    setPageMetadata
  ] = useState<PageMetadata>();

  const [page, setPage] =
    useState(0);

  const [query, setQuery] =
    useState("");

  const [loading, setLoading] =
    useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true);

        const response =
          await projectsApi.getActiveProjects({
            page,
            size: 12,
            sort: ["createdAt,desc"]
          });

        setProjects(
          response.content ?? []
        );

        setPageMetadata(response.page);
      } catch (error) {
        toast.error(
          getErrorMessage(error)
        );
      } finally {
        setLoading(false);
      }
    };

    load();
  }, [page]);

  const filtered =
    useMemo(() => {
      const normalized =
        query.trim().toLowerCase();

      if (!normalized) {
        return projects;
      }

      return projects.filter(
        (project) =>
          [
            project.title,
            project.description,
            project.developer?.fullName
          ]
            .filter(Boolean)
            .some((value) =>
              String(value)
                .toLowerCase()
                .includes(normalized)
            )
      );
    }, [projects, query]);

  return (
    <div>
      <header className="mb-8">
        <p className="text-sm font-bold uppercase tracking-wider text-indigo-600">
          Community
        </p>

        <h1 className="mt-2 text-3xl font-black">
          Explore Active Projects
        </h1>

        <p className="mt-2 text-slate-500">
          Browse active projects available for
          testing and feedback.
        </p>
      </header>

      <div className="relative mb-7">
        <Search
          size={19}
          className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
        />

        <input
          value={query}
          onChange={(event) =>
            setQuery(event.target.value)
          }
          placeholder="Search this page..."
          className="w-full rounded-xl border border-slate-300 bg-white py-3 pl-11 pr-4"
        />
      </div>

      {loading ? (
        <PageLoader />
      ) : filtered.length === 0 ? (
        <EmptyState
          title="No projects found"
          description="There are no active projects matching the current search."
        />
      ) : (
        <>
          <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
            {filtered.map(
              (project) => (
                <ProjectCard
                  key={project.publicId}
                  project={project}
                />
              )
            )}
          </div>

          <Pagination
            page={pageMetadata}
            onPageChange={setPage}
          />
        </>
      )}
    </div>
  );
}
