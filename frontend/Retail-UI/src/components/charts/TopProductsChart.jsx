import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  ResponsiveContainer,
  Cell,
} from "recharts";

const COLORS = ["#6366f1", "#8b5cf6", "#a855f7", "#d946ef", "#ec4899"];

const CustomTooltip = ({ active, payload, label }) => {
  if (active && payload && payload.length) {
    return (
      <div className="chart-tooltip">
        <p className="tooltip-label">{label}</p>
        <p className="tooltip-value" style={{ color: "#6366f1" }}>
          {payload[0].value} sold
        </p>
      </div>
    );
  }
  return null;
};

const topPeriodLabels = {
  1: "1 Month",
  3: "3 Months",
  6: "6 Months",
};

const TopProductsChart = ({ data, months, onMonthsChange }) => {
  return (
    <div className="chart-card top-products-card">
      <div className="chart-header">
        <h3>Top Selling Products</h3>
        <div className="period-selector">
          {[1, 3, 6].map((m) => (
            <button
              key={m}
              className={`period-btn ${months === m ? "active" : ""}`}
              onClick={() => onMonthsChange(m)}
            >
              {topPeriodLabels[m]}
            </button>
          ))}
        </div>
      </div>
      <ResponsiveContainer width="100%" height={300}>
        <BarChart data={data} layout="vertical" margin={{ top: 10, right: 30, left: 10, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" horizontal={false} />
          <XAxis type="number" tick={{ fontSize: 11, fill: "#9ca3af" }} tickLine={false} axisLine={{ stroke: "#e5e7eb" }} />
          <YAxis type="category" dataKey="productName" tick={{ fontSize: 12, fill: "#4b5563" }} tickLine={false} axisLine={false} width={140} />
          <Tooltip content={<CustomTooltip />} cursor={{ fill: "rgba(99, 102, 241, 0.08)" }} />
          <Bar dataKey="totalSold" radius={[0, 6, 6, 0]} barSize={24}>
            {data.map((entry, index) => (
              <Cell key={index} fill={COLORS[index % COLORS.length]} />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
      {data.length === 0 && <p className="empty-chart">No sales data yet</p>}
    </div>
  );
};

export default TopProductsChart;
