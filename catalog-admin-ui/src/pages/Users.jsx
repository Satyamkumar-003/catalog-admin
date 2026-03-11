import { Typography, Card, Result } from 'antd';
import { TeamOutlined } from '@ant-design/icons';

const { Title } = Typography;

export default function Users() {
  return (
    <div>
      <Title level={4}>User Management</Title>
      <Card>
        <Result
          icon={<TeamOutlined style={{ color: '#1890ff' }} />}
          title="User Management"
          subTitle="User management module will be available in a future release. Current users and roles are managed via the database."
        />
      </Card>
    </div>
  );
}
