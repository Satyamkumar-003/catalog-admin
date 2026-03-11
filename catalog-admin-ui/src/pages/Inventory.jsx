import { useState } from 'react';
import {
  Typography, Input, Card, Descriptions, Badge, Tag, Spin, message,
  Empty, Button, Form, InputNumber, Modal, Alert, Space,
} from 'antd';
import { SearchOutlined, EditOutlined, WarningOutlined } from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';
import productService from '../services/productService';

const { Title, Text } = Typography;

export default function Inventory() {
  const [skuId, setSkuId] = useState('');
  const [inventory, setInventory] = useState(null);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);
  const [editOpen, setEditOpen] = useState(false);
  const [confirmLoading, setConfirmLoading] = useState(false);
  const [form] = Form.useForm();
  const { canWrite } = useAuth();

  const fetchInventory = async (id) => {
    if (!id) { message.warning('Enter a SKU ID'); return; }
    setLoading(true);
    setSearched(true);
    setInventory(null);
    try {
      const res = await productService.getInventory(id);
      setInventory(res.data?.data || null);
    } catch (err) {
      if (err.response?.status === 404) {
        setInventory(null);
      } else {
        message.error(err.response?.data?.message || 'Failed to load inventory');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleUpdate = async (values) => {
    setConfirmLoading(true);
    try {
      await productService.updateInventory(skuId, values);
      message.success('Inventory updated');
      setEditOpen(false);
      fetchInventory(skuId);
    } catch (err) {
      message.error(err.response?.data?.message || 'Update failed');
    } finally {
      setConfirmLoading(false);
    }
  };

  const isLow = inventory && inventory.lowStock;

  return (
    <div>
      <Title level={4}>Inventory Lookup</Title>

      <Card bordered={false} style={{ marginBottom: 24 }}>
        <Space size="middle">
          <Input
            placeholder="Enter SKU ID"
            style={{ width: 220 }}
            value={skuId}
            onChange={(e) => setSkuId(e.target.value)}
            onPressEnter={() => fetchInventory(skuId)}
            prefix={<SearchOutlined />}
            allowClear
            type="number"
          />
          <Button type="primary" onClick={() => fetchInventory(skuId)}>Lookup</Button>
        </Space>
      </Card>

      {loading && <div style={{ textAlign: 'center', padding: 60 }}><Spin size="large" /></div>}

      {!loading && searched && !inventory && (
        <Empty description="No inventory record found for this SKU ID" style={{ padding: 60 }} />
      )}

      {!loading && inventory && (
        <Card
          bordered={false}
          title={
            <Space>
              <span>Inventory Details</span>
              {isLow && <Tag icon={<WarningOutlined />} color="error">Low Stock</Tag>}
            </Space>
          }
          extra={canWrite && (
            <Button icon={<EditOutlined />} onClick={() => {
              form.setFieldsValue({ quantity: inventory.quantity });
              setEditOpen(true);
            }}>
              Update Quantity
            </Button>
          )}
        >
          <Descriptions column={{ xs: 1, sm: 2 }} bordered size="middle">
            <Descriptions.Item label="SKU ID">{inventory.skuId}</Descriptions.Item>
            <Descriptions.Item label="Quantity">
              {isLow
                ? <Badge status="error" text={<Text type="danger" strong>{inventory.quantity}</Text>} />
                : <Text strong style={{ color: '#52c41a' }}>{inventory.quantity}</Text>}
            </Descriptions.Item>
            <Descriptions.Item label="Low Stock">
              {isLow
                ? <Tag color="error">Yes — Below 10 units</Tag>
                : <Tag color="success">No</Tag>}
            </Descriptions.Item>
            <Descriptions.Item label="Last Updated">{inventory.lastUpdated || '-'}</Descriptions.Item>
          </Descriptions>
        </Card>
      )}

      <Modal
        title="Update Inventory"
        open={editOpen}
        onCancel={() => { setEditOpen(false); form.resetFields(); }}
        onOk={() => form.submit()}
        confirmLoading={confirmLoading}
        destroyOnClose
      >
        <Form form={form} layout="vertical" onFinish={handleUpdate} style={{ marginTop: 16 }}>
          <Form.Item name="quantity" label="Quantity"
            rules={[{ required: true, message: 'Required' }, { type: 'number', min: 0, message: 'Cannot be negative' }]}>
            <InputNumber style={{ width: '100%' }} min={0} placeholder="0" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
