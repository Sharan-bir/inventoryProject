import axiosInstance from "./axios";

export const getOrders = async (page = 0, size = 10, search = "", sortBy = "createdAt", direction = "desc") => {
  const params = { page, size, sortBy, direction };
  if (search) params.search = search;
  const response = await axiosInstance.get("/orders", { params });
  return response.data;
};

export const getOrderById = async (id) => {
  const response = await axiosInstance.get(`/orders/${id}`);
  return response.data;
};

export const createOrder = async (data) => {
  const response = await axiosInstance.post("/orders", data);
  return response.data;
};

export const updateOrder = async (id, data) => {
  const response = await axiosInstance.patch(`/orders/${id}`, data);
  return response.data;
};

export const getOrderHistory = async (id) => {
  const response = await axiosInstance.get(`/orders/${id}/history`);
  return response.data;
};
