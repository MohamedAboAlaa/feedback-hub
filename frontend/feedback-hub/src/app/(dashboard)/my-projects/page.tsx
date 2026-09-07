"use client";

import Link from "next/link";
import {
  useEffect,
  useState
} from "react";
import { PlusCircle } from "lucide-react";
import { toast } from "sonner";
import { useAuth } from "@/context/auth-context";
import { projectsApi } from "@/services/api";
import {
  PageMetadata,
  ProjectResponse
} from "@/types";
import { getErrorMessage } from "@/lib/utils";
import { ProjectCard } from "@/components/projects/project-card";
import { Pagination } from "@/components/pagination";
import { EmptyState } from "@/components/ui/empty-state";
import { PageLoader } from "@/components/ui/page-loader";

export default function MyProjectsPage() {
  const { user } = useAuth();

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
      if (!user?.publicId) {
        return;
      }

      try {
        setLoading(true);

        const response =
          await projectsApi.getProjectsByDeveloper(
            user.publicId,
            {
              page,
              size: 12,
              sort: ["createdAt,desc"]
            }
          );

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
  }, [
    user?.publicId,
    page
  ]);

  return (
    <div>
      <header className="mb-8 flex flex-col justify-between gap-5 sm:flex-row sm:items-end">
        <div>
          <p className="text-sm font-bold uppercase tracking-wider text-indigo-600">
            Developer
          </p>

          <h1 className="mt-2 text-3xl font-black">
            My Projects
          </h1>

          <p className="mt-2 text-slate-500">
            Projects associated with your
            developer public ID.
          </p>
        </div>

        <Link
          href="/projects/new"
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-indigo-600 px-5 py-3 text-sm font-bold text-white transition hover:bg-indigo-700"
        >
          <PlusCircle size={18} />
          New Project
        </Link>
      </header>

      {loading ? (
        <PageLoader />
      ) : projects.length === 0 ? (
        <EmptyState
          title="No projects yet"
          description="Create your first project to start collecting feedback."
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
