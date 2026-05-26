import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css';
import "./styles/global.css";
import "./styles/layout.css";
import "./styles/dashboard.css";
import "./styles/auth.css";
import "./styles/products.css";
import "./styles/orders.css";
import "./styles/customers.css";
import "./styles/invoices.css";
import "./styles/inventory.css";
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
