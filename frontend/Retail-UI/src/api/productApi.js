import axiosInstance from "./axios";

export const getProducts = async (
  page = 0,
  size = 10,
  search = "",
  categoryId = ""
) => {

  let url =
    `products?page=${page}&size=${size}`;

  if (search) {
    url += `&search=${search}`;
  }

  if (categoryId) {
    url += `&categoryId=${categoryId}`;
  }

  const response = await axiosInstance.get(url);

  return response.data;
};

export const getProductById = async (id) => {

  const response =
    await axiosInstance.get(`products/${id}`);

  return response.data;
};

export const createProduct = async (data) => {

  const response =
    await axiosInstance.post("products", data);

  return response.data;
};

export const updateProduct = async (id, data) => {

  const response =
    await axiosInstance.patch(`products/${id}`, data);

  return response.data;
};

export const deleteProduct = async (id) => {

  const response =
    await axiosInstance.delete(`products/${id}`);

  return response.data;
};

export const bulkUpdateInventory = async (products) => {

  const response =
    await axiosInstance.patch("products/bulk-inventory", { products });

  return response.data;
};