"use client";

import {
  Award,
  Calendar,
  Mail,
  Shield,
  User
} from "lucide-react";
import { useAuth } from "@/context/auth-context";
import { formatDate } from "@/lib/utils";

export default function ProfilePage() {
  const { user } = useAuth();

  return (
    <div className="mx-auto max-w-4xl">
      <header className="mb-8">
        <p className="text-sm font-bold uppercase tracking-wider text-indigo-600">
          Account
        </p>

        <h1 className="mt-2 text-3xl font-black">
          My Profile
        </h1>

        <p className="mt-2 text-slate-500">
          Current user information returned by
          GET /users/me.
        </p>
      </header>

      <section className="overflow-hidden rounded-3xl border border-slate-200 bg-white">
        <div className="h-28 bg-gradient-to-r from-indigo-600 to-violet-700" />

        <div className="px-6 pb-8 sm:px-8">
          <span className="-mt-12 flex h-24 w-24 items-center justify-center rounded-3xl border-4 border-white bg-indigo-100 text-indigo-700 shadow">
            <User size={40} />
          </span>

          <h2 className="mt-5 text-2xl font-black">
            {user?.fullName ??
              "User"}
          </h2>

          <p className="mt-1 text-sm text-slate-400">
            {user?.publicId}
          </p>

          <div className="mt-7 grid gap-4 sm:grid-cols-2">
            <InfoCard
              icon={<Mail size={18} />}
              label="Email"
              value={
                user?.email ?? "—"
              }
            />

            <InfoCard
              icon={<Shield size={18} />}
              label="Role"
              value={
                user?.role ?? "—"
              }
            />

            <InfoCard
              icon={<Award size={18} />}
              label="Points"
              value={String(
                user?.points ?? 0
              )}
            />

            <InfoCard
              icon={<Calendar size={18} />}
              label="Created"
              value={formatDate(
                user?.createdAt
              )}
            />
          </div>
        </div>
      </section>
    </div>
  );
}

function InfoCard({
  icon,
  label,
  value
}: {
  icon: React.ReactNode;
  label: string;
  value: string;
}) {
  return (
    <div className="rounded-2xl bg-slate-50 p-4">
      <div className="flex items-center gap-2 text-indigo-600">
        {icon}

        <span className="text-xs font-bold uppercase tracking-wider text-slate-400">
          {label}
        </span>
      </div>

      <p className="mt-2 break-words font-bold">
        {value}
      </p>
    </div>
  );
}
