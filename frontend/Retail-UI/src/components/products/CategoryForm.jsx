import { useState } from "react";
import { createCategory } from "../../api/categoryApi";

const CategoryForm = ({ onClose, onSuccess, onError }) => {
  const [name, setName] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!name.trim()) { setError("Category name is required"); return; }
    try {
      setLoading(true);
      await createCategory({ name: name.trim() });
      onSuccess();
      onClose();
    } catch (error) {
      const msg = error?.response?.data?.message || "Failed to create category";
      setError(msg);
      if (onError) onError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <form className="modal-form" onSubmit={handleSubmit}>
      <div className="form-group">
        <label>Category Name</label>
        <input
          type="text"
          placeholder="Enter category name"
          value={name}
          onChange={(e) => { setName(e.target.value); setError(""); }}
        />
        {error && <span className="field-error">{error}</span>}
      </div>
      <button type="submit" className="btn-primary" disabled={loading}>
        {loading ? "Saving..." : "Create Category"}
      </button>
    </form>
  );
};

export default CategoryForm;
