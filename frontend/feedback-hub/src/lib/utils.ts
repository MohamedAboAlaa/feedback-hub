import axios from "axios";
import {
  FeedbackStatus,
  FeedbackType,
  ProjectStatus
} from "@/types";

export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data;

    if (typeof data === "string" && data.trim()) {
      return data;
    }

    if (
      data &&
      typeof data === "object" &&
      "message" in data &&
      typeof data.message === "string"
    ) {
      return data.message;
    }

    if (
      data &&
      typeof data === "object" &&
      "error" in data &&
      typeof data.error === "string"
    ) {
      return data.error;
    }

    switch (error.response?.status) {
      case 400:
        return "The request is invalid. Please review your input.";
      case 401:
        return "Your session has expired. Please sign in again.";
      case 403:
        return "You do not have permission to perform this action.";
      case 404:
        return "The requested resource could not be found.";
      case 409:
        return "The request conflicts with the current resource state.";
      case 500:
        return "The server encountered an error.";
      default:
        return error.message || "The request failed.";
    }
  }

  if (error instanceof Error) {
    return error.message;
  }

  return "Something went wrong. Please try again.";
}

export function formatDate(value?: string): string {
  if (!value) {
    return "—";
  }

  const parsed = new Date(value);

  if (Number.isNaN(parsed.getTime())) {
    return value;
  }

  return new Intl.DateTimeFormat("en", {
    dateStyle: "medium",
    timeStyle: "short"
  }).format(parsed);
}

export function feedbackTypeLabel(
  type?: FeedbackType
): string {
  if (!type) return "Unknown";

  return {
    BUG: "Bug",
    UI_UX: "UI / UX",
    FEATURE_REQUEST: "Feature Request",
    PERFORMANCE: "Performance",
    GENERAL: "General"
  }[type];
}

export function feedbackStatusLabel(
  status?: FeedbackStatus
): string {
  if (!status) return "Unknown";

  return {
    OPEN: "Open",
    IN_PROGRESS: "In Progress",
    RESOLVED: "Resolved",
    REJECTED: "Rejected"
  }[status];
}

export function projectStatusLabel(
  status?: ProjectStatus
): string {
  if (!status) return "Unknown";

  return {
    ACTIVE: "Active",
    COMPLETED: "Completed",
    ARCHIVED: "Archived"
  }[status];
}

export function isFeedbackTerminal(
  status?: FeedbackStatus
): boolean {
  return status === "RESOLVED" || status === "REJECTED";
}
