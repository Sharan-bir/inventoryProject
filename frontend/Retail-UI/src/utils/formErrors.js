export const getApiErrors = (err) => {
  const data = err?.response?.data;
  if (!data) return { message: "Network error. Please check your connection.", fields: {} };
  return {
    message: data.message || "An unexpected error occurred",
    fields: typeof data.error === "object" && data.error !== null ? data.error : {},
    status: data.status,
  };
};

export const validateEmail = (email) => {
  const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return regex.test(email);
};

export const validatePhone = (phone) => {
  const regex = /^\+?[0-9\s\-()]{7,20}$/;
  return regex.test(phone);
};
