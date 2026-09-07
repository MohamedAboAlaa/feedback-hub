"use client";

import Link from "next/link";
import {
  FormEvent,
  Suspense,
  useEffect,
  useState
} from "react";
import {
  Loader2,
  LogIn
} from "lucide-react";
import {
  useRouter,
  useSearchParams
} from "next/navigation";
import { toast } from "sonner";
import { authApi } from "@/services/api";
import { useAuth } from "@/context/auth-context";
import { getErrorMessage } from "@/lib/utils";

function LoginFormContent() {
  const router = useRouter();
  const searchParams = useSearchParams();

  const {
    login,
    token,
    loading
  } = useAuth();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!loading && token) {
      router.replace("/dashboard");
    }
  }, [loading, token, router]);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();

    if (!email.trim()) {
      toast.error("Email is required.");
      return;
    }

    if (!password) {
      toast.error("Password is required.");
      return;
    }

    try {
      setSubmitting(true);

      const response = await authApi.login({
        email: email.trim(),
        password
      });

      await login(response);

      toast.success("Signed in successfully.");

      const next = searchParams.get("next");

      router.replace(
        next &&
        next.startsWith("/") &&
        !next.startsWith("//")
          ? next
          : "/dashboard"
      );
    } catch (error) {
      toast.error(getErrorMessage(error));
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
          Welcome back
        </h1>

        <p className="mt-2 text-sm text-slate-500">
          Sign in to continue.
        </p>
      </div>

      <form
        onSubmit={handleSubmit}
        className="mt-8 space-y-5"
      >
        <div>
          <label className="mb-2 block text-sm font-semibold">
            Email
          </label>

          <input
            type="email"
            autoComplete="email"
            value={email}
            onChange={(event) =>
              setEmail(event.target.value)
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
            autoComplete="current-password"
            value={password}
            onChange={(event) =>
              setPassword(event.target.value)
            }
            placeholder="••••••••"
            className="w-full rounded-xl border border-slate-300 px-4 py-3"
          />
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="flex w-full items-center justify-center gap-2 rounded-xl bg-indigo-600 py-3 font-bold text-white transition hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-60"
        >
          {submitting ? (
            <Loader2
              size={18}
              className="animate-spin"
            />
          ) : (
            <LogIn size={18} />
          )}

          {submitting
            ? "Signing in..."
            : "Sign in"}
        </button>
      </form>

      <p className="mt-7 text-center text-sm text-slate-500">
        Don&apos;t have an account?{" "}
        <Link
          href="/register"
          className="font-bold text-indigo-600 hover:underline"
        >
          Create one
        </Link>
      </p>
    </section>
  );
}

export default function LoginPage() {
  return (
    <Suspense
      fallback={
        <div className="flex w-full max-w-md items-center justify-center rounded-3xl border border-slate-200 bg-white p-12 shadow-xl shadow-slate-200/60">
          <Loader2 className="h-8 w-8 animate-spin text-indigo-600" />
        </div>
      }
    >
      <LoginFormContent />
    </Suspense>
  );
}
