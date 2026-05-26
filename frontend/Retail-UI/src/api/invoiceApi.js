import axiosInstance from "./axios";

export const getInvoiceList = async (page = 0, size = 10, search = "") => {
  const params = { page, size };
  if (search) params.search = search;
  const response = await axiosInstance.get("/invoices", { params });
  return response.data;
};

export const generateInvoice = async (orderId) => {
  const response = await axiosInstance.post(`/orders/${orderId}/invoice`);
  return response.data;
};

export const getInvoice = async (orderId) => {
  const response = await axiosInstance.get(`/orders/${orderId}/invoice`);
  return response.data;
};

export const downloadInvoice = async (orderId) => {
  return axiosInstance.get(`/orders/${orderId}/invoice/download`, {
    responseType: "blob",
  });
};
