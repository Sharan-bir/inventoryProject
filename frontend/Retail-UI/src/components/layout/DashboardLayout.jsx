import Sidebar from "./Sidebar";

const DashboardLayout = ({ children }) => {

  return (
    <div className="layout-container">

      <Sidebar />

      <div className="layout-content">
        {children}
      </div>

    </div>
  );
};

export default DashboardLayout;