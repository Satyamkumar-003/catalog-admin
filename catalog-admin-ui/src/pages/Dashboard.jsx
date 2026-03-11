import { useEffect, useState } from 'react';
import { Typography, Card, Row, Col, Statistic, Spin, message } from 'antd';
import {
  ShoppingOutlined, AppstoreOutlined, BarcodeOutlined, WarningOutlined,
} from '@ant-design/icons';
import productService from '../services/productService';

const { Title } = Typography;

export default function Dashboard() {
  const [stats, setStats] = useState({ totalProducts: 0, totalCategories: 0, totalSkus: 0, lowStockCount: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const s = await productService.getDashboardStats();
        setStats(s);
      } catch {
        message.error('Failed to load dashboard stats');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  if (loading) {
    return <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 300 }}><Spin size="large" /></div>;
  }

  const cards = [
    { title: 'Total Products', value: stats.totalProducts, icon: <ShoppingOutlined />, color: '#4f46e5' },
    { title: 'Total Categories', value: stats.totalCategories, icon: <AppstoreOutlined />, color: '#0891b2' },
    { title: 'Total SKUs', value: stats.totalSkus, icon: <BarcodeOutlined />, color: '#059669' },
    { title: 'Low Stock Items', value: stats.lowStockCount, icon: <WarningOutlined />, color: stats.lowStockCount > 0 ? '#dc2626' : '#6b7280' },
  ];

  return (
    <div>
      <Title level={4} style={{ marginBottom: 24 }}>Dashboard</Title>
      <Row gutter={[20, 20]}>
        {cards.map((c) => (
          <Col xs={24} sm={12} lg={6} key={c.title}>
            <Card bordered={false} hoverable style={{ borderTop: `3px solid ${c.color}` }}>
              <Statistic title={c.title} value={c.value} prefix={c.icon} valueStyle={{ color: c.color }} />
            </Card>
          </Col>
        ))}
      </Row>
    </div>
  );
}
