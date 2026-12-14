import api from "@/lib/axios";
import {
  AuthRequest,
  AuthResponse,
  CreateFeedbackRequest,
  CreateProjectRequest,
  FeedbackQueryParams,
  FeedbackResponse,
  PaginationParams,
  ProjectResponse,
  ProjectStatus,
  TypedPagedModel,
  UpdateFeedbackStatusRequest,
  UserPublicResponse,
  UserRegisterRequest,
  UserResponse, VoteResponse
} from "@/types";

function buildPaginationParams(
  pagination?: PaginationParams
) {
  return {
    page: pagination?.page ?? 0,
    size: pagination?.size ?? 20,
    ...(pagination?.sort?.length
      ? { sort: pagination.sort }
      : {})
  };
}

/*
 * =============================================
 * Authentication
 * =============================================
 *
 * POST /api/v1/auth/register
 * POST /api/v1/auth/login
 */

export const authApi = {
  async register(
    request: UserRegisterRequest
  ): Promise<AuthResponse> {
    const { data } = await api.post<AuthResponse>(
      "/auth/register",
      request
    );

    return data;
  },

  async login(
    request: AuthRequest
  ): Promise<AuthResponse> {
    const { data } = await api.post<AuthResponse>(
      "/auth/login",
      request
    );

    return data;
  }
};

/*
 * =============================================
 * User Management
 * =============================================
 *
 * GET /api/v1/users/me
 * GET /api/v1/users/{publicId}
 */

export const usersApi = {
  async getCurrentUser(): Promise<UserResponse> {
    const { data } =
      await api.get<UserResponse>("/users/me");

    return data;
  },

  async getUserByPublicId(
    publicId: string
  ): Promise<UserPublicResponse> {
    const { data } =
      await api.get<UserPublicResponse>(
        `/users/${publicId}`
      );

    return data;
  }
};

/*
 * =============================================
 * Project Management
 * =============================================
 *
 * GET    /api/v1/projects
 * POST   /api/v1/projects
 * GET    /api/v1/projects/{publicId}
 * PUT    /api/v1/projects/{publicId}
 * DELETE /api/v1/projects/{publicId}
 * PATCH  /api/v1/projects/{publicId}/status
 * GET    /api/v1/projects/developer/{developerPublicId}
 * GET    /api/v1/projects/all
 */

export const projectsApi = {
  async getActiveProjects(
    pagination?: PaginationParams
  ): Promise<TypedPagedModel<ProjectResponse>> {
    const { data } =
      await api.get<TypedPagedModel<ProjectResponse>>(
        "/projects",
        {
          params: buildPaginationParams(pagination)
        }
      );

    return data;
  },

  async createProject(
    request: CreateProjectRequest
  ): Promise<ProjectResponse> {
    const { data } = await api.post<ProjectResponse>(
      "/projects",
      request
    );

    return data;
  },

  async getProjectByPublicId(
    publicId: string
  ): Promise<ProjectResponse> {
    const { data } = await api.get<ProjectResponse>(
      `/projects/${publicId}`
    );

    return data;
  },

  async updateProject(
    publicId: string,
    request: CreateProjectRequest
  ): Promise<ProjectResponse> {
    const { data } = await api.put<ProjectResponse>(
      `/projects/${publicId}`,
      request
    );

    return data;
  },

  async deleteProject(
    publicId: string
  ): Promise<void> {
    await api.delete(`/projects/${publicId}`);
  },

  async updateProjectStatus(
    publicId: string,
    status: ProjectStatus
  ): Promise<ProjectResponse> {
    const { data } = await api.patch<ProjectResponse>(
      `/projects/${publicId}/status`,
      null,
      {
        params: {
          status
        }
      }
    );

    return data;
  },

  async getProjectsByDeveloper(
    developerPublicId: string,
    pagination?: PaginationParams
  ): Promise<TypedPagedModel<ProjectResponse>> {
    const { data } =
      await api.get<TypedPagedModel<ProjectResponse>>(
        `/projects/developer/${developerPublicId}`,
        {
          params: buildPaginationParams(pagination)
        }
      );

    return data;
  },

  async getAllProjects(
    pagination?: PaginationParams
  ): Promise<TypedPagedModel<ProjectResponse>> {
    const { data } =
      await api.get<TypedPagedModel<ProjectResponse>>(
        "/projects/all",
        {
          params: buildPaginationParams(pagination)
        }
      );

    return data;
  }
};

/*
 * =============================================
 * Feedback Management
 * =============================================
 *
 * GET    /api/v1/projects/{projectPublicId}/feedbacks
 * POST   /api/v1/projects/{projectPublicId}/feedbacks
 * GET    /api/v1/feedbacks/{publicId}
 * DELETE /api/v1/feedbacks/{publicId}
 * PATCH  /api/v1/feedbacks/{publicId}/status
 * GET    /api/v1/feedbacks/tester/{testerPublicId}
 */

export const feedbackApi = {
  async getFeedbacksByProject(
    projectPublicId: string,
    options?: FeedbackQueryParams
  ): Promise<TypedPagedModel<FeedbackResponse>> {
    const { data } =
      await api.get<TypedPagedModel<FeedbackResponse>>(
        `/projects/${projectPublicId}/feedbacks`,
        {
          params: {
            ...buildPaginationParams(options),
            ...(options?.status
              ? { status: options.status }
              : {})
          }
        }
      );

    return data;
  },

  async createFeedback(
    projectPublicId: string,
    request: CreateFeedbackRequest
  ): Promise<FeedbackResponse> {
    const { data } = await api.post<FeedbackResponse>(
      `/projects/${projectPublicId}/feedbacks`,
      request
    );

    return data;
  },

  async getFeedbackByPublicId(
    publicId: string
  ): Promise<FeedbackResponse> {
    const { data } =
      await api.get<FeedbackResponse>(
        `/feedbacks/${publicId}`
      );

    return data;
  },

  async deleteFeedback(
    publicId: string
  ): Promise<void> {
    await api.delete(`/feedbacks/${publicId}`);
  },

  async updateFeedbackStatus(
    publicId: string,
    request: UpdateFeedbackStatusRequest
  ): Promise<FeedbackResponse> {
    const { data } =
      await api.patch<FeedbackResponse>(
        `/feedbacks/${publicId}/status`,
        request
      );

    return data;
  },

  async getFeedbacksByTester(
    testerPublicId: string,
    pagination?: PaginationParams
  ): Promise<TypedPagedModel<FeedbackResponse>> {
    const { data } =
      await api.get<TypedPagedModel<FeedbackResponse>>(
        `/feedbacks/tester/${testerPublicId}`,
        {
          params: buildPaginationParams(pagination)
        }
      );

    return data;
  },

  async toggleFeedbackVote(
      publicId: string
  ): Promise<VoteResponse> {
    const { data } = await api.post<VoteResponse>(
        `/feedbacks/${publicId}/vote`
    );

    return data;
  }
};
