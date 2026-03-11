import { useEffect, useState, useCallback } from 'react';
import {
  Typography, Table, Button, Modal, Form, Input, Select, Space, Tag,
  message, Popconfirm, Card, Empty, Tooltip,
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined,
} from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';
import productService from '../services/productService';

const { Title } = Typography;
const { Search } = Input;

export default function Categories() {
  const [data, setData] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [confirmLoading, setConfirmLoading] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState('');
  const [form] = Form.useForm();
  const { canWrite, isAdmin } = useAuth();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await productService.getCategories();
      const list = res.data?.data || [];
      setData(list);
      setFiltered(list);
    } catch {
      message.error('Failed to load categories');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchData(); }, [fetchData]);

  useEffect(() => {
    if (!search) { setFiltered(data); return; }
    const q = search.toLowerCase();
    setFiltered(data.filter((c) =>
      c.name?.toLowerCase().includes(q) || c.description?.toLowerCase().includes(q),
    ));
  }, [search, data]);

  const openCreate = () => {
    setEditingId(null);
    form.resetFields();
    form.setFieldsValue({ status: 'ACTIVE' });
    setModalOpen(true);
  };

  const openEdit = (record) => {
    setEditingId(record.id);
    form.setFieldsValue({
      name: record.name,
      description: record.description,
      status: record.status,
    });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setConfirmLoading(true);
    try {
      if (editingId) {
        await productService.updateCategory(editingId, values);
        message.success('Category updated');
      } else {
        await productService.createCategory(values);
        message.success('Category created');
      }
      setModalOpen(false);
      form.resetFields();
      setEditingId(null);
      fetchData();
    } catch (err) {
      message.error(err.response?.data?.message || 'Operation failed');
    } finally {
      setConfirmLoading(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await productService.deleteCategory(id);
      message.success('Category deleted');
      fetchData();
    } catch (err) {
      message.error(err.response?.data?.message || 'Delete failed');
    }
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', width: 70, sorter: (a, b) => a.id - b.id },
    { title: 'Name', dataIndex: 'name', sorter: (a, b) => a.name.localeCompare(b.name) },
    { title: 'Description', dataIndex: 'description', ellipsis: true, responsive: ['md'] },
    {
      title: 'Status', dataIndex: 'status', width: 100,
      render: (v) => <Tag color={v === 'ACTIVE' ? 'green' : 'default'}>{v}</Tag>,
      filters: [{ text: 'ACTIVE', value: 'ACTIVE' }, { text: 'INACTIVE', value: 'INACTIVE' }],
      onFilter: (val, record) => record.status === val,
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
                <Popconfirm
                  title="Delete category?"
                  description="All subcategories under this will also be affected."
                  onConfirm={() => handleDelete(record.id)}
                  okText="Delete"
                  okButtonProps={{ danger: true }}
                >
                  <Tooltip title="Delete">
                    <Button size="small" danger icon={<DeleteOutlined />} />
                  </Tooltip>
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
        <Title level={4} style={{ margin: 0 }}>Categories</Title>
        <Space>
          <Search
            placeholder="Search categories..."
            allowClear
            onChange={(e) => setSearch(e.target.value)}
            style={{ width: 220 }}
          />
          <Tooltip title="Refresh"><Button icon={<ReloadOutlined />} onClick={fetchData} /></Tooltip>
          {canWrite && (
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreate}>
              Add Category
            </Button>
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
          pagination={{ pageSize: 10, showSizeChanger: true, showTotal: (t) => `${t} categories` }}
          scroll={{ x: 700 }}
          locale={{ emptyText: <Empty description="No categories found" /> }}
        />
      </Card>

      <Modal
        title={editingId ? 'Edit Category' : 'New Category'}
        open={modalOpen}
        onCancel={() => { setModalOpen(false); form.resetFields(); setEditingId(null); }}
        onOk={() => form.submit()}
        confirmLoading={confirmLoading}
        destroyOnClose
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit} style={{ marginTop: 16 }}>
          <Form.Item
            name="name"
            label="Category Name"
            rules={[
              { required: true, message: 'Name is required' },
              { min: 2, message: 'Name must be at least 2 characters' },
              { max: 100, message: 'Name must be less than 100 characters' },
            ]}
          >
            <Input placeholder="Enter category name" />
          </Form.Item>
          <Form.Item
            name="description"
            label="Description"
            rules={[{ max: 500, message: 'Description too long' }]}
          >
            <Input.TextArea rows={3} placeholder="Enter description" showCount maxLength={500} />
          </Form.Item>
          <Form.Item name="status" label="Status">
            <Select options={[{ value: 'ACTIVE', label: 'Active' }, { value: 'INACTIVE', label: 'Inactive' }]} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
