const statusColors = {
  PLACED: "#6366f1",
  PROCESSING: "#f59e0b",
  SHIPPED: "#3b82f6",
  DELIVERED: "#10b981",
  CANCELLED: "#ef4444",
};

const RecentOrdersTable = ({ orders }) => {
  return (
    <div className="table-card">
      <h3>Recent Orders</h3>
      <table>
        <thead>
          <tr>
            <th>Order ID</th>
            <th>Customer</th>
            <th>Placed</th>
            <th>Delivery</th>
            <th>Status</th>
            <th>Price</th>
          </tr>
        </thead>
        <tbody>
          {orders.length === 0 ? (
            <tr>
              <td colSpan={6} style={{ textAlign: "center", color: "#9ca3af", padding: "40px 0" }}>No recent orders</td>
            </tr>
          ) : (
            orders.map((order) => (
              <tr key={order.id}>
                <td style={{ fontWeight: 600, color: "#6366f1" }}>{order.orderId}</td>
                <td>{order.customerName}</td>
                <td>{new Date(order.createdAt).toLocaleDateString()}</td>
                <td>{order.deliveryDate ? new Date(order.deliveryDate).toLocaleDateString() : "-"}</td>
                <td>
                  <span
                    style={{
                      display: "inline-block",
                      padding: "4px 12px",
                      borderRadius: "20px",
                      fontSize: "12px",
                      fontWeight: 600,
                      color: "white",
                      background: statusColors[order.status] || "#6b7280",
                    }}
                  >
                    {order.status}
                  </span>
                </td>
                <td>₹{Number(order.totalPrice).toFixed(2)}</td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
};

export default RecentOrdersTable;
