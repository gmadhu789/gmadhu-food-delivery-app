import { useState } from "react";
import axios from "axios";
import bg from "./assets/admin-bg.jpg";

axios.interceptors.request.use((config) => {
  const token = localStorage.getItem("adminToken");
  if (token && !config.url.endsWith("/api/login")) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default function AdminGate({ children }) {
  const [token, setToken] = useState(localStorage.getItem("adminToken"));
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const login = async (e) => {
    e.preventDefault();
    try {
      const res = await axios.post((import.meta.env.VITE_API_URL || "http://localhost:9090") + "/api/login", { email, password });
      localStorage.setItem("adminToken", res.data.token);
      setToken(res.data.token);
    } catch {
      alert("Login nahi hua. Email, password aur backend check karo.");
    }
  };

  if (token) return children;

  return (
    <div
      className="d-flex align-items-center justify-content-center"
      style={{
        width: "100%",
        minHeight: "100vh",
        backgroundImage: `linear-gradient(rgba(0,0,0,0.5), rgba(0,0,0,0.5)), url(${bg})`,
        backgroundSize: "cover",
        backgroundPosition: "center",
      }}
    >
      <form onSubmit={login} className="bg-white p-4 rounded-4 shadow" style={{ width: 340 }}>
        <h3 className="text-center mb-3">Admin Login</h3>
        <input className="form-control mb-2" type="email" placeholder="Email"
          value={email} onChange={(e) => setEmail(e.target.value)} required />
        <input className="form-control mb-3" type="password" placeholder="Password"
          value={password} onChange={(e) => setPassword(e.target.value)} required />
        <button className="btn btn-danger w-100">Login</button>
      </form>
    </div>
  );
}