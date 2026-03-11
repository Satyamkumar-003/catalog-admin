import { useState, useEffect } from 'react';
import { BrowserRouter, useLocation } from 'react-router-dom';
import { Layout, ConfigProvider, theme } from 'antd';
import { AuthProvider, useAuth } from './context/AuthContext';
import Sidebar from './components/Sidebar';
import HeaderBar from './components/HeaderBar';
import AppRoutes from './routes/AppRoutes';

const { Content } = Layout;

function AppLayout({ darkMode, toggleDark }) {
  const [collapsed, setCollapsed] = useState(false);
  const location = useLocation();
  const { isAuthenticated } = useAuth();

  const isLoginPage = location.pathname === '/login';

  if (isLoginPage || !isAuthenticated) {
    return <AppRoutes />;
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sidebar collapsed={collapsed} onCollapse={setCollapsed} darkMode={darkMode} />
      <Layout style={{ marginLeft: collapsed ? 80 : 200, transition: 'margin-left 0.2s' }}>
        <HeaderBar darkMode={darkMode} onToggleDark={toggleDark} />
        <Content
          style={{
            margin: 24,
            padding: 24,
            background: darkMode ? '#1f1f1f' : '#fff',
            borderRadius: 8,
            minHeight: 'auto',
          }}
        >
          <AppRoutes />
        </Content>
      </Layout>
    </Layout>
  );
}

export default function App() {
  const [darkMode, setDarkMode] = useState(() => {
    try { return localStorage.getItem('catalog-admin-dark') === 'true'; } catch { return false; }
  });

  useEffect(() => {
    try { localStorage.setItem('catalog-admin-dark', String(darkMode)); } catch { /* noop */ }
  }, [darkMode]);

  const toggleDark = () => setDarkMode((prev) => !prev);

  return (
    <ConfigProvider
      theme={{
        algorithm: darkMode ? theme.darkAlgorithm : theme.defaultAlgorithm,
        token: {
          colorPrimary: '#4f46e5',
          borderRadius: 6,
        },
      }}
    >
      <BrowserRouter>
        <AuthProvider>
          <AppLayout darkMode={darkMode} toggleDark={toggleDark} />
        </AuthProvider>
      </BrowserRouter>
    </ConfigProvider>
  );
}
