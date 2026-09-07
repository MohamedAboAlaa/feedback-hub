"use client";

import Link from "next/link";
import {
  FormEvent,
  useEffect,
  useState
} from "react";
import {
  Loader2,
  UserPlus
} from "lucide-react";
import { useRouter } from "next/navigation";
import { toast } from "sonner";
import { authApi } from "@/services/api";
import { useAuth } from "@/context/auth-context";
import { getErrorMessage } from "@/lib/utils";

export default function RegisterPage() {
  const router = useRouter();

  const {
    login,
    token,
    loading
  } = useAuth();

  const [form, setForm] =
    useState({
      fullName: "",
      email: "",
      password: ""
    });

  const [submitting, setSubmitting] =
    useState(false);

  useEffect(() => {
    if (!loading && token) {
      router.replace("/dashboard");
    }
  }, [loading, token, router]);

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

    if (
      form.fullName.trim().length < 2 ||
      form.fullName.trim().length > 100
    ) {
      toast.error(
        "Full name must be between 2 and 100 characters."
      );
      return;
    }

    if (
      !form.email.trim() ||
      form.email.length > 255
    ) {
      toast.error(
        "Please enter a valid email."
      );
      return;
    }

    if (
      form.password.length < 8 ||
      form.password.length > 100
    ) {
      toast.error(
        "Password must be between 8 and 100 characters."
      );
      return;
    }

    try {
      setSubmitting(true);

      const response =
        await authApi.register({
          fullName:
            form.fullName.trim(),
          email:
            form.email.trim(),
          password:
            form.password
        });

      await login(response);

      toast.success(
        "Account created successfully."
      );

      router.replace("/dashboard");
    } catch (error) {
      toast.error(
        getErrorMessage(error)
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="w-full max-w-md rounded-3xl border border-slate-200 bg-white p-7 shadow-xl shadow-slate-200/60 sm:p-9">
      <div className="text-center">
        <div className="text-2xl font-black">
          Feedback
          <span className="text-indigo-600">
            Hub
          </span>
        </div>

        <h1 className="mt-7 text-3xl font-black tracking-tight">
          Create account
        </h1>

        <p className="mt-2 text-sm text-slate-500">
          Join developers and testers.
        </p>
      </div>

      <form
        onSubmit={handleSubmit}
        className="mt-8 space-y-5"
      >
        <div>
          <label className="mb-2 block text-sm font-semibold">
            Full name
          </label>

          <input
            value={form.fullName}
            maxLength={100}
            onChange={(event) =>
              update(
                "fullName",
                event.target.value
              )
            }
            placeholder="Your full name"
            className="w-full rounded-xl border border-slate-300 px-4 py-3"
          />
        </div>

        <div>
          <label className="mb-2 block text-sm font-semibold">
            Email
          </label>

          <input
            type="email"
            maxLength={255}
            value={form.email}
            onChange={(event) =>
              update(
                "email",
                event.target.value
              )
            }
            placeholder="you@example.com"
            className="w-full rounded-xl border border-slate-300 px-4 py-3"
          />
        </div>

        <div>
          <label className="mb-2 block text-sm font-semibold">
            Password
          </label>

          <input
            type="password"
            minLength={8}
            maxLength={100}
            value={form.password}
            onChange={(event) =>
              update(
                "password",
                event.target.value
              )
            }
            placeholder="Minimum 8 characters"
            className="w-full rounded-xl border border-slate-300 px-4 py-3"
          />
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="flex w-full items-center justify-center gap-2 rounded-xl bg-indigo-600 py-3 font-bold text-white transition hover:bg-indigo-700 disabled:opacity-60"
        >
          {submitting ? (
            <Loader2
              size={18}
              className="animate-spin"
            />
          ) : (
            <UserPlus size={18} />
          )}

          {submitting
            ? "Creating account..."
            : "Create account"}
        </button>
      </form>

      <p className="mt-7 text-center text-sm text-slate-500">
        Already have an account?{" "}
        <Link
          href="/login"
          className="font-bold text-indigo-600 hover:underline"
        >
          Sign in
        </Link>
      </p>
    </section>
  );
}
