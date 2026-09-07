"use client";

import { ConfirmModal } from "@/components/ui/confirm-modal";

interface ResolveFeedbackModalProps {
  open: boolean;
  loading: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}

export function ResolveFeedbackModal({
  open,
  loading,
  onCancel,
  onConfirm
}: ResolveFeedbackModalProps) {
  return (
    <ConfirmModal
      open={open}
      loading={loading}
      title="Confirm Resolving Feedback"
      message="Are you sure you want to mark this feedback as RESOLVED? This will award +10 points to the tester. WARNING: This action is permanent and CANNOT be changed back."
      cancelLabel="Cancel"
      confirmLabel="Confirm & Resolve"
      onCancel={onCancel}
      onConfirm={onConfirm}
    />
  );
}
