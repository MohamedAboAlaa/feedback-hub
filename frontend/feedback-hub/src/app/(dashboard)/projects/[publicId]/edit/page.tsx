"use client";

import {
  FormEvent,
  useEffect,
  useState
} from "react";
import {
  Loader2,
  Save
} from "lucide-react";
import {
  useParams,
  useRouter
} from "next/navigation";
import { toast } from "sonner";
import { projectsApi } from "@/services/api";
import { useAuth } from "@/context/auth-context";
import { getErrorMessage } from "@/lib/utils";
import { PageLoader } from "@/components/ui/page-loader";

export default function EditProjectPage() {
  const params =
    useParams<{ publicId: string }>();

  const router = useRouter();
  const { user } = useAuth();

  const publicId =
    params.publicId;

  const [form, setForm] =
    useState({
      title: "",
      description: "",
      liveUrl: ""
    });

  const [loading, setLoading] =
    useState(true);

  const [
    submitting,
    setSubmitting
  ] = useState(false);

  useEffect(() => {
    const load = async () => {
      try {
        const project =
          await projectsApi.getProjectByPublicId(
            publicId
          );

        if (
          user?.publicId &&
          project.developer?.publicId &&
          user.publicId !==
            project.developer.publicId
        ) {
          toast.error(
            "Only the project owner can edit this project."
          );

          router.replace(
            `/projects/${publicId}`
          );

          return;
        }

        setForm({
          title:
            project.title ?? "",
          description:
            project.description ?? "",
          liveUrl:
            project.liveUrl ?? ""
        });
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
    publicId,
    router,
    user?.publicId
  ]);

  const update = (
    key: keyof typeof form,
    value: string
  ) => {
    setForm((previous) => ({
      ...previous,
      [key]: value
    }));
  };

  const submit = async (
    event: FormEvent
  ) => {
    event.preventDefault();

    const title =
      form.title.trim();

    const description =
      form.description.trim();

    const liveUrl =
      form.liveUrl.trim();

    if (
      title.length < 3 ||
      title.length > 100
    ) {
      toast.error(
        "Title must be between 3 and 100 characters."
      );
      return;
    }

    if (description.length < 10) {
      toast.error(
        "Description must contain at least 10 characters."
      );
      return;
    }

    if (!liveUrl) {
      toast.error(
        "Live URL is required."
      );
      return;
    }

    try {
      new URL(liveUrl);
    } catch {
      toast.error(
        "Please enter a valid live URL."
      );
      return;
    }

    try {
      setSubmitting(true);

      await projectsApi.updateProject(
        publicId,
        {
          title,
          description,
          liveUrl
        }
      );

      toast.success(
        "Project updated successfully."
      );

      router.push(
        `/projects/${publicId}`
      );
    } catch (error) {
      toast.error(
        getErrorMessage(error)
      );
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <PageLoader />;
  }

  return (
    <div className="mx-auto max-w-3xl">
      <header className="mb-8">
        <p className="text-sm font-bold uppercase tracking-wider text-indigo-600">
          Project Management
        </p>

        <h1 className="mt-2 text-3xl font-black">
          Edit Project
        </h1>
      </header>

      <form
        onSubmit={submit}
        className="space-y-6 rounded-2xl border border-slate-200 bg-white p-6 sm:p-8"
      >
        <div>
          <label className="mb-2 block text-sm font-bold">
            Title
          </label>

          <input
            maxLength={100}
            value={form.title}
            onChange={(event) =>
              update(
                "title",
                event.target.value
              )
            }
            className="w-full rounded-xl border border-slate-300 px-4 py-3"
          />
        </div>

        <div>
          <label className="mb-2 block text-sm font-bold">
            Description
          </label>

          <textarea
            rows={7}
            value={form.description}
            onChange={(event) =>
              update(
                "description",
                event.target.value
              )
            }
            className="w-full resize-none rounded-xl border border-slate-300 px-4 py-3"
          />
        </div>

        <div>
          <label className="mb-2 block text-sm font-bold">
            Live URL
          </label>

          <input
            value={form.liveUrl}
            onChange={(event) =>
              update(
                "liveUrl",
                event.target.value
              )
            }
            className="w-full rounded-xl border border-slate-300 px-4 py-3"
          />
        </div>

        <div className="flex justify-end gap-3 border-t border-slate-100 pt-6">
          <button
            type="button"
            onClick={() =>
              router.back()
            }
            className="rounded-xl px-5 py-3 text-sm font-bold text-slate-600 transition hover:bg-slate-100"
          >
            Cancel
          </button>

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
              <Save size={18} />
            )}

            Save Changes
          </button>
        </div>
      </form>
    </div>
  );
}
