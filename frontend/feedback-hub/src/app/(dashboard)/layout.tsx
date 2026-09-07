"use client";

import {
  useEffect,
  useState
} from "react";
import {
  usePathname,
  useRouter
} from "next/navigation";
import { useAuth } from "@/context/auth-context";
import { Navbar } from "@/components/layout/navbar";
import { Sidebar } from "@/components/layout/sidebar";
import { PageLoader } from "@/components/ui/page-loader";

export default function DashboardLayout({
  children
}: {
  children: React.ReactNode;
}) {
  const router = useRouter();
  const pathname = usePathname();

  const {
    token,
    loading
  } = useAuth();

  const [
    sidebarOpen,
    setSidebarOpen
  ] = useState(false);

  useEffect(() => {
    if (!loading && !token) {
      router.replace(
        `/login?next=${encodeURIComponent(
          pathname
        )}`
      );
    }
  }, [
    loading,
    token,
    pathname,
    router
  ]);

  if (loading || !token) {
    return <PageLoader />;
  }

  return (
    <div className="min-h-screen bg-slate-50 lg:flex">
      <Sidebar
        open={sidebarOpen}
        onClose={() =>
          setSidebarOpen(false)
        }
      />

      <div className="min-w-0 flex-1">
        <Navbar
          onMenuClick={() =>
            setSidebarOpen(true)
          }
        />

        <main className="mx-auto w-full max-w-7xl p-4 sm:p-6 lg:p-8">
          {children}
        </main>
      </div>
    </div>
  );
}
