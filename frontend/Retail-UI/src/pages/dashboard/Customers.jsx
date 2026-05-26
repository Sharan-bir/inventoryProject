import { useState, useEffect } from "react";
import DashboardLayout from "../../components/layout/DashboardLayout";
import Modal from "../../components/common/Model";
import ConfirmModal from "../../components/common/ConfirmModal";
import {
  getCustomers,
  createCustomer,
  updateCustomer,
  deleteCustomer,
} from "../../api/customerApi";
import "../../styles/customers.css";

const Customers = () => {
  const [customers, setCustomers] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [editingCustomer, setEditingCustomer] = useState(null);
  const [confirmModal, setConfirmModal] = useState(null);
  const [formErrors, setFormErrors] = useState({});

  const [formData, setFormData] = useState({
    firstName: "",
    lastName: "",
    email: "",
    phoneNumber: "",
    address: "",
    city: "",
    country: "",
    gender: "",
    dob: "",
  });

  const fetchCustomers = async () => {
    setLoading(true);
    try {
      const data = await getCustomers(page, 10, search);
      setCustomers(data.data.content);
      setTotalPages(data.data.totalPages);
      setTotalElements(data.data.totalElements);
    } catch (err) {
      console.error("Failed to fetch customers", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchCustomers(); }, [page, search]);

  const handleSearch = (e) => { setSearch(e.target.value); setPage(0); };

  const validateForm = () => {
    const errors = {};
    if (!formData.firstName.trim()) errors.firstName = "First name is required";
    if (!formData.email.trim()) errors.email = "Email is required";
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) errors.email = "Invalid email format";
    if (!formData.phoneNumber.trim()) errors.phoneNumber = "Phone number is required";
    else if (!/^\+?[0-9\s\-()]{7,20}$/.test(formData.phoneNumber)) errors.phoneNumber = "Invalid phone number format";
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const openCreate = () => {
    setEditingCustomer(null);
    setFormData({ firstName: "", lastName: "", email: "", phoneNumber: "", address: "", city: "", country: "", gender: "", dob: "" });
    setFormErrors({});
    setShowForm(true);
  };

  const openEdit = (customer) => {
    setEditingCustomer(customer);
    setFormData({
      firstName: customer.firstName || "",
      lastName: customer.lastName || "",
      email: customer.email || "",
      phoneNumber: customer.phoneNumber || "",
      address: customer.address || "",
      city: customer.city || "",
      country: customer.country || "",
      gender: customer.gender || "",
      dob: customer.dob || "",
    });
    setFormErrors({});
    setShowForm(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setFormErrors({});
    if (!validateForm()) return;
    try {
      const payload = { ...formData };
      if (payload.dob === "") delete payload.dob;
      if (editingCustomer) {
        await updateCustomer(editingCustomer.id, payload);
      } else {
        await createCustomer(payload);
      }
      setShowForm(false);
      setEditingCustomer(null);
      fetchCustomers();
    } catch (err) {
      const parsed = err.parsedError || {};
      if (parsed.fields && Object.keys(parsed.fields).length > 0) {
        setFormErrors(parsed.fields);
      } else {
        setConfirmModal({
          title: "Error",
          message: parsed.message || "Failed to save customer",
          type: "danger",
          confirmLabel: "OK",
          onConfirm: () => setConfirmModal(null),
        });
      }
    }
  };

  const handleDelete = (customer) => {
    setConfirmModal({
      title: "Delete Customer",
      message: `Are you sure you want to delete "${customer.firstName} ${customer.lastName || ""}"? This action cannot be undone.`,
      type: "danger",
      confirmLabel: "Delete",
      cancelLabel: "Cancel",
      onConfirm: async () => {
        setConfirmModal(null);
        try {
          await deleteCustomer(customer.id);
          fetchCustomers();
        } catch (err) {
          setConfirmModal({
            title: "Error",
            message: err?.response?.data?.message || "Failed to delete customer",
            type: "danger",
            confirmLabel: "OK",
            onConfirm: () => setConfirmModal(null),
          });
        }
      },
      onCancel: () => setConfirmModal(null),
    });
  };

  const updateField = (field, value) => {
    setFormData({ ...formData, [field]: value });
    setFormErrors({ ...formErrors, [field]: "" });
  };

  return (
    <DashboardLayout>
      <div className="page-container">
        <div className="page-header">
          <h1>Customers</h1>
          <button className="btn-primary" onClick={openCreate}>+ New Customer</button>
        </div>

        <div className="search-bar">
          <input type="text" placeholder="Search by name or email..." value={search} onChange={handleSearch} />
        </div>

        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>City</th>
                <th>Gender</th>
                <th>Created</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr><td colSpan={7} className="text-center">Loading...</td></tr>
              ) : customers.length === 0 ? (
                <tr><td colSpan={7} className="text-center">No customers found</td></tr>
              ) : (
                customers.map((c) => (
                  <tr key={c.id}>
                    <td>{c.firstName} {c.lastName}</td>
                    <td>{c.email}</td>
                    <td>{c.phoneNumber}</td>
                    <td>{c.city || "N/A"}</td>
                    <td>{c.gender || "N/A"}</td>
                    <td>{new Date(c.createdAt).toLocaleDateString()}</td>
                    <td className="actions-cell">
                      <button className="action-btn edit" onClick={() => openEdit(c)}>Edit</button>
                      <button className="action-btn delete" onClick={() => handleDelete(c)}>Delete</button>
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

      {showForm && (
        <Modal title={editingCustomer ? "Edit Customer" : "New Customer"} onClose={() => { setShowForm(false); setEditingCustomer(null); }}>
          <form onSubmit={handleSubmit} className="modal-form">
            <div className="form-row">
              <div className="form-group">
                <label>First Name</label>
                <input value={formData.firstName} onChange={(e) => updateField("firstName", e.target.value)} required />
                {formErrors.firstName && <span className="field-error">{formErrors.firstName}</span>}
              </div>
              <div className="form-group">
                <label>Last Name</label>
                <input value={formData.lastName} onChange={(e) => updateField("lastName", e.target.value)} />
              </div>
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>Email</label>
                <input type="email" value={formData.email} onChange={(e) => updateField("email", e.target.value)} required />
                {formErrors.email && <span className="field-error">{formErrors.email}</span>}
              </div>
              <div className="form-group">
                <label>Phone</label>
                <input value={formData.phoneNumber} onChange={(e) => updateField("phoneNumber", e.target.value)} required />
                {formErrors.phoneNumber && <span className="field-error">{formErrors.phoneNumber}</span>}
              </div>
            </div>
            <div className="form-group">
              <label>Address</label>
              <textarea value={formData.address} onChange={(e) => updateField("address", e.target.value)} rows={2} />
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>City</label>
                <input value={formData.city} onChange={(e) => updateField("city", e.target.value)} />
              </div>
              <div className="form-group">
                <label>Country</label>
                <input value={formData.country} onChange={(e) => updateField("country", e.target.value)} />
              </div>
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>Gender</label>
                <div className="custom-select-wrap">
                  <select value={formData.gender} onChange={(e) => updateField("gender", e.target.value)}>
                    <option value="">Select</option>
                    <option value="MALE">Male</option>
                    <option value="FEMALE">Female</option>
                    <option value="OTHER">Other</option>
                  </select>
                  <span className="select-arrow">▼</span>
                </div>
              </div>
              <div className="form-group">
                <label>Date of Birth</label>
                <input type="date" value={formData.dob} onChange={(e) => updateField("dob", e.target.value)} />
              </div>
            </div>
            <button type="submit" className="btn-primary">{editingCustomer ? "Update Customer" : "Create Customer"}</button>
          </form>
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
    </DashboardLayout>
  );
};

export default Customers;
