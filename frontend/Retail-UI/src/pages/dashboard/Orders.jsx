import { useState, useEffect } from "react";
import DashboardLayout from "../../components/layout/DashboardLayout";
import Modal from "../../components/common/Model";
import ConfirmModal from "../../components/common/ConfirmModal";
import SearchableSelect from "../../components/common/SearchableSelect";
import { getOrders, createOrder, updateOrder } from "../../api/orderApi";
import { getProducts } from "../../api/productApi";
import { getCustomers } from "../../api/customerApi";
import { generateInvoice, getInvoice, downloadInvoice } from "../../api/invoiceApi";
import "../../styles/orders.css";

const statusColors = {
  PLACED: "#6366f1",
  PROCESSING: "#f59e0b",
  SHIPPED: "#3b82f6",
  DELIVERED: "#10b981",
  CANCELLED: "#ef4444",
};

const Orders = () => {
  const [orders, setOrders] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState("");
  const [sortBy, setSortBy] = useState("createdAt");
  const [sortDir, setSortDir] = useState("desc");
  const [loading, setLoading] = useState(false);
  const [showCreate, setShowCreate] = useState(false);
  const [showEdit, setShowEdit] = useState(false);
  const [showTimeline, setShowTimeline] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [products, setProducts] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [invoiceInfo, setInvoiceInfo] = useState(null);
  const [confirmModal, setConfirmModal] = useState(null);

  const [createForm, setCreateForm] = useState({
    customerId: "",
    products: [{ productId: "", quantity: 1 }],
    deliveryAddress: "",
    deliveryDate: "",
    useCustomerAddress: false,
  });
  const [createErrors, setCreateErrors] = useState({});

  const [editForm, setEditForm] = useState({
    deliveryAddress: "",
    deliveryDate: "",
    paymentStatus: "",
    paymentDueDate: "",
    status: "",
  });
  const [editErrors, setEditErrors] = useState({});

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const data = await getOrders(page, 10, search, sortBy, sortDir);
      setOrders(data.data.content);
      setTotalPages(data.data.totalPages);
      setTotalElements(data.data.totalElements);
    } catch (err) {
      console.error("Failed to fetch orders", err);
    } finally {
      setLoading(false);
    }
  };

  const fetchProducts = async () => {
    try {
      const data = await getProducts(0, 100);
      setProducts(data.data.content || []);
    } catch (err) {
      console.error("Failed to fetch products", err);
    }
  };

  const fetchCustomers = async () => {
    try {
      const data = await getCustomers(0, 100, "", "firstName", "asc");
      setCustomers(data.data.content || []);
    } catch (err) {
      console.error("Failed to fetch customers", err);
    }
  };

  useEffect(() => { fetchOrders(); }, [page, search, sortBy, sortDir]);

  const handleSearch = (e) => { setSearch(e.target.value); setPage(0); };

  const openCreate = () => {
    fetchProducts();
    fetchCustomers();
    setCreateForm({
      customerId: "",
      products: [{ productId: "", quantity: 1 }],
      deliveryAddress: "",
      deliveryDate: "",
      useCustomerAddress: false,
    });
    setCreateErrors({});
    setShowCreate(true);
  };

  const selectedCustomer = customers.find((c) => c.id === parseInt(createForm.customerId));

  const handleCreateProductChange = (index, field, value) => {
    const items = [...createForm.products];
    items[index] = { ...items[index], [field]: value };
    setCreateForm({ ...createForm, products: items });
  };

  const addProductRow = () => {
    setCreateForm({
      ...createForm,
      products: [...createForm.products, { productId: "", quantity: 1 }],
    });
  };

  const removeProductRow = (index) => {
    if (createForm.products.length === 1) return;
    setCreateForm({ ...createForm, products: createForm.products.filter((_, i) => i !== index) });
  };

  const validateCreateForm = () => {
    const errors = {};
    if (!createForm.customerId) errors.customerId = "Please select a customer";
    createForm.products.forEach((item, i) => {
      if (!item.productId) errors[`products.${i}.productId`] = `Product ${i + 1}: select a product`;
      if (!item.quantity || parseInt(item.quantity) < 1) errors[`products.${i}.quantity`] = `Product ${i + 1}: quantity must be at least 1`;
    });
    if (!createForm.useCustomerAddress && !createForm.deliveryAddress.trim()) {
      errors.deliveryAddress = "Delivery address is required (or check 'Use customer address')";
    }
    if (createForm.deliveryDate) {
      const d = new Date(createForm.deliveryDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      if (d < today) errors.deliveryDate = "Delivery date cannot be in the past";
    }
    setCreateErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    setCreateErrors({});
    if (!validateCreateForm()) return;
    try {
      const payload = {
        customerId: parseInt(createForm.customerId),
        products: createForm.products.map((p) => ({
          productId: parseInt(p.productId),
          quantity: parseInt(p.quantity),
        })),
        deliveryDate: createForm.deliveryDate || undefined,
      };
      if (createForm.useCustomerAddress) {
        payload.useCustomerAddress = true;
      } else {
        payload.deliveryAddress = createForm.deliveryAddress.trim();
      }
      await createOrder(payload);
      setShowCreate(false);
      fetchOrders();
    } catch (err) {
      const parsed = err.parsedError || {};
      if (parsed.fields && Object.keys(parsed.fields).length > 0) {
        setCreateErrors(parsed.fields);
      } else {
        setConfirmModal({
          title: "Error",
          message: parsed.message || "Failed to create order",
          type: "danger",
          confirmLabel: "OK",
          onConfirm: () => setConfirmModal(null),
        });
      }
    }
  };

  const openEdit = (order) => {
    setSelectedOrder(order);
    setEditErrors({});
    setEditForm({
      deliveryAddress: order.deliveryAddress || "",
      deliveryDate: order.deliveryDate ? order.deliveryDate.split("T")[0] : "",
      paymentStatus: order.paymentStatus || "",
      paymentDueDate: order.paymentDueDate ? order.paymentDueDate.split("T")[0] : "",
      status: order.status,
    });
    setShowEdit(true);
  };

  const validateEditForm = () => {
    const errors = {};
    if (editForm.deliveryDate) {
      const d = new Date(editForm.deliveryDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      if (d < today) errors.deliveryDate = "Delivery date cannot be in the past";
    }
    if (editForm.paymentDueDate) {
      const d = new Date(editForm.paymentDueDate);
      if (isNaN(d.getTime())) errors.paymentDueDate = "Invalid date format";
    }
    setEditErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleEdit = async (e) => {
    e.preventDefault();
    setEditErrors({});
    if (!validateEditForm()) return;
    try {
      const payload = {};
      if (editForm.deliveryAddress) payload.deliveryAddress = editForm.deliveryAddress;
      if (editForm.deliveryDate) payload.deliveryDate = editForm.deliveryDate;
      if (editForm.paymentDueDate) payload.paymentDueDate = editForm.paymentDueDate;
      if (editForm.paymentStatus) payload.paymentStatus = editForm.paymentStatus;
      if (editForm.status && editForm.status !== selectedOrder.status) payload.status = editForm.status;
      await updateOrder(selectedOrder.id, payload);
      setShowEdit(false);
      setSelectedOrder(null);
      fetchOrders();
    } catch (err) {
      const parsed = err.parsedError || {};
      if (parsed.fields && Object.keys(parsed.fields).length > 0) {
        setEditErrors(parsed.fields);
      } else {
        setConfirmModal({
          title: "Error",
          message: parsed.message || "Failed to update order",
          type: "danger",
          confirmLabel: "OK",
          onConfirm: () => setConfirmModal(null),
        });
      }
    }
  };

  const openTimeline = (order) => {
    setSelectedOrder(order);
    setInvoiceInfo(null);
    setShowTimeline(true);
    fetchInvoiceInfo(order.id);
  };

  const fetchInvoiceInfo = async (orderId) => {
    try {
      const data = await getInvoice(orderId);
      if (data.success) setInvoiceInfo(data.data);
    } catch { setInvoiceInfo(null); }
  };

  const handleGenerateInvoice = async (orderId) => {
    try {
      await generateInvoice(orderId);
      fetchInvoiceInfo(orderId);
    } catch (err) { console.error(err); }
  };

  const handleDownloadInvoice = async (orderId) => {
    try {
      const res = await downloadInvoice(orderId);
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `invoice-${orderId}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (err) { console.error(err); }
  };

  const formatDate = (d) => d ? new Date(d).toLocaleDateString("en-US", { year: "numeric", month: "short", day: "numeric" }) : "N/A";
  const formatDateTime = (d) => d ? new Date(d).toLocaleString("en-US", { year: "numeric", month: "short", day: "numeric", hour: "2-digit", minute: "2-digit" }) : "";

  const totalItems = selectedOrder?.items?.reduce((sum, i) => sum + i.quantity, 0) || 0;
  const isOverdue = selectedOrder?.paymentDueDate && selectedOrder?.paymentStatus === "UNPAID"
    && new Date(selectedOrder.paymentDueDate) < new Date();

  return (
    <DashboardLayout>
      <div className="page-container">
        <div className="page-header">
          <h1>Orders</h1>
          <button className="btn-primary" onClick={openCreate}>+ New Order</button>
        </div>

        <div className="search-bar">
          <input type="text" placeholder="Search by order ID or customer name..." value={search} onChange={handleSearch} />
          <div className="sort-filter">
            <label>Sort:</label>
            <div className="custom-select-wrap" style={{ width: "auto", minWidth: 130 }}>
              <select value={`${sortBy}-${sortDir}`} onChange={(e) => { const [s, d] = e.target.value.split("-"); setSortBy(s); setSortDir(d); setPage(0); }}>
                <option value="createdAt-desc">Newest First</option>
                <option value="createdAt-asc">Oldest First</option>
                <option value="totalPrice-desc">Highest Price</option>
                <option value="totalPrice-asc">Lowest Price</option>
                <option value="status-asc">Status A-Z</option>
                <option value="status-desc">Status Z-A</option>
              </select>
              <span className="select-arrow">▼</span>
            </div>
          </div>
        </div>

        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Order ID</th>
                <th>Customer</th>
                <th>Total</th>
                <th>Status</th>
                <th>Payment</th>
                <th>Delivery Date</th>
                <th>Created</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr><td colSpan={8} className="text-center">Loading...</td></tr>
              ) : orders.length === 0 ? (
                <tr><td colSpan={8} className="text-center">No orders found</td></tr>
              ) : (
                orders.map((order) => (
                  <tr key={order.id}>
                    <td className="order-id-cell">{order.orderId}</td>
                    <td>{order.customerName}</td>
                    <td>₹{Number(order.totalPrice).toFixed(2)}</td>
                    <td>
                      <span className="status-badge" style={{ background: statusColors[order.status] || "#6b7280" }}>
                        {order.status}
                      </span>
                    </td>
                    <td>
                      <span className={`payment-badge ${order.paymentStatus === "PAID" ? "paid" : order.paymentDueDate && new Date(order.paymentDueDate) < new Date() ? "overdue" : "unpaid"}`}>
                        {order.paymentStatus === "PAID" ? "Paid" : order.paymentDueDate && new Date(order.paymentDueDate) < new Date() ? "Overdue" : "Unpaid"}
                      </span>
                    </td>
                    <td>{formatDate(order.deliveryDate)}</td>
                    <td>{formatDate(order.createdAt)}</td>
                    <td className="actions-cell">
                      <button className="action-btn" onClick={() => openTimeline(order)}>View</button>
                      <button className="action-btn edit" onClick={() => openEdit(order)}>Edit</button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {page + 1} of {totalPages} ({totalElements} total)</span>
          <button disabled={page >= totalPages - 1} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      </div>

      {/* Create Modal */}
      {showCreate && (
        <Modal title="Create Order" onClose={() => setShowCreate(false)}>
          <form onSubmit={handleCreate} className="modal-form">
            <div className="form-group">
              <label>Customer</label>
              <SearchableSelect
                options={customers.map((c) => ({ id: c.id, label: `${c.firstName} ${c.lastName || ""} (${c.email})` }))}
                value={createForm.customerId}
                onChange={(val) => { setCreateForm({ ...createForm, customerId: val }); setCreateErrors({ ...createErrors, customerId: "" }); }}
                placeholder="Search customer..."
                labelKey="label"
                valueKey="id"
              />
              {createErrors.customerId && <span className="field-error">{createErrors.customerId}</span>}
            </div>

            <div className="form-section">
              <label>Products</label>
              {createForm.products.map((item, index) => (
                <div key={index} className="product-row">
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <SearchableSelect
                      options={products.map((p) => ({ id: p.id, label: `${p.name} - ₹${Number(p.price).toFixed(2)} (${p.quantity} in stock)` }))}
                      value={item.productId}
                      onChange={(val) => { handleCreateProductChange(index, "productId", val); setCreateErrors({ ...createErrors, [`products.${index}.productId`]: "" }); }}
                      placeholder="Search product..."
                      labelKey="label"
                      valueKey="id"
                    />
                  </div>
                  <input type="number" min="1" value={item.quantity} onChange={(e) => { handleCreateProductChange(index, "quantity", e.target.value); setCreateErrors({ ...createErrors, [`products.${index}.quantity`]: "" }); }} className="qty-input" required />
                  <button type="button" className="remove-btn" onClick={() => removeProductRow(index)}>X</button>
                  {createErrors[`products.${index}.productId`] && <span className="field-error">{createErrors[`products.${index}.productId`]}</span>}
                  {createErrors[`products.${index}.quantity`] && <span className="field-error">{createErrors[`products.${index}.quantity`]}</span>}
                </div>
              ))}
              <button type="button" className="add-btn" onClick={addProductRow}>+ Add Product</button>
            </div>

            <div className="form-group">
              <label>Delivery Address</label>
              <textarea value={createForm.deliveryAddress} onChange={(e) => { setCreateForm({ ...createForm, deliveryAddress: e.target.value }); setCreateErrors({ ...createErrors, deliveryAddress: "" }); }} rows={2} disabled={createForm.useCustomerAddress} />
              {createErrors.deliveryAddress && <span className="field-error">{createErrors.deliveryAddress}</span>}
              <label className="checkbox-label">
                <input type="checkbox" checked={createForm.useCustomerAddress} onChange={(e) => setCreateForm({ ...createForm, useCustomerAddress: e.target.checked })} />
                Use customer's default address
                {createForm.useCustomerAddress && selectedCustomer && (
                  <span className="customer-addr-preview">
                    {selectedCustomer.address || "No address on file"}
                    {selectedCustomer.city ? `, ${selectedCustomer.city}` : ""}
                    {selectedCustomer.country ? `, ${selectedCustomer.country}` : ""}
                  </span>
                )}
              </label>
            </div>

            <div className="form-group">
              <label>Delivery Date</label>
              <input type="date" value={createForm.deliveryDate} onChange={(e) => { setCreateForm({ ...createForm, deliveryDate: e.target.value }); setCreateErrors({ ...createErrors, deliveryDate: "" }); }} />
              {createErrors.deliveryDate && <span className="field-error">{createErrors.deliveryDate}</span>}
            </div>

            <button type="submit" className="btn-primary">Create Order</button>
          </form>
        </Modal>
      )}

      {/* Edit Modal */}
      {showEdit && selectedOrder && (
        <Modal title={`Edit Order ${selectedOrder.orderId}`} onClose={() => setShowEdit(false)}>
          <form onSubmit={handleEdit} className="modal-form">
            <div className="form-group">
              <label>Delivery Address</label>
              <textarea value={editForm.deliveryAddress} onChange={(e) => setEditForm({ ...editForm, deliveryAddress: e.target.value })} rows={3} />
            </div>
            <div className="form-group">
              <label>Delivery Date</label>
              <input type="date" value={editForm.deliveryDate} onChange={(e) => { setEditForm({ ...editForm, deliveryDate: e.target.value }); setEditErrors({ ...editErrors, deliveryDate: "" }); }} />
              {editErrors.deliveryDate && <span className="field-error">{editErrors.deliveryDate}</span>}
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>Payment Status</label>
                <div className="custom-select-wrap">
                  <select value={editForm.paymentStatus} onChange={(e) => setEditForm({ ...editForm, paymentStatus: e.target.value })}>
                    <option value="">Current: {selectedOrder.paymentStatus || "UNPAID"}</option>
                    <option value="PAID">Paid</option>
                    <option value="UNPAID">Unpaid</option>
                  </select>
                  <span className="select-arrow">▼</span>
                </div>
              </div>
              <div className="form-group">
                <label>Payment Due Date</label>
                <input type="date" value={editForm.paymentDueDate} onChange={(e) => { setEditForm({ ...editForm, paymentDueDate: e.target.value }); setEditErrors({ ...editErrors, paymentDueDate: "" }); }} />
                {editErrors.paymentDueDate && <span className="field-error">{editErrors.paymentDueDate}</span>}
              </div>
            </div>
            <div className="form-group">
              <label>Status</label>
              <div className="custom-select-wrap">
                <select value={editForm.status} onChange={(e) => setEditForm({ ...editForm, status: e.target.value })}>
                  <option value="">Current: {selectedOrder.status}</option>
                  <option value="PLACED">PLACED</option>
                  <option value="PROCESSING">PROCESSING</option>
                  <option value="SHIPPED">SHIPPED</option>
                  <option value="DELIVERED">DELIVERED</option>
                  <option value="CANCELLED">CANCELLED</option>
                </select>
                <span className="select-arrow">▼</span>
              </div>
            </div>
            <button type="submit" className="btn-primary">Update Order</button>
          </form>
        </Modal>
      )}

      {/* Timeline / View Modal */}
      {showTimeline && selectedOrder && (
        <Modal title={`Order ${selectedOrder.orderId}`} onClose={() => setShowTimeline(false)}>
          <div className="timeline-container">
            <div className="timeline-header">
              <div className="order-summary-grid">
                <div className="summary-item">
                  <span className="summary-label">Customer</span>
                  <span className="summary-val">{selectedOrder.customerName}</span>
                </div>
                <div className="summary-item">
                  <span className="summary-label">Total Amount</span>
                  <span className="summary-val price">₹{Number(selectedOrder.totalPrice).toFixed(2)}</span>
                </div>
                <div className="summary-item">
                  <span className="summary-label">Status</span>
                  <span className="status-badge" style={{ background: statusColors[selectedOrder.status] || "#6b7280" }}>
                    {selectedOrder.status}
                  </span>
                </div>
                <div className="summary-item">
                  <span className="summary-label">Delivery Address</span>
                  <span className="summary-val">{selectedOrder.deliveryAddress || "N/A"}</span>
                </div>
                <div className="summary-item">
                  <span className="summary-label">Delivery Date</span>
                  <span className="summary-val">{formatDate(selectedOrder.deliveryDate)}</span>
                </div>
                <div className="summary-item">
                  <span className="summary-label">Payment</span>
                  <span className={`payment-badge ${selectedOrder.paymentStatus === "PAID" ? "paid" : isOverdue ? "overdue" : "unpaid"}`}>
                    {selectedOrder.paymentStatus === "PAID" ? "Paid" : isOverdue ? "Overdue" : "Unpaid"}
                  </span>
                  {selectedOrder.paymentDueDate && (
                    <span className="summary-sub">Due: {formatDate(selectedOrder.paymentDueDate)}</span>
                  )}
                </div>
              </div>
            </div>

            <div className="timeline-section">
              <h3>Order Items</h3>
              <div className="items-table-wrap">
                <table className="items-table">
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Product</th>
                      <th>Price</th>
                      <th>Qty</th>
                      <th>Subtotal</th>
                    </tr>
                  </thead>
                  <tbody>
                    {selectedOrder.items && selectedOrder.items.length > 0 ? (
                      selectedOrder.items.map((item, idx) => (
                        <tr key={idx}>
                          <td>{idx + 1}</td>
                          <td>{item.productName}</td>
                          <td>₹{Number(item.price).toFixed(2)}</td>
                          <td>{item.quantity}</td>
                          <td className="subtotal-cell">₹{Number(item.subTotal).toFixed(2)}</td>
                        </tr>
                      ))
                    ) : (
                      <tr><td colSpan={5} className="text-center">No items</td></tr>
                    )}
                  </tbody>
                  <tfoot>
                    <tr>
                      <td colSpan={3}></td>
                      <td className="total-label">Total Items: {totalItems}</td>
                      <td className="total-value">₹{Number(selectedOrder.totalPrice).toFixed(2)}</td>
                    </tr>
                  </tfoot>
                </table>
              </div>
            </div>

            <div className="timeline-section">
              <h3>Status Timeline</h3>
              <div className="timeline">
                {selectedOrder.statusHistory && selectedOrder.statusHistory.length > 0 ? (
                  selectedOrder.statusHistory.map((entry, index) => (
                    <div key={index} className={`timeline-item ${index === selectedOrder.statusHistory.length - 1 ? "active" : ""}`}>
                      <div className="timeline-dot" style={{ background: statusColors[entry.status] || "#6b7280" }} />
                      <div className="timeline-content">
                        <span className="status-badge" style={{ background: statusColors[entry.status] || "#6b7280" }}>{entry.status}</span>
                        <span className="timeline-date">{formatDateTime(entry.statusDate)}</span>
                      </div>
                    </div>
                  ))
                ) : (
                  <p className="text-center">No status history</p>
                )}
              </div>
            </div>

            <div className="timeline-section">
              <h3>Invoice</h3>
              {invoiceInfo ? (
                <div className="invoice-info">
                  <div className="invoice-detail">
                    <span className="summary-label">Invoice #</span>
                    <span className="summary-val">{invoiceInfo.invoiceNumber}</span>
                  </div>
                  <div className="invoice-detail">
                    <span className="summary-label">Date</span>
                    <span className="summary-val">{formatDateTime(invoiceInfo.invoiceDate)}</span>
                  </div>
                  <div className="invoice-detail">
                    <span className="summary-label">Amount</span>
                    <span className="summary-val price">₹{Number(invoiceInfo.totalAmount).toFixed(2)}</span>
                  </div>
                  <button className="btn-primary" onClick={() => handleDownloadInvoice(selectedOrder.id)}>Download PDF</button>
                </div>
              ) : (
                <div className="invoice-missing">
                  <p>No invoice generated yet.</p>
                  {selectedOrder.status === "DELIVERED" ? (
                    <button className="btn-secondary" onClick={() => handleGenerateInvoice(selectedOrder.id)}>Generate Invoice</button>
                  ) : (
                    <p className="hint">Invoice will be auto-generated when order is DELIVERED.</p>
                  )}
                </div>
              )}
            </div>
          </div>
        </Modal>
      )}

      {confirmModal && (
        <ConfirmModal
          title={confirmModal.title}
          message={confirmModal.message}
          type={confirmModal.type}
          confirmLabel={confirmModal.confirmLabel}
          onConfirm={confirmModal.onConfirm}
          onCancel={confirmModal.onConfirm}
        />
      )}
    </DashboardLayout>
  );
};

export default Orders;
