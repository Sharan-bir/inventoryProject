const LowStockTable = ({ products }) => {
  const getBadgeClass = (qty) => {
    if (qty === 0) return "out-of-stock";
    if (qty <= 10) return "critical";
    return "low";
  };

  const getBadgeLabel = (qty) => {
    if (qty === 0) return "Out of Stock";
    if (qty <= 10) return "Critical";
    return "Low";
  };

  return (
    <div className="table-card low-stock-card">
      <div className="chart-header">
        <h3>Low Inventory Products (&lt; 50)</h3>
      </div>
      <table>
        <thead>
          <tr>
            <th>Product</th>
            <th>Category</th>
            <th>Quantity</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          {products.length === 0 ? (
            <tr>
              <td colSpan={4} style={{ textAlign: "center", color: "#9ca3af", padding: "40px 0" }}>
                All products are well-stocked
              </td>
            </tr>
          ) : (
            products.map((p) => (
              <tr key={p.id}>
                <td style={{ fontWeight: 600 }}>{p.name}</td>
                <td>{p.categoryName || "-"}</td>
                <td style={{ fontWeight: 600 }}>{p.quantity}</td>
                <td>
                  <span className={`stock-badge ${getBadgeClass(p.quantity)}`}>
                    {getBadgeLabel(p.quantity)}
                  </span>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
};

export default LowStockTable;
