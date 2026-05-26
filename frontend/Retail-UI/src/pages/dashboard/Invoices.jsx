import { useState, useEffect } from "react";
import DashboardLayout from "../../components/layout/DashboardLayout";
import { getInvoiceList, downloadInvoice, generateInvoice } from "../../api/invoiceApi";
import "../../styles/invoices.css";

const Invoices = () => {
  const [invoices, setInvoices] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(false);

  const fetchInvoices = async () => {
    setLoading(true);
    try {
      const data = await getInvoiceList(page, 10, search);
      setInvoices(data.data.content);
      setTotalPages(data.data.totalPages);
      setTotalElements(data.data.totalElements);
    } catch (err) {
      console.error("Failed to fetch invoices", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchInvoices(); }, [page, search]);

  const handleDownload = async (orderId) => {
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
    } catch (err) {
      console.error("Download failed", err);
    }
  };

  const handleGenerate = async (orderId) => {
    try {
      await generateInvoice(orderId);
      fetchInvoices();
    } catch (err) {
      console.error("Generate failed", err);
    }
  };

  return (
    <DashboardLayout>
      <div className="page-container">
        <div className="page-header">
          <h1>Invoices</h1>
        </div>

        <div className="search-bar">
          <input
            type="text"
            placeholder="Search by customer name..."
            value={search}
            onChange={(e) => { setSearch(e.target.value); setPage(0); }}
          />
        </div>

        <div className="table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Invoice #</th>
                <th>Order #</th>
                <th>Customer</th>
                <th>Amount</th>
                <th>Date</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr><td colSpan={6} className="text-center">Loading...</td></tr>
              ) : invoices.length === 0 ? (
                <tr><td colSpan={6} className="text-center">No invoices found</td></tr>
              ) : (
                invoices.map((inv) => (
                  <tr key={inv.id}>
                    <td className="invoice-num">{inv.invoiceNumber}</td>
                    <td>{inv.orderNumber}</td>
                    <td>{inv.customerName}</td>
                    <td>₹{Number(inv.totalAmount).toFixed(2)}</td>
                    <td>{new Date(inv.invoiceDate).toLocaleDateString()}</td>
                    <td className="actions-cell">
                      <button className="action-btn" onClick={() => handleDownload(inv.orderId)}>Download PDF</button>
                      <button className="action-btn edit" onClick={() => handleGenerate(inv.orderId)}>Regenerate</button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span>Page {page + 1} of {totalPages} ({totalElements} invoices)</span>
          <button disabled={page >= totalPages - 1} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      </div>
    </DashboardLayout>
  );
};

export default Invoices;
