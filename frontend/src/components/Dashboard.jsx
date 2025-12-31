import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";
import "../styles/dashboard.css";

export default function Dashboard() {
  const [user, setUser] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem("token");

    if (!token) {
      navigate("/login");
      return;
    }

    api.get("/users/me")
      .then((res) => setUser(res.data))
      .catch(() => {
        alert("Unauthorized");
        navigate("/login");
      });
  }, [navigate]);

  const goToChat = () => {
    navigate("/chat");
  };

  const handleLogout = () => {
    localStorage.removeItem("token");   // clear JWT
    navigate("/login");                 // redirect
  };

  return (
    <div className="dashboard-page">
      <div className="dashboard-card">
        <h2>Dashboard</h2>

        {user ? (
          <>
            <p>
              Welcome back, <strong>{user.username}</strong> 👋
            </p>

            <button onClick={goToChat} className="chat-btn">
              Open Chat
            </button>

            <button onClick={handleLogout} className="logout-btn">
              Logout
            </button>
          </>
        ) : (
          <p className="loading">Loading...</p>
        )}
      </div>
    </div>
  );
}
