# React Frontend with Authentication

This is a minimal React frontend application with authentication functionality built using TypeScript, Redux Toolkit, and RTK Query. The application follows the refresh token implementation pattern described in `frontend-context.md`.

## Features

- User signup and signin
- JWT token management with refresh token support
- Protected routes
- Auto token refresh when access token expires
- Clean, minimal UI with basic styling

## Project Structure

```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── apis/
│   │   ├── index.ts          # RTK Query base configuration with reauth
│   │   └── auth.ts           # Authentication API endpoints
│   ├── components/
│   │   ├── Signin.tsx        # Signin component
│   │   ├── Signup.tsx        # Signup component
│   │   └── Profile.tsx       # User profile component
│   ├── store/
│   │   ├── index.ts          # Redux store configuration
│   │   └── slices/
│   │       └── authSlice.ts  # Authentication state management
│   ├── App.tsx               # Main application component with routing
│   ├── index.css             # Global styles
│   └── index.tsx             # Application entry point
├── package.json
├── tsconfig.json
└── README.md
```

## Installation and Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm start
   ```

   The application will be available at `http://localhost:3000`

## Available Scripts

- `npm start` - Runs the app in development mode
- `npm build` - Builds the app for production
- `npm test` - Launches the test runner
- `npm run eject` - Ejects from Create React App (one-way operation)

## API Configuration

The application is configured to connect to a backend API at `http://localhost:8080`. You can modify this in `src/apis/index.ts`:

```typescript
export const BASE_API_URL = "http://localhost:8080";
```

## Authentication Flow

1. **Signup**: Users can create a new account with username, email, and password
2. **Signin**: Users authenticate with username and password
3. **Token Management**: 
   - Access token and refresh token are stored in localStorage
   - Access token is automatically included in API requests
   - When access token expires (401 error), refresh token is used to get a new access token
   - Users are logged out if refresh token fails

## Routes

- `/` - Redirects to `/profile` (protected)
- `/signin` - Signin page
- `/signup` - Signup page  
- `/profile` - User profile page (protected)

## Dependencies

- React 18
- TypeScript
- Redux Toolkit
- React Redux
- React Router DOM
- React Scripts

## Notes

- This is a minimal implementation focused on authentication functionality
- Error handling is basic and can be enhanced
- Form validation is minimal (using HTML5 required attributes)
- Styling is done with inline styles and basic CSS for simplicity
- TypeScript errors may appear during development due to missing type declarations, but the application will function properly after dependencies are installed