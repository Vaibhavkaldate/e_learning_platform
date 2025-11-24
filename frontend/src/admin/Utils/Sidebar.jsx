import React from "react";
import "./common.css";
import { Link, useNavigate } from "react-router-dom";
import { AiFillHome, AiOutlineLogout } from "react-icons/ai";
import { FaBook, FaUserAlt } from "react-icons/fa";
import { UserData } from "../../context/UserContext";

const Sidebar = () => {
  const { user } = UserData();
  const navigate = useNavigate();

  // Proper logout
  const logoutHandler = () => {
    localStorage.removeItem("token");
    navigate("/login");
  };

  return (
    <div className="sidebar">
      <ul>
        <li>
          <Link to="/admin/dashboard">
            <div className="icon"><AiFillHome /></div>
            <span>Home</span>
          </Link>
        </li>

        <li>
          <Link to="/admin/course">
            <div className="icon"><FaBook /></div>
            <span>Courses</span>
          </Link>
        </li>

        {/* FIXED: show Users only for admin */}
        {user && user.role === "admin" && (
          <li>
            <Link to="/admin/users">
              <div className="icon"><FaUserAlt /></div>
              <span>Users</span>
            </Link>
          </li>
        )}

        <li onClick={logoutHandler} style={{ cursor: "pointer" }}>
          <div className="icon"><AiOutlineLogout /></div>
          <span>Logout</span>
        </li>
      </ul>
    </div>
  );
};

export default Sidebar;
