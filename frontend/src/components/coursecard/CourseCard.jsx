import React from "react";
import "./courseCard.css";
import { server } from "../../main";
import { UserData } from "../../context/UserContext";
import { useNavigate } from "react-router-dom";
import toast from "react-hot-toast";
import axios from "axios";
import { CourseData } from "../../context/CourseContext";

const CourseCard = ({ course }) => {
  const navigate = useNavigate();
  const { user, isAuth } = UserData();
  const { fetchCourses } = CourseData();

  // DELETE COURSE
  const deleteHandler = async (id) => {
    if (window.confirm("Are you sure you want to delete this course?")) {
      try {
        const { data } = await axios.delete(`${server}/api/course/${id}`, {
          headers: {
            token: localStorage.getItem("token"),
          },
        });

        toast.success(data.message);
        fetchCourses();
      } catch (error) {
        toast.error(error.response?.data?.message || "Delete failed");
      }
    }
  };

  // Check subscription
  const isSubscribed =
    user &&
    user.subscriptions &&
    user.subscriptions.some((c) => c.id === course.id);

  return (
    <div className="course-card">
      <img
        src={`${server}/uploads/${course.image}`}
        alt={course.title}
        className="course-image"
      />

      <h3>{course.title}</h3>
      <p>Instructor - {course.createdBy}</p>
      <p>Duration - {course.duration} weeks</p>
      <p>Price - ₹{course.price}</p>

      {isAuth ? (
        user?.role === "admin" ? (
          <button
            onClick={() => navigate(`/course/study/${course.id}`)}
            className="common-btn"
          >
            Study
          </button>
        ) : isSubscribed ? (
          <button
            onClick={() => navigate(`/course/study/${course.id}`)}
            className="common-btn"
          >
            Study
          </button>
        ) : (
          <button
            onClick={() => navigate(`/course/${course.id}`)}
            className="common-btn"
          >
            Get Started
          </button>
        )
      ) : (
        <button onClick={() => navigate("/login")} className="common-btn">
          Get Started
        </button>
      )}

      {user?.role === "admin" && (
        <button
          onClick={() => deleteHandler(course.id)}
          className="common-btn"
          style={{ background: "red" }}
        >
          Delete
        </button>
      )}
    </div>
  );
};

export default CourseCard;
