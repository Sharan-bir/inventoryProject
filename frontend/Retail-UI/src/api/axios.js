import axios from "axios";
import Cookies from "js-cookie";
import { getApiErrors } from "../utils/formErrors";

const axiosInstance = axios.create({
  baseURL: "http://localhost:8000/api/",
  headers: {
    "Content-Type": "application/json",
  },
});

axiosInstance.interceptors.request.use(
  (config) => {
    const token = Cookies.get("accessToken");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    const parsed = getApiErrors(error);
    error.parsedError = parsed;
    return Promise.reject(error);
  }
);

export default axiosInstance;
