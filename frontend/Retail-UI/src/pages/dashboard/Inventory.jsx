import { useEffect, useState } from "react";
import DashboardLayout from "../../components/layout/DashboardLayout";
import ConfirmModal from "../../components/common/ConfirmModal";
import { getProducts, updateProduct, bulkUpdateInventory } from "../../api/productApi";
import "../../styles/inventory.css";

const Inventory = () => {
  const [products, setProducts] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(false);
  const [editQty, setEditQty] = useState({});
  const [savingId, setSavingId] = useState(null);
  const [confirmModal, setConfirmModal] = useState(null);

  const fetchProducts = async () => {
    setLoading(true);
    try {
      const res = await getProducts(page, 10, search);
      setProducts(res?.data?.content || []);
      setTotalPages(res?.data?.totalPages || 0);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchProducts();
  }, [page, search]);

  useEffect(() => {
    if (products.length > 0) {
      const qtyMap = {};
      products.forEach((p) => { qtyMap[p.id] = p.quantity; });
      setEditQty((prev) => {
        const merged = { ...qtyMap };
        Object.keys(prev).forEach((id) => {
          if (qtyMap[id] !== undefined) merged[id] = prev[id];
        });
        return merged;
      });
    }
  }, [products]);

  const dirtyProducts = products.filter((p) => {
    const qty = Number(editQty[p.id]);
    return !isNaN(qty) && Number.isInteger(qty) && qty >= 0 && qty !== p.quantity;
  });

  const handleBulkUpdate = () => {
    const updates = dirtyProducts.map((p) => ({
      productId: p.id,
      quantity: Number(editQty[p.id]),
    }));
    setConfirmModal({
      title: "Bulk Update Inventory",
      message: `Update quantities for ${updates.length} product(s)?`,
      type: "info",
      confirmLabel: "Update All",
      cancelLabel: "Cancel",
      onConfirm: async () => {
        setConfirmModal(null);
        setSavingId("bulk");
        try {
          await bulkUpdateInventory(updates);
          fetchProducts();
        } catch (err) {
          setConfirmModal({
            title: "Error",
            message: err?.response?.data?.message || "Failed to bulk update",
            type: "danger",
            confirmLabel: "OK",
            onConfirm: () => setConfirmModal(null),
          });
        } finally {
          setSavingId(null);
        }
      },
      onCancel: () => setConfirmModal(null),
    });
  };

  const handleUpdate = (productId) => {
    const newQty = Number(editQty[productId]);
    const product = products.find((p) => p.id === productId);
    if (isNaN(newQty) || newQty < 0 || !Number.isInteger(newQty)) {
      setConfirmModal({
        title: "Invalid Quantity",
        message: "Quantity must be a positive whole number.",
        type: "danger",
        confirmLabel: "OK",
        onConfirm: () => setConfirmModal(null),
      });
      return;
    }
    if (newQty === product.quantity) {
      setConfirmModal({
        title: "No Change",
        message: `Quantity for "${product.name}" is already ${newQty}.`,
        type: "info",
        confirmLabel: "OK",
        onConfirm: () => setConfirmModal(null),
      });
      return;
    }
    setConfirmModal({
      title: "Update Quantity",
      message: `Change "${product.name}" quantity from ${product.quantity} to ${newQty}?`,
      type: "info",
      confirmLabel: "Update",
      cancelLabel: "Cancel",
      onConfirm: async () => {
        setConfirmModal(null);
        setSavingId(productId);
        try {
          await updateProduct(productId, { quantity: newQty });
          fetchProducts();
        } catch (err) {
          setConfirmModal({
            title: "Error",
            message: err?.response?.data?.message || "Failed to update quantity",
            type: "danger",
            confirmLabel: "OK",
            onConfirm: () => setConfirmModal(null),
          });
        } finally {
          setSavingId(null);
        }
      },
      onCancel: () => setConfirmModal(null),
    });
  };

  return (
    <DashboardLayout>
      <div className="page-container">
        <div className="page-header">
          <h1>Inventory</h1>
        </div>

        <div className="search-bar">
          <input
            type="text"
            placeholder="Search products..."
            value={search}
            onChange={(e) => { setSearch(e.target.value); setPage(0); }}
          />
        </div>

        {dirtyProducts.length > 0 && (
          <div className="bulk-update-bar">
            <button
              className="bulk-update-btn"
              onClick={handleBulkUpdate}
              disabled={savingId === "bulk"}
            >
              {savingId === "bulk" ? "Saving..." : `Bulk Update (${dirtyProducts.length})`}
            </button>
          </div>
        )}

        <div className="inventory-summary">
          <div className="summary-card">
            <span className="summary-label">Total Products</span>
            <span className="summary-value">{products.length}</span>
          </div>
          <div className="summary-card">
            <span className="summary-label">Low Stock (&lt;10)</span>
            <span className="summary-value warning">{products.filter((p) => p.quantity < 10 && p.quantity > 0).length}</span>
          </div>
          <div className="summary-card">
            <span className="summary-label">Out of Stock</span>
            <span className="summary-value danger">{products.filter((p) => p.quantity === 0).length}</span>
          </div>
        </div>

        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Product</th>
                <th>Category</th>
                <th>Current Stock</th>
                <th>New Quantity</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr><td colSpan={5} className="text-center">Loading...</td></tr>
              ) : products.length === 0 ? (
                <tr><td colSpan={5} className="text-center">No products found</td></tr>
              ) : (
                products.map((p) => (
                  <tr key={p.id}>
                    <td className="product-name">{p.name}</td>
                    <td><span className="category-tag">{p.categoryName}</span></td>
                    <td>
                      <span className={`stock-badge ${p.quantity === 0 ? "out" : p.quantity < 10 ? "low" : "ok"}`}>
                        {p.quantity}
                      </span>
                    </td>
                    <td>
                      <div className="qty-input-wrap">
                        <button
                          className="qty-btn"
                          onClick={() => setEditQty({ ...editQty, [p.id]: Math.max(0, (editQty[p.id] || 0) - 1) })}
                        >−</button>
                        <input
                          type="number"
                          className="qty-field"
                          value={editQty[p.id] ?? p.quantity}
                          onChange={(e) => setEditQty({ ...editQty, [p.id]: parseInt(e.target.value) || 0 })}
                          min="0"
                        />
                        <button
                          className="qty-btn"
                          onClick={() => setEditQty({ ...editQty, [p.id]: (editQty[p.id] || 0) + 1 })}
                        >+</button>
                      </div>
                    </td>
                    <td>
                      <button
                        className="action-btn"
                        onClick={() => handleUpdate(p.id)}
                        disabled={savingId === p.id || savingId === "bulk"}
                      >
                        {savingId === p.id ? "Saving..." : "Update"}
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
          <span>Page {page + 1} of {totalPages}</span>
          <button disabled={page >= totalPages - 1} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      </div>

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
    </DashboardLayout>
  );
};

export default Inventory;
