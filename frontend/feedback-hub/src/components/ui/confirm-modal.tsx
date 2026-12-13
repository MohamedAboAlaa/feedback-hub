"use client";

import { ReactNode } from "react";
import { Loader2 } from "lucide-react";

interface ConfirmModalProps {
    open: boolean;
    loading?: boolean;
    title: string;
    message: string;
    confirmLabel?: string;
    cancelLabel?: string;
    destructive?: boolean;
    children?: ReactNode;
    onCancel: () => void;
    onConfirm: () => void;
}

export function ConfirmModal({
                                 open,
                                 loading = false,
                                 title,
                                 message,
                                 confirmLabel = "Confirm",
                                 cancelLabel = "Cancel",
                                 destructive = false,
                                 children,
                                 onCancel,
                                 onConfirm
                             }: ConfirmModalProps) {
    if (!open) return null;

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
            <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">
                <h2 className="text-lg font-black">{title}</h2>
                <p className="mt-2 text-sm leading-6 text-slate-600">{message}</p>

                {children && <div className="mt-4">{children}</div>}

                <div className="mt-6 flex justify-end gap-3">
                    <button
                        type="button"
                        onClick={onCancel}
                        disabled={loading}
                        className="rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-bold text-slate-700 transition hover:bg-slate-50 disabled:opacity-60"
                    >
                        {cancelLabel}
                    </button>

                    <button
                        type="button"
                        onClick={onConfirm}
                        disabled={loading}
                        className={`inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-bold text-white transition disabled:opacity-60 ${
                            destructive
                                ? "bg-red-600 hover:bg-red-700"
                                : "bg-indigo-600 hover:bg-indigo-700"
                        }`}
                    >
                        {loading && (
                            <Loader2 size={16} className="animate-spin" />
                        )}
                        {confirmLabel}
                    </button>
                </div>
            </div>
        </div>
    );
}