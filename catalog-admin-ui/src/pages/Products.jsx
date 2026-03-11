import { useEffect, useState, useCallback } from 'react';
import {
  Typography, Table, Button, Modal, Form, Input, InputNumber, Select,
  Space, Tag, message, Popconfirm, Card, Empty, Tooltip, Alert,
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined,
} from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';
import productService from '../services/productService';

const { Title } = Typography;
const { Search } = Input;

export default function Products() {
  const [data, setData] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [brands, setBrands] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [confirmLoading, setConfirmLoading] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [apiError, setApiError] = useState('');
  const [search, setSearch] = useState('');
  const [form] = Form.useForm();
  const { canWrite, isAdmin } = useAuth();

  const fetchProducts = useCallback(async () => {
    setLoading(true);
    try {
      const res = await productService.getProducts();
      const list = res.data?.data || [];
      setData(list);
      setFiltered(list);
    } catch {
      message.error('Failed to load products');
    } finally {
      setLoading(false);
    }
  }, []);

  const fetchDependencies = useCallback(async () => {
    try {
      const [brandRes, catRes] = await Promise.all([
        productService.getBrands(),
        productService.getCategories(),
      ]);
      setBrands(brandRes.data?.data || []);
      const cats = catRes.data?.data || [];
      const allDepts = [];
      for (const cat of cats) {
        try {
          const subRes = await productService.getSubcategories(cat.id);
          const subs = subRes.data?.data || [];
          for (const sub of subs) {
            try {
              const deptRes = await productService.getDepartments(sub.id);
              const depts = deptRes.data?.data || [];
              depts.forEach((d) => allDepts.push({ ...d, _label: `${d.name} (${sub.name} / ${cat.name})` }));
            } catch { /* skip */ }
          }
        } catch { /* skip */ }
      }
      setDepartments(allDepts);
    } catch {
      message.error('Failed to load departments/brands');
    }
  }, []);

  useEffect(() => { fetchProducts(); fetchDependencies(); }, [fetchProducts, fetchDependencies]);

  useEffect(() => {
    if (!search) { setFiltered(data); return; }
    const q = search.toLowerCase();
    setFiltered(data.filter((p) =>
      p.name?.toLowerCase().includes(q) || p.description?.toLowerCase().includes(q),
    ));
  }, [search, data]);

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
      departmentId: record.departmentId,
      brandId: record.brandId,
      name: record.name,
      description: record.description,
      basePrice: record.basePrice,
      thresholdPrice: record.thresholdPrice,
      status: record.status,
    });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setConfirmLoading(true);
    setApiError('');
    try {
      if (editingId) {
        await productService.updateProduct(editingId, values);
        message.success('Product updated');
      } else {
        await productService.createProduct(values);
        message.success('Product created');
      }
      setModalOpen(false);
      form.resetFields();
      setEditingId(null);
      fetchProducts();
    } catch (err) {
      const msg = err.response?.data?.message || 'Operation failed';
      setApiError(msg);
    } finally {
      setConfirmLoading(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await productService.deleteProduct(id);
      message.success('Product deleted');
      fetchProducts();
    } catch (err) {
      message.error(err.response?.data?.message || 'Delete failed');
    }
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', width: 60, sorter: (a, b) => a.id - b.id },
    { title: 'Name', dataIndex: 'name', sorter: (a, b) => (a.name || '').localeCompare(b.name || '') },
    { title: 'Base Price', dataIndex: 'basePrice', width: 110, render: (v) => `₹${Number(v || 0).toFixed(2)}` },
    { title: 'Threshold', dataIndex: 'thresholdPrice', width: 110, render: (v) => `₹${Number(v || 0).toFixed(2)}` },
    {
      title: 'Status', dataIndex: 'status', width: 100,
      render: (v) => <Tag color={v === 'ACTIVE' ? 'green' : 'default'}>{v}</Tag>,
    },
    { title: 'Created', dataIndex: 'createdAt', width: 170, responsive: ['lg'] },
    ...(canWrite
      ? [{
          title: 'Actions', width: 120, fixed: 'right',
          render: (_, record) => (
            <Space size="small">
              <Tooltip title="Edit">
                <Button size="small" icon={<EditOutlined />} onClick={() => openEdit(record)} />
              </Tooltip>
              {isAdmin && (
                <Popconfirm title="Delete this product?" onConfirm={() => handleDelete(record.id)} okButtonProps={{ danger: true }}>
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
        <Title level={4} style={{ margin: 0 }}>Products</Title>
        <Space>
          <Search placeholder="Search products..." allowClear onChange={(e) => setSearch(e.target.value)} style={{ width: 220 }} />
          <Tooltip title="Refresh"><Button icon={<ReloadOutlined />} onClick={fetchProducts} /></Tooltip>
          {canWrite && (
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreate}>Add Product</Button>
          )}
        </Space>
      </div>

      <Card bordered={false} bodyStyle={{ padding: 0 }}>
        <Table
          columns={columns}
          dataSource={filtered}
          rowKey="id"
          loading={loading}
          size="middle"
          pagination={{ pageSize: 10, showSizeChanger: true, showTotal: (t) => `${t} products` }}
          scroll={{ x: 800 }}
          locale={{ emptyText: <Empty description="No products found" /> }}
        />
      </Card>

      <Modal
        title={editingId ? 'Edit Product' : 'New Product'}
        open={modalOpen}
        onCancel={() => { setModalOpen(false); form.resetFields(); setEditingId(null); setApiError(''); }}
        onOk={() => form.submit()}
        confirmLoading={confirmLoading}
        width={560}
        destroyOnClose
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit} style={{ marginTop: 16 }}>
          {apiError && <Alert message={apiError} type="error" showIcon closable style={{ marginBottom: 16 }} onClose={() => setApiError('')} />}
          <Form.Item name="name" label="Product Name" rules={[{ required: true, message: 'Name is required' }, { min: 2 }]}>
            <Input placeholder="Enter product name" />
          </Form.Item>
          <div style={{ display: 'flex', gap: 16 }}>
            <Form.Item name="departmentId" label="Department" style={{ flex: 1 }} rules={[{ required: true, message: 'Select a department' }]}>
              <Select showSearch optionFilterProp="label" placeholder="Select department"
                options={departments.map((d) => ({ value: d.id, label: d._label || d.name }))} />
            </Form.Item>
            <Form.Item name="brandId" label="Brand" style={{ flex: 1 }} rules={[{ required: true, message: 'Select a brand' }]}>
              <Select showSearch optionFilterProp="label" placeholder="Select brand"
                options={brands.map((b) => ({ value: b.id, label: b.name }))} />
            </Form.Item>
          </div>
          <Form.Item name="description" label="Description" rules={[{ max: 500 }]}>
            <Input.TextArea rows={2} placeholder="Description" showCount maxLength={500} />
          </Form.Item>
          <div style={{ display: 'flex', gap: 16 }}>
            <Form.Item name="basePrice" label="Base Price (₹)" style={{ flex: 1 }}
              rules={[{ required: true, message: 'Required' }, { type: 'number', min: 0, message: 'Must be >= 0' }]}>
              <InputNumber style={{ width: '100%' }} precision={2} min={0} placeholder="0.00" />
            </Form.Item>
            <Form.Item name="thresholdPrice" label="Threshold Price (₹)" style={{ flex: 1 }}
              rules={[{ required: true, message: 'Required' }, { type: 'number', min: 0, message: 'Must be >= 0' }]}>
              <InputNumber style={{ width: '100%' }} precision={2} min={0} placeholder="0.00" />
            </Form.Item>
          </div>
          <Form.Item name="status" label="Status">
            <Select options={[{ value: 'ACTIVE', label: 'Active' }, { value: 'INACTIVE', label: 'Inactive' }]} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
