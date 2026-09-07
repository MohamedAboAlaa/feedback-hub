"use client";

import {
  FormEvent,
  useState
} from "react";
import {
  Loader2,
  PlusCircle
} from "lucide-react";
import { useRouter } from "next/navigation";
import { toast } from "sonner";
import { projectsApi } from "@/services/api";
import { getErrorMessage } from "@/lib/utils";

export default function CreateProjectPage() {
  const router = useRouter();

  const [form, setForm] =
    useState({
      title: "",
      description: "",
      liveUrl: ""
    });

  const [
    submitting,
    setSubmitting
  ] = useState(false);

  const update = (
    key: keyof typeof form,
    value: string
  ) => {
    setForm((previous) => ({
      ...previous,
      [key]: value
    }));
  };

  const handleSubmit = async (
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
        "Description must be at least 10 characters."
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

      const project =
        await projectsApi.createProject({
          title,
          description,
          liveUrl
        });

      toast.success(
        "Project created successfully."
      );

      if (project.publicId) {
        router.push(
          `/projects/${project.publicId}`
        );
      } else {
        router.push("/my-projects");
      }
    } catch (error) {
      toast.error(
        getErrorMessage(error)
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="mx-auto max-w-3xl">
      <header className="mb-8">
        <p className="text-sm font-bold uppercase tracking-wider text-indigo-600">
          Developer
        </p>

        <h1 className="mt-2 text-3xl font-black">
          Create Project
        </h1>

        <p className="mt-2 text-slate-500">
          Publish an application for community
          testing.
        </p>
      </header>

      <form
        onSubmit={handleSubmit}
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
            placeholder="Project title"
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
            placeholder="Describe your project and what testers should focus on..."
          />
        </div>

        <div>
          <label className="mb-2 block text-sm font-bold">
            Live URL
          </label>

          <input
            type="url"
            value={form.liveUrl}
            onChange={(event) =>
              update(
                "liveUrl",
                event.target.value
              )
            }
            className="w-full rounded-xl border border-slate-300 px-4 py-3"
            placeholder="https://example.com"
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
              <PlusCircle size={18} />
            )}

            Create Project
          </button>
        </div>
      </form>
    </div>
  );
}
