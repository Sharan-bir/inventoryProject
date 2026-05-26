import { useEffect, useState } from "react";
import DashboardLayout from "../../components/layout/DashboardLayout";
import StatCard from "../../components/common/StatCard";
import RevenueChart from "../../components/charts/RevenueChart";
import OrderStatusChart from "../../components/charts/OrderStatusChart";
import TopProductsChart from "../../components/charts/TopProductsChart";
import RecentOrdersTable from "../../components/dashboard/RecentOrdersTable";
import LowStockTable from "../../components/dashboard/LowStockTable";
import {
  getDashboardSummary,
  getOrdersByStatus,
  getRevenueByDate,
  getRevenueByMonth,
  getTopProducts,
  getRecentOrders,
  getLowStockProducts,
} from "../../api/dashboardApi";
import "../../styles/dashboard.css";

const Dashboard = () => {
  const [summary, setSummary] = useState(null);
  const [statusData, setStatusData] = useState([]);
  const [revenueData, setRevenueData] = useState([]);
  const [topProducts, setTopProducts] = useState([]);
  const [recentOrders, setRecentOrders] = useState([]);
  const [lowStockProducts, setLowStockProducts] = useState([]);
  const [revenuePeriod, setRevenuePeriod] = useState(7);
  const [topProductMonths, setTopProductMonths] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    (async () => {
      try {
        const [summaryRes, statusRes, recentOrdersRes, lowStockRes] = await Promise.all([
          getDashboardSummary(),
          getOrdersByStatus(),
          getRecentOrders(),
          getLowStockProducts(50, 0, 10),
        ]);
        setSummary(summaryRes.data);
        setStatusData(statusRes.data || []);
        setRecentOrders(recentOrdersRes.data?.content || []);
        setLowStockProducts(lowStockRes.data?.content || []);
      } catch (err) {
        const parsed = err.parsedError || {};
        setError(parsed.message || "Failed to load dashboard");
        console.error("Dashboard error:", err);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  useEffect(() => {
    (async () => {
      try {
        const revenuePromise = revenuePeriod === 365
          ? getRevenueByMonth(12)
          : getRevenueByDate(revenuePeriod);
        const revenueRes = await revenuePromise;
        const rawRevenue = revenueRes.data || [];
        const formattedRevenue = revenuePeriod === 365
          ? rawRevenue
          : rawRevenue.map((r) => ({
              ...r,
              date: new Date(r.date).toLocaleDateString("en-US", { month: "short", day: "numeric" }),
            }));
        setRevenueData(formattedRevenue);
      } catch (err) {
        console.error("Failed to fetch revenue data", err);
      }
    })();
  }, [revenuePeriod]);

  useEffect(() => {
    (async () => {
      try {
        const topRes = await getTopProducts(topProductMonths);
        setTopProducts(topRes.data || []);
      } catch (err) {
        console.error("Failed to fetch top products", err);
      }
    })();
  }, [topProductMonths]);

  if (loading) {
    return (
      <DashboardLayout>
        <div className="dashboard-page">
          <h1>Dashboard</h1>
          <div className="loading-state">Loading dashboard data...</div>
        </div>
      </DashboardLayout>
    );
  }

  if (error) {
    return (
      <DashboardLayout>
        <div className="dashboard-page">
          <h1>Dashboard</h1>
          <div className="error-state">
            <p>{error}</p>
            <button className="btn-primary" onClick={() => window.location.reload()}>Retry</button>
          </div>
        </div>
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout>
      <div className="dashboard-page">
        <h1>Dashboard</h1>
        <div className="stats-grid">
          <StatCard title="Total Revenue" value={`₹${Number(summary?.totalRevenue || 0).toFixed(2)}`} />
          <StatCard title="Total Orders" value={summary?.totalOrders || 0} />
          <StatCard title="Total Customers" value={summary?.totalCustomers || 0} />
        </div>

        <div className="charts-grid">
          <RevenueChart data={revenueData} period={revenuePeriod} onPeriodChange={setRevenuePeriod} />
          <OrderStatusChart data={statusData} />
        </div>

        <div className="charts-grid">
          <TopProductsChart data={topProducts} months={topProductMonths} onMonthsChange={setTopProductMonths} />
          <LowStockTable products={lowStockProducts} />
        </div>

        <RecentOrdersTable orders={recentOrders} />
      </div>
    </DashboardLayout>
  );
};

export default Dashboard;
