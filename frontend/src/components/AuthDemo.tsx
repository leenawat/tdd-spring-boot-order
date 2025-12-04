import React, { useState } from "react";
import { useSignupMutation, useGetUserQuery } from "../apis/auth";
import { useDispatch } from "react-redux";
import { authTokenChange } from "../store/slices/authSlice";

const AuthDemo: React.FC = () => {
  const [username, setUsername] = useState("testuser");
  const [email, setEmail] = useState("test@example.com");
  const [password, setPassword] = useState("password123");
  const [step, setStep] = useState<"signup" | "user">("signup");
  const [error, setError] = useState("");
  const [signupData, setSignupData] = useState<any>(null);
  
  const [signup, { isLoading: isSigningUp }] = useSignupMutation();
  const { data: user, error: userError, isLoading: isLoadingUser } = useGetUserQuery();
  const dispatch = useDispatch();

  const handleSignup = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");
    
    try {
      const result = await signup({ username, email, password }).unwrap();
      setSignupData(result);
      dispatch(authTokenChange({
        accessToken: result.accessToken,
        refreshToken: result.refreshToken
      }));
      setStep("user");
    } catch (err: any) {
      setError(`Failed to create account: ${err.data?.message || err.message || 'Unknown error'}`);
    }
  };

  const resetDemo = () => {
    setStep("signup");
    setSignupData(null);
    setError("");
  };

  return (
    <div style={{ maxWidth: "600px", margin: "50px auto", padding: "20px", fontFamily: "Arial, sans-serif" }}>
      <h2>Authentication Flow Demo</h2>
      <p>This demo shows the complete flow: Call /api/signup → Use accessToken to call /api/user</p>
      
      {step === "signup" && (
        <div style={{ border: "1px solid #ddd", padding: "20px", borderRadius: "8px", marginBottom: "20px" }}>
          <h3>Step 1: Sign Up</h3>
          <form onSubmit={handleSignup}>
            <div style={{ marginBottom: "15px" }}>
              <label style={{ display: "block", marginBottom: "5px", fontWeight: "bold" }}>Username:</label>
              <input
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                style={{ width: "100%", padding: "8px", boxSizing: "border-box", border: "1px solid #ccc", borderRadius: "4px" }}
                required
              />
            </div>
            <div style={{ marginBottom: "15px" }}>
              <label style={{ display: "block", marginBottom: "5px", fontWeight: "bold" }}>Email:</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                style={{ width: "100%", padding: "8px", boxSizing: "border-box", border: "1px solid #ccc", borderRadius: "4px" }}
                required
              />
            </div>
            <div style={{ marginBottom: "15px" }}>
              <label style={{ display: "block", marginBottom: "5px", fontWeight: "bold" }}>Password:</label>
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                style={{ width: "100%", padding: "8px", boxSizing: "border-box", border: "1px solid #ccc", borderRadius: "4px" }}
                required
              />
            </div>
            {error && <div style={{ color: "red", marginBottom: "15px", padding: "10px", backgroundColor: "#ffebee", borderRadius: "4px" }}>{error}</div>}
            <button
              type="submit"
              disabled={isSigningUp}
              style={{ 
                width: "100%", 
                padding: "10px", 
                backgroundColor: isSigningUp ? "#ccc" : "#28a745", 
                color: "white", 
                border: "none",
                borderRadius: "4px",
                cursor: isSigningUp ? "not-allowed" : "pointer",
                fontSize: "16px"
              }}
            >
              {isSigningUp ? "Creating account..." : "Sign Up"}
            </button>
          </form>
        </div>
      )}

      {step === "user" && (
        <div>
          <div style={{ border: "1px solid #ddd", padding: "20px", borderRadius: "8px", marginBottom: "20px" }}>
            <h3>Step 1: Sign Up Result ✅</h3>
            <p><strong>API:</strong> POST /api/signup</p>
            <div style={{ backgroundColor: "#f5f5f5", padding: "10px", borderRadius: "4px", fontFamily: "monospace", fontSize: "12px" }}>
              <pre>{JSON.stringify(signupData, null, 2)}</pre>
            </div>
            <p style={{ color: "#666", marginTop: "10px" }}>
              The accessToken has been stored and will be automatically used for the /api/user call.
            </p>
          </div>

          <div style={{ border: "1px solid #ddd", padding: "20px", borderRadius: "8px", marginBottom: "20px" }}>
            <h3>Step 2: Get User Data</h3>
            <p><strong>API:</strong> GET /api/user (with Authorization: Bearer {signupData?.accessToken?.substring(0, 20)}...)</p>
            
            {isLoadingUser && <p>Loading user data...</p>}
            
            {userError && <div style={{ color: "red", padding: "10px", backgroundColor: "#ffebee", borderRadius: "4px" }}>
              Error loading user data: {JSON.stringify(userError, null, 2)}
            </div>}
            
            {user && (
              <div>
                <p style={{ color: "#28a745", fontWeight: "bold" }}>✅ Success! User data retrieved:</p>
                <div style={{ backgroundColor: "#f5f5f5", padding: "10px", borderRadius: "4px", fontFamily: "monospace", fontSize: "12px" }}>
                  <pre>{JSON.stringify(user, null, 2)}</pre>
                </div>
              </div>
            )}
          </div>

          <button
            onClick={resetDemo}
            style={{ 
              padding: "10px 20px", 
              backgroundColor: "#007bff", 
              color: "white", 
              border: "none",
              borderRadius: "4px",
              cursor: "pointer"
            }}
          >
            Reset Demo
          </button>
        </div>
      )}
    </div>
  );
};

export default AuthDemo;