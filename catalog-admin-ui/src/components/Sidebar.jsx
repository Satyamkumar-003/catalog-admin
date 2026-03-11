import { useLocation, useNavigate } from 'react-router-dom';
import { Layout, Menu } from 'antd';
import {
  DashboardOutlined, AppstoreOutlined, ShoppingOutlined,
  BarcodeOutlined, TagsOutlined, InboxOutlined,
  CloudUploadOutlined, AuditOutlined, ApartmentOutlined,
} from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';

const { Sider } = Layout;

const allItems = [
  { key: '/', icon: <DashboardOutlined />, label: 'Dashboard' },
  { key: '/categories', icon: <AppstoreOutlined />, label: 'Categories' },
  { key: '/departments', icon: <ApartmentOutlined />, label: 'Departments' },
  { key: '/products', icon: <ShoppingOutlined />, label: 'Products' },
  { key: '/skus', icon: <BarcodeOutlined />, label: 'SKU' },
  { key: '/tags', icon: <TagsOutlined />, label: 'Tags' },
  { key: '/inventory', icon: <InboxOutlined />, label: 'Inventory' },
  { key: '/bulk-upload', icon: <CloudUploadOutlined />, label: 'Bulk Upload', writeOnly: true },
  { key: '/audit-logs', icon: <AuditOutlined />, label: 'Audit Logs', adminOnly: true },
];

export default function Sidebar({ collapsed, onCollapse, darkMode }) {
  const location = useLocation();
  const navigate = useNavigate();
  const { isAdmin, canWrite } = useAuth();

  const items = allItems.filter((item) => {
    if (item.adminOnly && !isAdmin) return false;
    if (item.writeOnly && !canWrite) return false;
    return true;
  });

  return (
    <Sider
      collapsible
      collapsed={collapsed}
      onCollapse={onCollapse}
      breakpoint="lg"
      style={{
        overflow: 'auto',
        height: '100vh',
        position: 'fixed',
        left: 0,
        top: 0,
        bottom: 0,
      }}
    >
      <div
        style={{
          height: 48,
          margin: 12,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: '#fff',
          fontWeight: 700,
          fontSize: collapsed ? 14 : 18,
          letterSpacing: 1,
          whiteSpace: 'nowrap',
          overflow: 'hidden',
        }}
      >
        {collapsed ? 'CA' : 'Catalog Admin'}
      </div>

      <Menu
        theme="dark"
        mode="inline"
        selectedKeys={[location.pathname]}
        items={items}
        onClick={({ key }) => navigate(key)}
      />
    </Sider>
  );
}
