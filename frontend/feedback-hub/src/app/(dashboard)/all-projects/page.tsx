"use client";

import {
  useEffect,
  useState
} from "react";
import { toast } from "sonner";
import {
  PageMetadata,
  ProjectResponse
} from "@/types";
import { projectsApi } from "@/services/api";
import { getErrorMessage } from "@/lib/utils";
import { ProjectCard } from "@/components/projects/project-card";
import { Pagination } from "@/components/pagination";
import { PageLoader } from "@/components/ui/page-loader";
import { EmptyState } from "@/components/ui/empty-state";

export default function AllProjectsPage() {
  const [
    projects,
    setProjects
  ] = useState<ProjectResponse[]>([]);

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
      try {
        setLoading(true);

        const response =
          await projectsApi.getAllProjects({
            page,
            size: 12,
            sort: ["createdAt,desc"]
          });

        setProjects(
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
  }, [page]);

  return (
    <div>
      <header className="mb-8">
        <p className="text-sm font-bold uppercase tracking-wider text-indigo-600">
          Project Management
        </p>

        <h1 className="mt-2 text-3xl font-black">
          All Projects
        </h1>

        <p className="mt-2 text-slate-500">
          Shows projects returned by the
          backend&apos;s all-projects endpoint,
          including non-active states when your
          account is authorized to access them.
        </p>
      </header>

      {loading ? (
        <PageLoader />
      ) : projects.length === 0 ? (
        <EmptyState
          title="No projects"
          description="The backend returned no projects for this request."
        />
      ) : (
        <>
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

          <Pagination
            page={metadata}
            onPageChange={setPage}
          />
        </>
      )}
    </div>
  );
}
