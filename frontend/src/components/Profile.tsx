import React from "react";
import { useGetUserQuery } from "../apis/auth";
import { useDispatch } from "react-redux";
import { useNavigate } from "react-router-dom";
import { logoutUser } from "../store/slices/authSlice";

const Profile: React.FC = () => {
  const { data: user, error, isLoading } = useGetUserQuery();
  const dispatch = useDispatch();
  const navigate = useNavigate();

  const handleLogout = () => {
    dispatch(logoutUser());
    navigate("/signin");
  };

  if (isLoading) return <div style={{ textAlign: "center", padding: "50px" }}>Loading...</div>;
  if (error) return <div style={{ textAlign: "center", padding: "50px" }}>Error loading profile</div>;

  return (
    <div style={{ maxWidth: "600px", margin: "50px auto", padding: "20px" }}>
      <h2>User Profile</h2>
      <div style={{ marginBottom: "20px" }}>
        <p><strong>ID:</strong> {user?.id}</p>
        <p><strong>Name:</strong> {user?.name}</p>
        <p><strong>Email:</strong> {user?.email}</p>
      </div>
      <button
        onClick={handleLogout}
        style={{
          padding: "10px 20px",
          backgroundColor: "#dc3545",
          color: "white",
          border: "none",
          cursor: "pointer"
        }}
      >
        Logout
      </button>
    </div>
  );
};

export default Profile;