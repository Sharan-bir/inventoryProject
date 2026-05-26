import axiosInstance from "./axios";

export const getDashboardSummary = async () => {
  const response = await axiosInstance.get("dashboard/summary");
  return response.data;
};

export const getOrdersByStatus = async () => {
  const response = await axiosInstance.get("dashboard/orders-by-status");
  return response.data;
};

export const getRevenueByMonth = async (months = 6) => {
  const response = await axiosInstance.get(`dashboard/revenue-by-month?months=${months}`);
  return response.data;
};

export const getRevenueByDate = async (days = 7) => {
  const response = await axiosInstance.get(`dashboard/revenue-by-date?days=${days}`);
  return response.data;
};

export const getOrdersByDate = async (days = 7) => {
  const response = await axiosInstance.get(`dashboard/orders-by-date?days=${days}`);
  return response.data;
};

export const getTopProducts = async (months = 1) => {
  const response = await axiosInstance.get(`dashboard/top-products?months=${months}`);
  return response.data;
};

export const getRecentOrders = async () => {
  const response = await axiosInstance.get("orders?page=0&size=5");
  return response.data;
};

export const getLowStockProducts = async (threshold = 50, page = 0, size = 10) => {
  const response = await axiosInstance.get(`products/low-stock?threshold=${threshold}&page=${page}&size=${size}`);
  return response.data;
};
