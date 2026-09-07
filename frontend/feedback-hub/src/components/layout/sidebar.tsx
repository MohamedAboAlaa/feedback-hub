"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  FolderKanban,
  Globe2,
  LayoutDashboard,
  MessageSquareText,
  PlusCircle,
  Search,
  User,
  X
} from "lucide-react";

const navigation = [
  {
    label: "Dashboard",
    href: "/dashboard",
    icon: LayoutDashboard
  },
  {
    label: "Explore Projects",
    href: "/projects",
    icon: Search
  },
  {
    label: "All Projects",
    href: "/all-projects",
    icon: Globe2
  },
  {
    label: "Create Project",
    href: "/projects/new",
    icon: PlusCircle
  },
  {
    label: "My Projects",
    href: "/my-projects",
    icon: FolderKanban
  },
  {
    label: "My Feedback",
    href: "/my-feedback",
    icon: MessageSquareText
  },
  {
    label: "Profile",
    href: "/profile",
    icon: User
  }
];

interface SidebarProps {
  open: boolean;
  onClose: () => void;
}

export function Sidebar({
  open,
  onClose
}: SidebarProps) {
  const pathname = usePathname();

  return (
    <>
      {open && (
        <div
          className="fixed inset-0 z-40 bg-slate-950/40 lg:hidden"
          onClick={onClose}
        />
      )}

      <aside
        className={`fixed left-0 top-0 z-50 flex h-screen w-64 flex-col border-r border-slate-200 bg-white transition-transform lg:sticky lg:z-20 lg:translate-x-0 ${
          open
            ? "translate-x-0"
            : "-translate-x-full"
        }`}
      >
        <div className="flex h-16 items-center justify-between border-b border-slate-200 px-5 lg:hidden">
          <span className="font-black">
            Feedback
            <span className="text-indigo-600">
              Hub
            </span>
          </span>

          <button
            type="button"
            onClick={onClose}
            className="rounded-xl p-2 hover:bg-slate-100"
          >
            <X size={20} />
          </button>
        </div>

        <div className="hidden h-16 items-center border-b border-slate-200 px-6 lg:flex">
          <Link
            href="/dashboard"
            className="text-xl font-black tracking-tight"
          >
            Feedback
            <span className="text-indigo-600">
              Hub
            </span>
          </Link>
        </div>

        <nav className="flex-1 space-y-1 overflow-y-auto p-4">
          {navigation.map((item) => {
            const Icon = item.icon;

            const active =
              pathname === item.href ||
              (
                item.href === "/projects" &&
                pathname.startsWith("/projects/") &&
                pathname !== "/projects/new"
              );

            return (
              <Link
                key={item.href}
                href={item.href}
                onClick={onClose}
                className={`flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-semibold transition ${
                  active
                    ? "bg-indigo-50 text-indigo-700"
                    : "text-slate-600 hover:bg-slate-100 hover:text-slate-950"
                }`}
              >
                <Icon size={19} />
                {item.label}
              </Link>
            );
          })}
        </nav>
      </aside>
    </>
  );
}
