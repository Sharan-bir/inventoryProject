import { useEffect, useState } from "react";
import DashboardLayout from "../../components/layout/DashboardLayout";
import Modal from "../../components/common/Model";
import ConfirmModal from "../../components/common/ConfirmModal";
import ProductForm from "../../components/products/ProductForm";
import CategoryForm from "../../components/products/CategoryForm";
import ProductDetails from "../../components/products/ProductDetails";
import { getProducts, deleteProduct } from "../../api/productApi";
import { getCategories } from "../../api/categoryApi";
import "../../styles/products.css";

const Products = () => {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState("");
  const [filterCategoryId, setFilterCategoryId] = useState("");
  const [showProductModal, setShowProductModal] = useState(false);
  const [showCategoryModal, setShowCategoryModal] = useState(false);
  const [showDetailsModal, setShowDetailsModal] = useState(false);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [confirmModal, setConfirmModal] = useState(null);
  const [errorModal, setErrorModal] = useState(null);

  useEffect(() => { fetchProducts(); }, [page, search, filterCategoryId]);
  useEffect(() => { fetchCategories(); }, []);

  const fetchProducts = async () => {
    try {
      const res = await getProducts(page, 10, search, filterCategoryId);
      setProducts(res?.data?.content || []);
      setTotalPages(res?.data?.totalPages || 0);
      setTotalElements(res?.data?.totalElements || 0);
    } catch (error) {
      console.log(error);
    }
  };

  const fetchCategories = async () => {
    try {
      const res = await getCategories();
      setCategories(res?.data || []);
    } catch (error) {
      console.log(error);
    }
  };

  const handleDeleteProduct = (product) => {
    setConfirmModal({
      title: "Delete Product",
      message: `Are you sure you want to delete "${product.name}"? This action cannot be undone.`,
      type: "danger",
      confirmLabel: "Delete",
      cancelLabel: "Cancel",
      onConfirm: async () => {
        setConfirmModal(null);
        try {
          await deleteProduct(product.id);
          fetchProducts();
        } catch (error) {
          setErrorModal({
            title: "Delete Failed",
            message: error?.response?.data?.message || "Failed to delete product",
            type: "danger",
            confirmLabel: "OK",
            onConfirm: () => setErrorModal(null),
          });
        }
      },
      onCancel: () => setConfirmModal(null),
    });
  };

  return (
    <DashboardLayout>
      <div className="page-container">
        <div className="page-header">
          <h1>Products</h1>
          <div className="page-header-actions">
            <button className="btn-primary" onClick={() => { setSelectedProduct(null); setShowProductModal(true); }}>
              + New Product
            </button>
            <button className="btn-secondary" onClick={() => setShowCategoryModal(true)}>
              + New Category
            </button>
          </div>
        </div>

        <div className="search-bar">
          <input
            type="text"
            placeholder="Search products..."
            value={search}
            onChange={(e) => { setSearch(e.target.value); setPage(0); }}
          />
          <div className="custom-select-wrap">
            <select value={filterCategoryId} onChange={(e) => { setFilterCategoryId(e.target.value); setPage(0); }}>
              <option value="">All Categories</option>
              {categories.map((cat) => (
                <option key={cat.id} value={cat.id}>{cat.name}</option>
              ))}
            </select>
            <span className="select-arrow">▼</span>
          </div>
        </div>

        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Category</th>
                <th>Price</th>
                <th>Quantity</th>
                <th>Created</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {products.length === 0 ? (
                <tr><td colSpan={6} className="text-center">No products found</td></tr>
              ) : (
                products.map((product) => (
                  <tr key={product.id}>
                    <td className="product-name">{product.name}</td>
                    <td><span className="category-tag">{product.categoryName}</span></td>
                    <td className="price-cell">₹{Number(product.price).toFixed(2)}</td>
                    <td>
                      <span className={`qty-badge ${product.quantity === 0 ? "out" : product.quantity < 10 ? "low" : ""}`}>
                        {product.quantity}
                      </span>
                    </td>
                    <td>{new Date(product.createdAt).toLocaleDateString()}</td>
                    <td className="actions-cell">
                      <button className="action-btn" onClick={() => { setSelectedProduct(product); setShowDetailsModal(true); }}>
                        View
                      </button>
                      <button className="action-btn edit" onClick={() => { setSelectedProduct(product); setShowProductModal(true); }}>
                        Edit
                      </button>
                      <button className="action-btn delete" onClick={() => handleDeleteProduct(product)}>
                        Delete
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {page + 1} of {totalPages} ({totalElements} products)</span>
          <button disabled={page >= totalPages - 1} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      </div>

      {showProductModal && (
        <Modal title={selectedProduct ? "Edit Product" : "Create Product"} onClose={() => { setShowProductModal(false); setSelectedProduct(null); }}>
          <ProductForm
            product={selectedProduct}
            categories={categories}
            onClose={() => { setShowProductModal(false); setSelectedProduct(null); }}
            onSuccess={() => { fetchProducts(); fetchCategories(); }}
            onError={(msg) => setErrorModal({
              title: "Error", message: msg, type: "danger", confirmLabel: "OK",
              onConfirm: () => setErrorModal(null),
            })}
          />
        </Modal>
      )}

      {showCategoryModal && (
        <Modal title="Create Category" onClose={() => setShowCategoryModal(false)}>
          <CategoryForm
            onClose={() => setShowCategoryModal(false)}
            onSuccess={() => { fetchCategories(); fetchProducts(); }}
            onError={(msg) => setErrorModal({
              title: "Error", message: msg, type: "danger", confirmLabel: "OK",
              onConfirm: () => setErrorModal(null),
            })}
          />
        </Modal>
      )}

      {showDetailsModal && selectedProduct && (
        <Modal title="Product Details" onClose={() => setShowDetailsModal(false)}>
          <ProductDetails product={selectedProduct} />
        </Modal>
      )}

      {confirmModal && (
        <ConfirmModal
          title={confirmModal.title}
          message={confirmModal.message}
          type={confirmModal.type}
          confirmLabel={confirmModal.confirmLabel}
          cancelLabel={confirmModal.cancelLabel}
          onConfirm={confirmModal.onConfirm}
          onCancel={confirmModal.onCancel}
        />
      )}

      {errorModal && (
        <ConfirmModal
          title={errorModal.title}
          message={errorModal.message}
          type={errorModal.type}
          confirmLabel={errorModal.confirmLabel}
          onConfirm={errorModal.onConfirm}
          onCancel={errorModal.onConfirm}
        />
      )}
    </DashboardLayout>
  );
};

export default Products;
