import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";

import Input from "../../components/common/Input";
import Button from "../../components/common/Button";

import { registerUser } from "../../api/authApi";

import {
  validateEmail,
  validatePassword,
} from "../../utils/validators";

import { saveAuthData } from "../../utils/storage";

import "../../styles/auth.css";

const Register = () => {

  const navigate = useNavigate();

  const [loading, setLoading] = useState(false);

  const [backendError, setBackendError] = useState("");

  const [errors, setErrors] = useState({});

  const [formData, setFormData] = useState({
    email: "",
    password: "",
    confirmPassword: "",
  });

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
        "Password must be at least 8 characters";
    }

    if (
      formData.password !== formData.confirmPassword
    ) {
      newErrors.confirmPassword =
        "Passwords do not match";
    }

    setErrors(newErrors);

    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {

    e.preventDefault();

    if (!validateForm()) return;

    try {

      setLoading(true);

      const response = await registerUser(formData);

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

        <h2>Create Account</h2>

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

        <Input
          label="Confirm Password"
          type="password"
          name="confirmPassword"
          value={formData.confirmPassword}
          onChange={handleChange}
          placeholder="Confirm password"
          error={errors.confirmPassword}
        />

        <Button
          text="Create Account"
          loading={loading}
        />

        <p className="redirect-text">
          Already have an account?
          <Link to="/"> Login</Link>
        </p>

      </form>

    </div>
  );
};

export default Register;