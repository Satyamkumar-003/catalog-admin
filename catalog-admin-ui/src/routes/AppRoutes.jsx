import { Routes, Route, Navigate } from 'react-router-dom';
import ProtectedRoute from '../components/ProtectedRoute';
import Login from '../pages/Login';
import Dashboard from '../pages/Dashboard';
import Categories from '../pages/Categories';
import Departments from '../pages/Departments';
import Products from '../pages/Products';
import SKU from '../pages/SKU';
import Tags from '../pages/Tags';
import Inventory from '../pages/Inventory';
import BulkUpload from '../pages/BulkUpload';
import AuditLogs from '../pages/AuditLogs';
import Users from '../pages/Users';

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      <Route path="/" element={<ProtectedRoute><Dashboard /></ProtectedRoute>} />
      <Route path="/categories" element={<ProtectedRoute><Categories /></ProtectedRoute>} />
      <Route path="/departments" element={<ProtectedRoute><Departments /></ProtectedRoute>} />
      <Route path="/products" element={<ProtectedRoute><Products /></ProtectedRoute>} />
      <Route path="/skus" element={<ProtectedRoute><SKU /></ProtectedRoute>} />
      <Route path="/tags" element={<ProtectedRoute><Tags /></ProtectedRoute>} />
      <Route path="/inventory" element={<ProtectedRoute><Inventory /></ProtectedRoute>} />
      <Route path="/bulk-upload" element={<ProtectedRoute><BulkUpload /></ProtectedRoute>} />
      <Route
        path="/audit-logs"
        element={<ProtectedRoute requiredRole="ADMIN"><AuditLogs /></ProtectedRoute>}
      />
      <Route
        path="/users"
        element={<ProtectedRoute requiredRole="ADMIN"><Users /></ProtectedRoute>}
      />

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
