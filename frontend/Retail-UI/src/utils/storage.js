import Cookies from "js-cookie";

export const saveAuthData = (data) => {
  Cookies.set("accessToken", data.token);

  localStorage.setItem("userId", data.id);

  localStorage.setItem("email", data.email);
};

export const logoutUser = () => {
  Cookies.remove("accessToken");

  localStorage.removeItem("userId");

  localStorage.removeItem("email");
};

export const isAuthenticated = () => {
  return !!Cookies.get("accessToken");
};