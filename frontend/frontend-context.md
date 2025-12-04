Implementing Refresh Token in React with RTK Query

Introduction

Handling authentication in modern applications often involves using tokens. In this article, we’ll walk through how to implement a refresh token mechanism in a React app using RTK Query. This allows us to refresh the access token when it expires without requiring the user to re-login.

Prerequisites
Before we begin, ensure that you have a basic understanding of:

React
Redux Toolkit Query (RTK Query)
Authentication with access and refresh tokens
Step 1: Setup RTK Query Base Query
First, we need to set up the base query that will handle sending the access token in each request. This is done by configuring the headers in RTK Query.

// apis/index.ts

import {
  BaseQueryFn,
  FetchArgs,
  FetchBaseQueryError,
  fetchBaseQuery,
} from "@reduxjs/toolkit/query";
import { BASE_API_URL } from "./constants";
import { RootState } from "../store";

// Define base query with authorization header
export const baseQuery = fetchBaseQuery({
  baseUrl: BASE_API_URL,
  prepareHeaders: (headers, { getState }) => {
    const token = (getState() as RootState).auth.usedToken;
    if (token) {
      headers.set("authorization", `Bearer ${token}`);
    }
    return headers;
  },
});
In this code, we add the Bearer token to the request headers for all API calls.

Step 2: Handling Token Expiry and Refresh
When the access token expires (often indicated by a 401 Unauthorized error), we need to request a new access token using the refresh token.

// apis/index.ts (Continued)

export const baseQueryWithReauth: BaseQueryFn<
  string | FetchArgs,
  unknown,
  FetchBaseQueryError
> = async (args, store, extraOptions) => {
  let result = await baseQuery(args, store, extraOptions);

  const authState = (store.getState() as RootState).auth;

  if (result.error && result.error.status === 401) {
    if (!authState.token || !authState.refreshToken) return result;

    // Update token to use refresh token
    store.dispatch(adjustUsedToken(authState.refreshToken as string));

    // Try to refresh the token
    const refreshResult = await baseQuery("/refresh-token", store, extraOptions);

    if (refreshResult.data) {
      // Store the new tokens
      store.dispatch(
        authTokenChange({
          accessToken: (refreshResult.data as any).accessToken,
          refreshToken: authState.refreshToken as string,
        })
      );
      // Retry the original request
      result = await baseQuery(args, store, extraOptions);
    } else {
      store.dispatch(logoutUser());
    }
  }
  return result;
};
This part of the code checks if the request failed due to a 401 Unauthorized error. It then attempts to use the refresh token to get a new access token and retries the original request with the new token.

Step 3: Managing Authentication State with Redux
To handle token storage and state management, we’ll use Redux. The following slice manages the authentication state and handles token updates and logout.

// store/slices/authSlice.ts

import { createSlice } from "@reduxjs/toolkit";

const initialState = {
  token: localStorage.getItem("token"),
  refreshToken: localStorage.getItem("refreshToken"),
  usedToken: localStorage.getItem("token"),
};

const authSlice = createSlice({
  name: "auth",
  initialState,
  reducers: {
    authTokenChange: (state, action) => {
      localStorage.setItem("token", action.payload.accessToken);
      localStorage.setItem("refreshToken", action.payload.refreshToken);
      state.token = action.payload.accessToken;
      state.refreshToken = action.payload.refreshToken;
      state.usedToken = action.payload.accessToken;
    },
    logoutUser: (state) => {
      localStorage.removeItem("token");
      localStorage.removeItem("refreshToken");
      state.token = null;
      state.refreshToken = null;
      state.usedToken = null;
    },
    adjustUsedToken: (state, action) => {
      state.usedToken = action.payload;
    },
  },
});

export const { authTokenChange, logoutUser, adjustUsedToken } = authSlice.actions;
export default authSlice.reducer;
This slice manages the token state by updating the tokens when they are refreshed and clearing them upon logout.

Step 4: Creating Get and Update User Endpoints with RTK Query
Now, let’s create API endpoints for getting and updating user information using RTK Query. These endpoints will benefit from the refresh token mechanism we’ve implemented in baseQueryWithReauth.

// apis/user/index.ts

import { createApi } from "@reduxjs/toolkit/query/react";
import { baseQueryWithReauth } from "..";
import { User } from "./type";

export const authApi = createApi({
  reducerPath: "authApi",
  baseQuery: baseQueryWithReauth,
  endpoints: (builder) => ({
    // Get user data
    getUser: builder.query<User, void>({
      query: () => ({
        url: "/user",
        method: "GET",
      }),
    }),
    // Update user data
    updateUser: builder.mutation<User, Partial<User>>({
      query: (body) => ({
        url: "/user",
        method: "PUT",
        body,
      }),
    }),
  }),
});

export const { useGetUserQuery, useUpdateUserMutation } = authApi;
In this example, we have two main operations:

getUser: Fetches the current user's information via a GET request to the /user endpoint.
updateUser: Updates the user's data via a PUT request to the /user endpoint. The Partial<User> type allows us to send only the fields that need updating.
Since these requests use baseQueryWithReauth, they will automatically handle expired access tokens by using the refresh token, and the API requests will be retried after the token refresh.

Example Usage in a React Component
You can use these hooks in your components to fetch and update user data easily.

import React, { useState } from "react";
import { useGetUserQuery, useUpdateUserMutation } from "../apis/auth";

const UserProfile = () => {
  const { data: user, error, isLoading } = useGetUserQuery();
  const [updateUser] = useUpdateUserMutation();
  const [newUserData, setNewUserData] = useState({ name: "", email: "" });

  const handleUpdate = async () => {
    try {
      await updateUser(newUserData).unwrap();
      alert("User updated successfully!");
    } catch (err) {
      console.error("Failed to update user", err);
    }
  };

  if (isLoading) return <div>Loading...</div>;
  if (error) return <div>Error fetching user data</div>;

  return (
    <div>
      <h1>User Profile</h1>
      <p>Name: {user?.name}</p>
      <p>Email: {user?.email}</p>
      
      <input
        type="text"
        placeholder="New Name"
        value={newUserData.name}
        onChange={(e) => setNewUserData({ ...newUserData, name: e.target.value })}
      />
      <input
        type="email"
        placeholder="New Email"
        value={newUserData.email}
        onChange={(e) => setNewUserData({ ...newUserData, email: e.target.value })}
      />
      <button onClick={handleUpdate}>Update Profile</button>
    </div>
  );
};


export default UserProfile;
Explanation:
Fetching User Data: The useGetUserQuery hook is used to fetch the user information when the component renders.
Updating User Data: The useUpdateUserMutation hook allows us to send the updated data to the backend when the user clicks the "Update Profile" button.
Thanks to the refresh token mechanism, if the access token has expired, RTK Query will automatically try to get a new access token and retry the request, ensuring a smooth user experience.

Conclusion
By implementing a refresh token mechanism with RTK Query, you can ensure that your application seamlessly handles token expiry without disrupting the user experience. This approach uses Redux to manage authentication state and RTK Query to handle API requests with token management.

Feel free to adapt this example to your own authentication flow!