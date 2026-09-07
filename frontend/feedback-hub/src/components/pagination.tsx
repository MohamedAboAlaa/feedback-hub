"use client";

import {
  ChevronLeft,
  ChevronRight
} from "lucide-react";
import { PageMetadata } from "@/types";

interface PaginationProps {
  page?: PageMetadata;
  onPageChange: (page: number) => void;
}

export function Pagination({
  page,
  onPageChange
}: PaginationProps) {
  const current = page?.number ?? 0;
  const total = page?.totalPages ?? 0;

  if (total <= 1) {
    return null;
  }

  return (
    <div className="mt-7 flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3">
      <button
        type="button"
        disabled={current <= 0}
        onClick={() =>
          onPageChange(Math.max(0, current - 1))
        }
        className="inline-flex items-center gap-1 rounded-lg px-3 py-2 text-sm font-semibold text-slate-600 transition hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40"
      >
        <ChevronLeft size={17} />
        Previous
      </button>

      <span className="text-sm text-slate-500">
        Page{" "}
        <strong className="text-slate-900">
          {current + 1}
        </strong>{" "}
        of{" "}
        <strong className="text-slate-900">
          {total}
        </strong>
      </span>

      <button
        type="button"
        disabled={current + 1 >= total}
        onClick={() =>
          onPageChange(current + 1)
        }
        className="inline-flex items-center gap-1 rounded-lg px-3 py-2 text-sm font-semibold text-slate-600 transition hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40"
      >
        Next
        <ChevronRight size={17} />
      </button>
    </div>
  );
}
