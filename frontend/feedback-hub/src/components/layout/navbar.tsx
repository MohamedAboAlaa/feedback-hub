"use client";

import Link from "next/link";
import {
  LogOut,
  Menu,
  Trophy,
  User
} from "lucide-react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/auth-context";

interface NavbarProps {
  onMenuClick: () => void;
}

export function Navbar({
  onMenuClick
}: NavbarProps) {
  const router = useRouter();
  const { user, logout } = useAuth();

  const handleLogout = () => {
    logout();
    router.replace("/login");
  };

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white/95 px-4 backdrop-blur sm:px-6">
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={onMenuClick}
          className="rounded-xl p-2 transition hover:bg-slate-100 lg:hidden"
          aria-label="Open navigation"
        >
          <Menu size={22} />
        </button>

        <Link
          href="/dashboard"
          className="text-xl font-black tracking-tight text-slate-950"
        >
          Feedback
          <span className="text-indigo-600">
            Hub
          </span>
        </Link>
      </div>

      <div className="flex items-center gap-2 sm:gap-3">
        <div className="flex items-center gap-2 rounded-full bg-amber-50 px-3 py-1.5 text-xs font-bold text-amber-700 sm:text-sm">
          <Trophy size={16} />
          {user?.points ?? 0}
          <span className="hidden sm:inline">
            points
          </span>
        </div>

        <Link
          href="/profile"
          className="flex items-center gap-2 rounded-xl px-2 py-1.5 transition hover:bg-slate-100"
        >
          <span className="flex h-8 w-8 items-center justify-center rounded-full bg-indigo-100 text-indigo-700">
            <User size={17} />
          </span>

          <span className="hidden max-w-36 truncate text-sm font-semibold md:block">
            {user?.fullName ?? "User"}
          </span>
        </Link>

        <button
          type="button"
          onClick={handleLogout}
          className="rounded-xl p-2 text-slate-500 transition hover:bg-red-50 hover:text-red-600"
          title="Sign out"
        >
          <LogOut size={19} />
        </button>
      </div>
    </header>
  );
}
