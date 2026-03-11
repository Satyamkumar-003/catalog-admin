import { Layout, Button, Space, Typography, Tag, Switch, Tooltip } from 'antd';
import { LogoutOutlined, UserOutlined, BulbOutlined, BulbFilled } from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';

const { Header } = Layout;
const { Text } = Typography;

export default function HeaderBar({ darkMode, onToggleDark }) {
  const { user, logout } = useAuth();

  const roleColor = (role) => {
    if (role === 'ADMIN') return 'red';
    if (role === 'CATALOG_MANAGER') return 'blue';
    return 'green';
  };

  return (
    <Header
      style={{
        padding: '0 24px',
        background: darkMode ? '#141414' : '#fff',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'flex-end',
        borderBottom: `1px solid ${darkMode ? '#303030' : '#f0f0f0'}`,
        gap: 16,
      }}
    >
      <Space>
        <UserOutlined style={{ color: darkMode ? '#ffffffd9' : undefined }} />
        <Text strong style={{ color: darkMode ? '#ffffffd9' : undefined }}>{user?.username}</Text>
        {user?.roles?.map((r) => (
          <Tag color={roleColor(r)} key={r}>{r}</Tag>
        ))}
      </Space>
      <Tooltip title={darkMode ? 'Light mode' : 'Dark mode'}>
        <Button
          type="text"
          icon={darkMode ? <BulbFilled style={{ color: '#fadb14' }} /> : <BulbOutlined />}
          onClick={onToggleDark}
        />
      </Tooltip>
      <Button type="text" danger icon={<LogoutOutlined />} onClick={logout}>
        Logout
      </Button>
    </Header>
  );
}
