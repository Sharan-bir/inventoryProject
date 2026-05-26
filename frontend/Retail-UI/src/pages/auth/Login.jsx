import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";

import Input from "../../components/common/Input";
import Button from "../../components/common/Button";

import { loginUser } from "../../api/authApi";

import {
  validateEmail,
  validatePassword,
} from "../../utils/validators";

import { saveAuthData } from "../../utils/storage";

import "../../styles/auth.css";

const Login = () => {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    email: "",
    password: "",
  });

  const [errors, setErrors] = useState({});

  const [backendError, setBackendError] = useState("");

  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setBackendError("");

    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const validateForm = () => {
    let newErrors = {};

    if (!validateEmail(formData.email)) {
      newErrors.email = "Invalid email";
    }

    if (!validatePassword(formData.password)) {
      newErrors.password =
        "Password should be at least 8 characters";
    }

    setErrors(newErrors);

    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) return;

    try {
      setLoading(true);

      const response = await loginUser(formData);

      if (response.success) {
        saveAuthData(response.data);

        navigate("/dashboard");
      } else {
        setBackendError(response.message);
      }
    } catch (error) {

      setBackendError(
        error?.response?.data?.message ||
        "Something went wrong"
      );

    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">

      <form className="auth-form" onSubmit={handleSubmit}>

        <h2>Login</h2>

        {backendError && (
          <p className="backend-error">
            {backendError}
          </p>
        )}

        <Input
          label="Email"
          type="email"
          name="email"
          value={formData.email}
          onChange={handleChange}
          placeholder="Enter email"
          error={errors.email}
        />

        <Input
          label="Password"
          type="password"
          name="password"
          value={formData.password}
          onChange={handleChange}
          placeholder="Enter password"
          error={errors.password}
        />

        <Button
          text="Login"
          loading={loading}
        />

        <p className="redirect-text">
          Don't have an account?
          <Link to="/register"> Register</Link>
        </p>

      </form>

    </div>
  );
};

export default Login;