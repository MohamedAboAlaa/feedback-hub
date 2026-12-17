/*
 * Types aligned with the Feedback Hub OpenAPI 3.1 specification.
 *
 * OpenAPI schemas covered:
 * - CreateProjectRequest
 * - ProjectResponse
 * - UserPublicResponse
 * - CreateFeedbackRequest
 * - FeedbackResponse
 * - UserRegisterRequest
 * - AuthResponse
 * - AuthRequest
 * - UpdateFeedbackStatusRequest
 * - UserResponse
 * - PageMetadata
 * - PagedModel
 */

export type UserRole = "USER" | "ADMIN";

export type ProjectStatus =
  | "ACTIVE"
  | "COMPLETED"
  | "ARCHIVED";

export type FeedbackType =
  | "BUG"
  | "UI_UX"
  | "FEATURE_REQUEST"
  | "PERFORMANCE"
  | "GENERAL";

export type FeedbackStatus =
  | "OPEN"
  | "IN_PROGRESS"
  | "RESOLVED"
  | "REJECTED";

/* =========================
   OpenAPI request schemas
   ========================= */

export interface CreateProjectRequest {
  title: string;
  description: string;
  liveUrl: string;
}

export interface CreateFeedbackRequest {
  title: string;
  description: string;
  feedbackType: FeedbackType;
}

export interface UserRegisterRequest {
  email: string;
  password: string;
  fullName: string;
}

export interface AuthRequest {
  email: string;
  password: string;
}

export interface UpdateFeedbackStatusRequest {
  feedbackStatus: FeedbackStatus;
  rejectionReason?: string | null;
}

/* =========================
   OpenAPI response schemas
   ========================= */

export interface UserPublicResponse {
  publicId?: string;
  fullName?: string;
  role?: UserRole;
  points?: number;
}

export interface ProjectResponse {
  publicId?: string;
  title?: string;
  description?: string;
  liveUrl?: string;
  status?: ProjectStatus;
  developer?: UserPublicResponse;
  createdAt?: string;
}

export interface FeedbackResponse {
  publicId?: string;
  title?: string;
  description?: string;
  feedbackType?: FeedbackType;
  status?: FeedbackStatus;
  projectPublicId?: string;
  projectTitle?: string;
  tester?: UserPublicResponse;
  createdAt?: string;
  rejectionReason?: string | null;
  votesCount?: number;
  votedByCurrentUser?: boolean;
}

export interface VoteResponse {
  feedbackPublicId: string;
  voted: boolean;
  votesCount: number;
}

export interface AuthResponse {
  accessToken?: string;
  publicId?: string;
  email?: string;
  fullName?: string;
  role?: UserRole;
}

export interface UserResponse {
  publicId?: string;
  email?: string;
  fullName?: string;
  role?: UserRole;
  points?: number;
  createdAt?: string;
}

export interface PageMetadata {
  size?: number;
  number?: number;
  totalElements?: number;
  totalPages?: number;
}

/*
 * The raw OpenAPI PagedModel declares content as array<object>.
 * This interface therefore mirrors that schema directly.
 */
export interface PagedModel {
  content?: Record<string, unknown>[];
  page?: PageMetadata;
}

/*
 * Endpoint-specific typed representation used by the frontend.
 * It preserves the PagedModel structure while strongly typing content.
 */
export type TypedPagedModel<T> = Omit<PagedModel, "content"> & {
  content?: T[];
};

/* =========================
   Frontend helper types
   ========================= */

export interface PaginationParams {
  page?: number;
  size?: number;
  sort?: string[];
}

export interface FeedbackQueryParams extends PaginationParams {
  status?: FeedbackStatus;
}
