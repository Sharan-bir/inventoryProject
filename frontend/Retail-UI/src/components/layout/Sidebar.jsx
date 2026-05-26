import { Link, useLocation, useNavigate } from "react-router-dom";
import { logoutUser } from "../../utils/storage";

const navItems = [
  { path: "/dashboard", label: "Dashboard", icon: "📊" },
  { path: "/orders", label: "Orders", icon: "📦" },
  { path: "/invoices", label: "Invoices", icon: "📄" },
  { path: "/inventory", label: "Inventory", icon: "📋" },
  { path: "/customers", label: "Customers", icon: "👥" },
  { path: "/products", label: "Products", icon: "🛒" },
];

const Sidebar = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const userEmail = localStorage.getItem("email") || "user@example.com";

  const handleLogout = () => {
    logoutUser();
    navigate("/");
  };

  return (
    <div className="sidebar">
      <div className="sidebar-top">
        <div className="sidebar-brand">
          <span className="brand-icon">⚡</span>
          <span className="brand-text">Retail Admin</span>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <Link
              key={item.path}
              to={item.path}
              className={`nav-link ${location.pathname === item.path ? "active" : ""}`}
            >
              <span className="nav-icon">{item.icon}</span>
              <span className="nav-label">{item.label}</span>
            </Link>
          ))}
        </nav>
      </div>

      <div className="sidebar-bottom">
        <div className="sidebar-user">
          <div className="user-avatar">{userEmail.charAt(0).toUpperCase()}</div>
          <div className="user-info">
            <span className="user-email">{userEmail}</span>
          </div>
        </div>
        <button className="logout-btn" onClick={handleLogout}>
          <span className="nav-label">Logout</span>
          <span className="nav-icon logout-icon">🚪</span>
        </button>
      </div>
    </div>
  );
};

export default Sidebar;
