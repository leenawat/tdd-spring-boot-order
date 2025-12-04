import { createApi } from "@reduxjs/toolkit/query/react";
import { baseQueryWithReauth } from "./index";

export interface LoginRequest {
  username: string;
  password: string;
}

export interface SignupRequest {
  username: string;
  password: string;
  email: string;
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
}

export interface User {
  id: string;
  name: string;
  email: string;
}

export const authApi = createApi({
  reducerPath: "authApi",
  baseQuery: baseQueryWithReauth,
  endpoints: (builder) => ({
    // Signin endpoint
    signin: builder.mutation<TokenResponse, LoginRequest>({
      query: (credentials) => ({
        url: "/api/login",
        method: "POST",
        body: credentials,
      }),
    }),
    // Signup endpoint
    signup: builder.mutation<TokenResponse, SignupRequest>({
      query: (userData) => ({
        url: "/api/signup",
        method: "POST",
        body: userData,
      }),
    }),
    // Get user data
    getUser: builder.query<User, void>({
      query: () => ({
        url: "/api/user/me",
        method: "GET",
      }),
    }),
    // Update user data
    updateUser: builder.mutation<User, Partial<User>>({
      query: (body) => ({
        url: "/api/user",
        method: "PUT",
        body,
      }),
    }),
  }),
});

export const { useSigninMutation, useSignupMutation, useGetUserQuery, useUpdateUserMutation } = authApi;