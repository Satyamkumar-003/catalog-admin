import { useEffect, useState, useCallback } from 'react';
import {
  Typography, Table, Button, Modal, Form, Input, InputNumber, Select,
  Space, Tag, message, Popconfirm, Card, Empty, Tooltip, Alert, Badge, Descriptions,
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, WarningOutlined,
} from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';
import productService from '../services/productService';

const { Title, Text } = Typography;

export default function SKU() {
  const [products, setProducts] = useState([]);
  const [selectedProductId, setSelectedProductId] = useState(null);
  const [skus, setSkus] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [confirmLoading, setConfirmLoading] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [apiError, setApiError] = useState('');
  const [inventoryModal, setInventoryModal] = useState(null);
  const [inventoryLoading, setInventoryLoading] = useState(false);
  const [inventoryForm] = Form.useForm();
  const [form] = Form.useForm();
  const { canWrite, isAdmin } = useAuth();

  const fetchProducts = useCallback(async () => {
    try {
      const res = await productService.getProducts();
      setProducts(res.data?.data || []);
    } catch {
      message.error('Failed to load products');
    }
  }, []);

  useEffect(() => { fetchProducts(); }, [fetchProducts]);

  const fetchSkus = useCallback(async (productId) => {
    if (!productId) { setSkus([]); return; }
    setLoading(true);
    try {
      const res = await productService.getSkus(productId);
      const skuList = res.data?.data || [];
      const enriched = await Promise.all(
        skuList.map(async (sku) => {
          try {
            const inv = await productService.getInventory(sku.id);
            const invData = inv.data?.data;
            return { ...sku, quantity: invData?.quantity ?? '-', lowStock: invData?.lowStock ?? false };
          } catch {
            return { ...sku, quantity: '-', lowStock: false };
          }
        }),
      );
      setSkus(enriched);
    } catch {
      message.error('Failed to load SKUs');
    } finally {
      setLoading(false);
    }
  }, []);

  const handleProductChange = (pid) => {
    setSelectedProductId(pid);
    fetchSkus(pid);
  };

  const openCreate = () => {
    setEditingId(null);
    setApiError('');
    form.resetFields();
    form.setFieldsValue({ status: 'ACTIVE' });
    setModalOpen(true);
  };

  const openEdit = (record) => {
    setEditingId(record.id);
    setApiError('');
    form.setFieldsValue({
      skuCode: record.skuCode,
      sellingPrice: record.sellingPrice,
      status: record.status,
    });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setConfirmLoading(true);
    setApiError('');
    try {
      if (editingId) {
        await productService.updateSku(editingId, values);
        message.success('SKU updated');
      } else {
        await productService.createSku({ ...values, productId: selectedProductId });
        message.success('SKU created');
      }
      setModalOpen(false);
      form.resetFields();
      setEditingId(null);
      fetchSkus(selectedProductId);
    } catch (err) {
      setApiError(err.response?.data?.message || 'Operation failed');
    } finally {
      setConfirmLoading(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await productService.deleteSku(id);
      message.success('SKU deleted');
      fetchSkus(selectedProductId);
    } catch (err) {
      message.error(err.response?.data?.message || 'Delete failed');
    }
  };

  const openInventory = (sku) => {
    setInventoryModal(sku);
    inventoryForm.setFieldsValue({ quantity: sku.quantity !== '-' ? sku.quantity : 0 });
  };

  const handleInventoryUpdate = async (values) => {
    setInventoryLoading(true);
    try {
      await productService.updateInventory(inventoryModal.id, values);
      message.success('Inventory updated');
      setInventoryModal(null);
      inventoryForm.resetFields();
      fetchSkus(selectedProductId);
    } catch (err) {
      message.error(err.response?.data?.message || 'Update failed');
    } finally {
      setInventoryLoading(false);
    }
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: 'SKU Code', dataIndex: 'skuCode', width: 150 },
    { title: 'Selling Price', dataIndex: 'sellingPrice', width: 120, render: (v) => `₹${Number(v || 0).toFixed(2)}` },
    {
      title: 'Inventory', width: 140,
      render: (_, record) => {
        if (record.quantity === '-') return <Text type="secondary">N/A</Text>;
        return record.lowStock
          ? <Badge status="error" text={<Text type="danger"><WarningOutlined /> {record.quantity} (Low)</Text>} />
          : <Tag color="green">{record.quantity}</Tag>;
      },
    },
    {
      title: 'Status', dataIndex: 'status', width: 90,
      render: (v) => <Tag color={v === 'ACTIVE' ? 'green' : 'default'}>{v}</Tag>,
    },
    { title: 'Created', dataIndex: 'createdAt', width: 170, responsive: ['lg'] },
    ...(canWrite
      ? [{
          title: 'Actions', width: 180, fixed: 'right',
          render: (_, record) => (
            <Space size="small">
              <Tooltip title="Edit SKU"><Button size="small" icon={<EditOutlined />} onClick={() => openEdit(record)} /></Tooltip>
              <Tooltip title="Update Inventory">
                <Button size="small" type="dashed" onClick={() => openInventory(record)}>Qty</Button>
              </Tooltip>
              {isAdmin && (
                <Popconfirm title="Delete this SKU?" onConfirm={() => handleDelete(record.id)} okButtonProps={{ danger: true }}>
                  <Tooltip title="Delete"><Button size="small" danger icon={<DeleteOutlined />} /></Tooltip>
                </Popconfirm>
              )}
            </Space>
          ),
        }]
      : []),
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
        <Title level={4} style={{ margin: 0 }}>SKU Management</Title>
        <Space>
          <Select
            showSearch
            optionFilterProp="label"
            placeholder="Select product"
            style={{ width: 280 }}
            value={selectedProductId}
            onChange={handleProductChange}
            allowClear
            options={products.map((p) => ({ value: p.id, label: `${p.name} (ID: ${p.id})` }))}
          />
          <Tooltip title="Refresh"><Button icon={<ReloadOutlined />} onClick={() => fetchSkus(selectedProductId)} disabled={!selectedProductId} /></Tooltip>
          {canWrite && selectedProductId && (
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreate}>Add SKU</Button>
          )}
        </Space>
      </div>

      <Card bordered={false} bodyStyle={{ padding: 0 }}>
        {!selectedProductId ? (
          <Empty description="Select a product to view SKUs" style={{ padding: 60 }} />
        ) : (
          <Table
            columns={columns}
            dataSource={skus}
            rowKey="id"
            loading={loading}
            size="middle"
            pagination={{ pageSize: 10, showSizeChanger: true, showTotal: (t) => `${t} SKUs` }}
            scroll={{ x: 900 }}
            locale={{ emptyText: <Empty description="No SKUs for this product" /> }}
          />
        )}
      </Card>

      {/* SKU Create/Edit Modal */}
      <Modal
        title={editingId ? 'Edit SKU' : 'New SKU'}
        open={modalOpen}
        onCancel={() => { setModalOpen(false); form.resetFields(); setEditingId(null); setApiError(''); }}
        onOk={() => form.submit()}
        confirmLoading={confirmLoading}
        destroyOnClose
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit} style={{ marginTop: 16 }}>
          {apiError && <Alert message={apiError} type="error" showIcon closable style={{ marginBottom: 16 }} onClose={() => setApiError('')} />}
          <Form.Item name="skuCode" label="SKU Code" rules={[{ required: true, message: 'SKU Code is required' }, { pattern: /^\S+$/, message: 'No spaces allowed' }]}>
            <Input placeholder="e.g. SKU-001" disabled={!!editingId} />
          </Form.Item>
          <Form.Item name="sellingPrice" label="Selling Price (₹)"
            rules={[{ required: true, message: 'Required' }, { type: 'number', min: 0, message: 'Must be >= 0' }]}>
            <InputNumber style={{ width: '100%' }} precision={2} min={0} placeholder="0.00" />
          </Form.Item>
          <Form.Item name="status" label="Status">
            <Select options={[{ value: 'ACTIVE', label: 'Active' }, { value: 'INACTIVE', label: 'Inactive' }]} />
          </Form.Item>
        </Form>
      </Modal>

      {/* Inventory Update Modal */}
      <Modal
        title={`Update Inventory — ${inventoryModal?.skuCode || ''}`}
        open={!!inventoryModal}
        onCancel={() => { setInventoryModal(null); inventoryForm.resetFields(); }}
        onOk={() => inventoryForm.submit()}
        confirmLoading={inventoryLoading}
        destroyOnClose
      >
        <Form form={inventoryForm} layout="vertical" onFinish={handleInventoryUpdate} style={{ marginTop: 16 }}>
          <Form.Item name="quantity" label="Quantity" rules={[{ required: true }, { type: 'number', min: 0, message: 'Cannot be negative' }]}>
            <InputNumber style={{ width: '100%' }} min={0} placeholder="0" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
