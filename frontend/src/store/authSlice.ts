import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import axios from "axios";

const AUTH_API_URL = "http://localhost:8081/api/v1/auth";

export interface UserProfile {
  userName: string;
  emailId: string;
  id: number;
  firstName: string;
  lastName: string;
  isEmailVerified: boolean;
  description: string | null;
  profileAvatar: string | null;
}

export interface UpdateProfileInput {
  firstName: string;
  lastName: string;
  description: string;
  profileImage?: File;
}

interface AuthFailure {
  message: string;
  status: number | null;
}

export interface AuthState {
  user: UserProfile | null;
  status:
    | "idle"
    | "loading"
    | "authenticated"
    | "unauthenticated"
    | "failed"
    | "loggingOut";
  error: string | null;
  currentRequestId?: string;
}

const getFailure = (error: unknown, fallback: string): AuthFailure => {
  if (axios.isAxiosError(error)) {
    return {
      message: error.response?.data?.errorMessage ?? error.message ?? fallback,
      status: error.response?.status ?? null,
    };
  }

  return {
    message: error instanceof Error ? error.message : fallback,
    status: null,
  };
};

export const getAuthErrorMessage = (error: unknown, fallback: string) =>
  typeof error === "object" &&
  error !== null &&
  "message" in error &&
  typeof error.message === "string"
    ? error.message
    : getFailure(error, fallback).message;

export const fetchCurrentUser = createAsyncThunk<
  UserProfile,
  { force?: boolean } | undefined,
  { state: { auth: AuthState }; rejectValue: AuthFailure }
>(
  "auth/fetchCurrentUser",
  async (_options, { rejectWithValue }) => {
    try {
      const response = await axios.get<UserProfile>(
        `${AUTH_API_URL}/user-profile`,
        { withCredentials: true },
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(
        getFailure(error, "Unable to load the user profile."),
      );
    }
  },
  {
    condition: (options, { getState }) =>
      Boolean(options?.force) || getState().auth.status !== "loading",
  },
);

export const updateUserProfile = createAsyncThunk<
  UserProfile,
  UpdateProfileInput,
  { rejectValue: AuthFailure }
>("auth/updateUserProfile", async (profile, { rejectWithValue }) => {
  const formData = new FormData();
  formData.append(
    "profile",
    new Blob(
      [
        JSON.stringify({
          firstName: profile.firstName,
          lastName: profile.lastName,
          description: profile.description,
        }),
      ],
      { type: "application/json" },
    ),
  );
  if (profile.profileImage) {
    formData.append("profileImage", profile.profileImage);
  }

  try {
    const response = await axios.put<UserProfile>(
      `${AUTH_API_URL}/user-profile`,
      formData,
      { withCredentials: true },
    );
    return response.data;
  } catch (error) {
    return rejectWithValue(
      getFailure(error, "Unable to update the user profile."),
    );
  }
});

export const logoutUser = createAsyncThunk<
  void,
  void,
  { rejectValue: AuthFailure }
>("auth/logoutUser", async (_arg, { rejectWithValue }) => {
  try {
    await axios.get(`${AUTH_API_URL}/logout`, { withCredentials: true });
  } catch (error) {
    return rejectWithValue(getFailure(error, "Unable to log out."));
  }
});

const initialState: AuthState = {
  user: null,
  status: "idle",
  error: null,
};

const authSlice = createSlice({
  name: "auth",
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchCurrentUser.pending, (state, action) => {
        state.status = "loading";
        state.error = null;
        state.currentRequestId = action.meta.requestId;
      })
      .addCase(fetchCurrentUser.fulfilled, (state, action) => {
        if (state.currentRequestId !== action.meta.requestId) return;
        state.user = action.payload;
        state.status = "authenticated";
        state.error = null;
        state.currentRequestId = undefined;
      })
      .addCase(fetchCurrentUser.rejected, (state, action) => {
        if (state.currentRequestId !== action.meta.requestId) return;
        state.currentRequestId = undefined;

        if (
          action.payload?.status === 401 ||
          action.payload?.status === 400
        ) {
          state.user = null;
          state.status = "unauthenticated";
          state.error = null;
          return;
        }

        state.user = null;
        state.status = "failed";
        state.error =
          action.payload?.message ??
          action.error.message ??
          "Unable to load the user profile.";
      })
      .addCase(updateUserProfile.fulfilled, (state, action) => {
        if (state.status === "authenticated") {
          state.user = action.payload;
          state.error = null;
        }
      })
      .addCase(logoutUser.pending, (state) => {
        state.user = null;
        state.status = "loggingOut";
        state.error = null;
        state.currentRequestId = undefined;
      })
      .addCase(logoutUser.fulfilled, (state) => {
        state.user = null;
        state.status = "unauthenticated";
        state.error = null;
      })
      .addCase(logoutUser.rejected, (state, action) => {
        state.user = null;
        state.status = "unauthenticated";
        state.error =
          action.payload?.message ??
          action.error.message ??
          "Unable to log out.";
      });
  },
});

export default authSlice.reducer;
