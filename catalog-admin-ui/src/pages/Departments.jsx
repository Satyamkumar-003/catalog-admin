import { useEffect, useState, useCallback } from 'react';
import {
  Typography, Table, Button, Modal, Form, Input, InputNumber, Select,
  Space, Tag, message, Card, Empty, Tooltip, Alert,
} from 'antd';
import { PlusOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';
import productService from '../services/productService';

const { Title } = Typography;

export default function Departments() {
  const [categories, setCategories] = useState([]);
  const [subcategories, setSubcategories] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [selectedCatId, setSelectedCatId] = useState(null);
  const [selectedSubId, setSelectedSubId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [modalType, setModalType] = useState(null); // 'subcategory' | 'department'
  const [form] = Form.useForm();
  const [confirmLoading, setConfirmLoading] = useState(false);
  const { canWrite } = useAuth();

  const fetchCategories = useCallback(async () => {
    try {
      const res = await productService.getCategories();
      setCategories(res.data?.data || []);
    } catch {
      message.error('Failed to load categories');
    }
  }, []);

  useEffect(() => { fetchCategories(); }, [fetchCategories]);

  const fetchSubcategories = async (catId) => {
    setSelectedCatId(catId);
    setSelectedSubId(null);
    setDepartments([]);
    setSubcategories([]);
    if (!catId) return;
    setLoading(true);
    try {
      const res = await productService.getSubcategories(catId);
      setSubcategories(res.data?.data || []);
    } catch {
      message.error('Failed to load subcategories');
    } finally {
      setLoading(false);
    }
  };

  const fetchDepartments = async (subId) => {
    setSelectedSubId(subId);
    setDepartments([]);
    if (!subId) return;
    setLoading(true);
    try {
      const res = await productService.getDepartments(subId);
      setDepartments(res.data?.data || []);
    } catch {
      message.error('Failed to load departments');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (values) => {
    setConfirmLoading(true);
    try {
      if (modalType === 'subcategory') {
        await productService.createSubcategory({ ...values, categoryId: selectedCatId });
        message.success('Subcategory created');
        fetchSubcategories(selectedCatId);
      } else {
        await productService.createDepartment({ ...values, subcategoryId: selectedSubId });
        message.success('Department created');
        fetchDepartments(selectedSubId);
      }
      setModalType(null);
      form.resetFields();
    } catch (err) {
      message.error(err.response?.data?.message || 'Operation failed');
    } finally {
      setConfirmLoading(false);
    }
  };

  const subcategoryColumns = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: 'Name', dataIndex: 'name' },
    { title: 'Description', dataIndex: 'description', ellipsis: true },
    { title: 'Created', dataIndex: 'createdAt', width: 170, responsive: ['lg'] },
  ];

  const departmentColumns = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: 'Name', dataIndex: 'name' },
    { title: 'Threshold %', dataIndex: 'priceThresholdPercent', width: 120 },
    { title: 'Created', dataIndex: 'createdAt', width: 170, responsive: ['lg'] },
  ];

  return (
    <div>
      <Title level={4}>Departments &amp; Subcategories</Title>

      <Card bordered={false} style={{ marginBottom: 20 }}>
        <Space size="large" wrap>
          <div>
            <div style={{ marginBottom: 6, fontWeight: 500, fontSize: 13, color: '#666' }}>Category</div>
            <Select
              showSearch
              optionFilterProp="label"
              placeholder="Select category"
              style={{ width: 220 }}
              value={selectedCatId}
              onChange={fetchSubcategories}
              allowClear
              options={categories.map((c) => ({ value: c.id, label: c.name }))}
            />
          </div>
          <div>
            <div style={{ marginBottom: 6, fontWeight: 500, fontSize: 13, color: '#666' }}>Subcategory</div>
            <Select
              showSearch
              optionFilterProp="label"
              placeholder="Select subcategory"
              style={{ width: 220 }}
              value={selectedSubId}
              onChange={fetchDepartments}
              allowClear
              disabled={!selectedCatId}
              options={subcategories.map((s) => ({ value: s.id, label: s.name }))}
            />
          </div>
        </Space>
      </Card>

      <div style={{ display: 'flex', gap: 20, flexWrap: 'wrap' }}>
        <Card
          title="Subcategories"
          style={{ flex: 1, minWidth: 380 }}
          extra={canWrite && selectedCatId && (
            <Button size="small" icon={<PlusOutlined />} onClick={() => { form.resetFields(); setModalType('subcategory'); }}>
              Add
            </Button>
          )}
        >
          {!selectedCatId ? (
            <Empty description="Select a category to view subcategories" image={Empty.PRESENTED_IMAGE_SIMPLE} />
          ) : (
            <Table
              columns={subcategoryColumns}
              dataSource={subcategories}
              rowKey="id"
              size="small"
              loading={loading}
              pagination={false}
              onRow={(record) => ({
                onClick: () => fetchDepartments(record.id),
                style: { cursor: 'pointer', background: record.id === selectedSubId ? '#e6f7ff' : undefined },
              })}
              locale={{ emptyText: <Empty description="No subcategories" image={Empty.PRESENTED_IMAGE_SIMPLE} /> }}
            />
          )}
        </Card>

        <Card
          title="Departments"
          style={{ flex: 1, minWidth: 380 }}
          extra={canWrite && selectedSubId && (
            <Button size="small" icon={<PlusOutlined />} onClick={() => { form.resetFields(); setModalType('department'); }}>
              Add
            </Button>
          )}
        >
          {!selectedSubId ? (
            <Empty description="Select a subcategory to view departments" image={Empty.PRESENTED_IMAGE_SIMPLE} />
          ) : (
            <Table
              columns={departmentColumns}
              dataSource={departments}
              rowKey="id"
              size="small"
              loading={loading}
              pagination={false}
              locale={{ emptyText: <Empty description="No departments" image={Empty.PRESENTED_IMAGE_SIMPLE} /> }}
            />
          )}
        </Card>
      </div>

      <Modal
        title={modalType === 'subcategory' ? 'New Subcategory' : 'New Department'}
        open={!!modalType}
        onCancel={() => { setModalType(null); form.resetFields(); }}
        onOk={() => form.submit()}
        confirmLoading={confirmLoading}
        destroyOnClose
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit} style={{ marginTop: 16 }}>
          <Form.Item
            name="name"
            label="Name"
            rules={[{ required: true, message: 'Name is required' }, { min: 2, message: 'Min 2 characters' }]}
          >
            <Input placeholder="Enter name" />
          </Form.Item>
          {modalType === 'subcategory' && (
            <Form.Item name="description" label="Description">
              <Input.TextArea rows={2} placeholder="Enter description" />
            </Form.Item>
          )}
          {modalType === 'department' && (
            <Form.Item name="priceThresholdPercent" label="Price Threshold %">
              <InputNumber style={{ width: '100%' }} min={0} max={100} precision={2} placeholder="e.g. 5.00" />
            </Form.Item>
          )}
        </Form>
      </Modal>
    </div>
  );
}
