import axiosInstance from "./axios";

export const getCustomers = async (page = 0, size = 10, search = "", sortBy = "createdAt", direction = "desc") => {
  const params = { page, size, sortBy, direction };
  if (search) params.search = search;
  const response = await axiosInstance.get("/customers", { params });
  return response.data;
};

export const getCustomerById = async (id) => {
  const response = await axiosInstance.get(`/customers/${id}`);
  return response.data;
};

export const createCustomer = async (data) => {
  const response = await axiosInstance.post("/customers", data);
  return response.data;
};

export const updateCustomer = async (id, data) => {
  const response = await axiosInstance.patch(`/customers/${id}`, data);
  return response.data;
};

export const deleteCustomer = async (id) => {
  const response = await axiosInstance.delete(`/customers/${id}`);
  return response.data;
};
