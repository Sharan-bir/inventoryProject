import { useState, useEffect } from "react";
import { createProduct, updateProduct } from "../../api/productApi";

const ProductForm = ({ product, categories, onClose, onSuccess, onError }) => {
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState({});
  const [formData, setFormData] = useState({
    name: "",
    categoryId: "",
    description: "",
    price: "",
    quantity: "",
  });

  useEffect(() => {
    if (product) {
      setFormData({
        name: product.name || "",
        categoryId: product.categoryId || "",
        description: product.description || "",
        price: product.price || "",
        quantity: product.quantity || "",
      });
    }
  }, [product]);

  const validate = () => {
    const errs = {};
    if (!formData.name.trim()) errs.name = "Product name is required";
    if (!formData.categoryId) errs.categoryId = "Please select a category";
    const price = Number(formData.price);
    if (!formData.price || isNaN(price) || price <= 0) errs.price = "Price must be greater than ₹0";
    const qty = Number(formData.quantity);
    if (formData.quantity === "" || isNaN(qty) || qty < 0 || !Number.isInteger(qty))
      errs.quantity = "Quantity must be 0 or a positive whole number";
    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    if (errors[e.target.name]) setErrors({ ...errors, [e.target.name]: "" });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    try {
      setLoading(true);
      const payload = {
        ...formData,
        price: Number(formData.price),
        quantity: Number(formData.quantity),
      };
      if (product) {
        await updateProduct(product.id, payload);
      } else {
        await createProduct(payload);
      }
      onSuccess();
      onClose();
    } catch (error) {
      const parsed = error.parsedError || {};
      if (parsed.fields && Object.keys(parsed.fields).length > 0) {
        setErrors((prev) => ({ ...prev, ...parsed.fields }));
      } else {
        const msg = parsed.message || "Something went wrong";
        if (onError) onError(msg);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <form className="modal-form" onSubmit={handleSubmit}>
      <div className="form-group">
        <label>Product Name</label>
        <input type="text" name="name" value={formData.name} onChange={handleChange} placeholder="Enter product name" />
        {errors.name && <span className="field-error">{errors.name}</span>}
      </div>

      <div className="form-group">
        <label>Category</label>
        <div className="custom-select-wrap">
          <select name="categoryId" value={formData.categoryId} onChange={handleChange}>
            <option value="">Select Category</option>
            {categories.map((cat) => (
              <option key={cat.id} value={cat.id}>{cat.name}</option>
            ))}
          </select>
          <span className="select-arrow">▼</span>
        </div>
        {errors.categoryId && <span className="field-error">{errors.categoryId}</span>}
      </div>

      <div className="form-group">
        <label>Description</label>
        <textarea name="description" value={formData.description} onChange={handleChange} placeholder="Enter description" rows={3} />
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Price (₹)</label>
          <input type="number" name="price" value={formData.price} onChange={handleChange} placeholder="0.00" step="0.01" min="0" />
          {errors.price && <span className="field-error">{errors.price}</span>}
        </div>
        <div className="form-group">
          <label>Quantity</label>
          <input type="number" name="quantity" value={formData.quantity} onChange={handleChange} placeholder="0" min="0" step="1" />
          {errors.quantity && <span className="field-error">{errors.quantity}</span>}
        </div>
      </div>

      <button type="submit" className="btn-primary" disabled={loading}>
        {loading ? "Saving..." : product ? "Update Product" : "Create Product"}
      </button>
    </form>
  );
};

export default ProductForm;
