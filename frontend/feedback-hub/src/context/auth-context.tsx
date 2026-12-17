"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState
} from "react";
import {
  TOKEN_STORAGE_KEY,
  USER_STORAGE_KEY
} from "@/lib/axios";
import { usersApi } from "@/services/api";
import {
  AuthResponse,
  UserResponse
} from "@/types";

interface AuthContextValue {
  user: UserResponse | null;
  token: string | null;
  loading: boolean;
  login: (
    authResponse: AuthResponse
  ) => Promise<void>;
  logout: () => void;
  refreshUser: () => Promise<UserResponse | null>;
}

const AuthContext =
  createContext<AuthContextValue | null>(null);

export function AuthProvider({
  children
}: {
  children: React.ReactNode;
}) {
  const [user, setUser] =
    useState<UserResponse | null>(null);

  const [token, setToken] =
    useState<string | null>(null);

  const [loading, setLoading] = useState(true);

  const clearSession = useCallback(() => {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
    localStorage.removeItem(USER_STORAGE_KEY);

    setToken(null);
    setUser(null);
  }, []);

  const refreshUser =
    useCallback(async (): Promise<UserResponse | null> => {
      try {
        const currentUser =
          await usersApi.getCurrentUser();

        setUser(currentUser);

        localStorage.setItem(
          USER_STORAGE_KEY,
          JSON.stringify(currentUser)
        );

        return currentUser;
      } catch {
        clearSession();
        return null;
      }
    }, [clearSession]);

  useEffect(() => {
    const initialize = async () => {
      const storedToken =
        localStorage.getItem(TOKEN_STORAGE_KEY);

      if (!storedToken) {
        setLoading(false);
        return;
      }

      setToken(storedToken);

      const storedUser =
        localStorage.getItem(USER_STORAGE_KEY);

      if (storedUser) {
        try {
          setUser(JSON.parse(storedUser));
        } catch {
          localStorage.removeItem(USER_STORAGE_KEY);
        }
      }

      await refreshUser();
      setLoading(false);
    };

    initialize();
  }, [refreshUser]);

  useEffect(() => {
    const handleUnauthorized = () => {
      clearSession();
    };

    window.addEventListener(
      "feedback-hub-unauthorized",
      handleUnauthorized
    );

    return () => {
      window.removeEventListener(
        "feedback-hub-unauthorized",
        handleUnauthorized
      );
    };
  }, [clearSession]);

  const login = async (
    authResponse: AuthResponse
  ) => {
    if (!authResponse.accessToken) {
      throw new Error(
        "The backend did not return a JWT token."
      );
    }

    localStorage.setItem(
      TOKEN_STORAGE_KEY,
      authResponse.accessToken
    );

    setToken(authResponse.accessToken);

    const currentUser =
      await usersApi.getCurrentUser();

    setUser(currentUser);

    localStorage.setItem(
      USER_STORAGE_KEY,
      JSON.stringify(currentUser)
    );
  };

  const logout = () => {
    clearSession();
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        login,
        logout,
        refreshUser
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error(
      "useAuth must be used inside AuthProvider."
    );
  }

  return context;
}
