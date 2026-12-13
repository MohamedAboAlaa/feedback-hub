"use client";

import { useEffect, useState } from "react";
import { ConfirmModal } from "@/components/ui/confirm-modal";

interface RejectFeedbackModalProps {
    open: boolean;
    loading: boolean;
    onCancel: () => void;
    onConfirm: (reason: string) => void;
}

export function RejectFeedbackModal({
                                        open,
                                        loading,
                                        onCancel,
                                        onConfirm
                                    }: RejectFeedbackModalProps) {
    const [reason, setReason] = useState("");
    const [error, setError] = useState<string | null>(null);

    // reset each time the modal opens
    useEffect(() => {
        if (open) {
            setReason("");
            setError(null);
        }
    }, [open]);

    const handleConfirm = () => {
        const trimmed = reason.trim();

        if (trimmed.length < 5) {
            setError("Please provide a rejection reason (at least 5 characters).");
            return;
        }

        setError(null);
        onConfirm(trimmed);
    };

    const handleCancel = () => {
        if (loading) return;
        setReason("");
        setError(null);
        onCancel();
    };

    return (
        <ConfirmModal
            open={open}
            loading={loading}
            destructive
            title="Confirm Rejecting Feedback"
            message="Are you sure you want to mark this feedback as REJECTED? No points will be awarded to the tester. WARNING: This action is permanent and CANNOT be changed back."
            cancelLabel="Cancel"
            confirmLabel="Confirm & Reject"
            onCancel={handleCancel}
            onConfirm={handleConfirm}
        >
            <div>
                <label className="mb-2 block text-sm font-bold">
                    Rejection reason
                </label>
                <textarea
                    rows={4}
                    value={reason}
                    onChange={(e) => {
                        setReason(e.target.value);
                        if (error) setError(null);
                    }}
                    disabled={loading}
                    placeholder="Explain why this feedback is being rejected..."
                    className="w-full resize-none rounded-xl border border-slate-300 px-4 py-3 text-sm disabled:opacity-60"
                />
                {error && (
                    <p className="mt-2 text-xs font-semibold text-red-600">
                        {error}
                    </p>
                )}
            </div>
        </ConfirmModal>
    );
}