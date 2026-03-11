import { useEffect, useState, useCallback } from 'react';
import {
  Typography, Table, Button, Modal, Form, Input, Select, Space,
  message, Popconfirm, Card, Empty, Tooltip, Tabs, Tag, Divider,
} from 'antd';
import {
  PlusOutlined, DeleteOutlined, ReloadOutlined, LinkOutlined, SearchOutlined,
} from '@ant-design/icons';
import { useAuth } from '../context/AuthContext';
import productService from '../services/productService';

const { Title, Text } = Typography;

export default function Tags() {
  const [groups, setGroups] = useState([]);
  const [values, setValues] = useState([]);
  const [selectedGroupId, setSelectedGroupId] = useState(null);
  const [loadingG, setLoadingG] = useState(false);
  const [loadingV, setLoadingV] = useState(false);
  const [groupModal, setGroupModal] = useState(false);
  const [valueModal, setValueModal] = useState(false);
  const [mapModal, setMapModal] = useState(false);
  const [confirmLoading, setConfirmLoading] = useState(false);

  const [products, setProducts] = useState([]);
  const [skus, setSkus] = useState([]);
  const [allTagValues, setAllTagValues] = useState([]);
  const [mapProductId, setMapProductId] = useState(null);

  const [filterSlug, setFilterSlug] = useState('');
  const [filteredSkus, setFilteredSkus] = useState([]);
  const [filterLoading, setFilterLoading] = useState(false);

  const [groupForm] = Form.useForm();
  const [valueForm] = Form.useForm();
  const [mapForm] = Form.useForm();
  const { canWrite, isAdmin } = useAuth();

  const fetchGroups = useCallback(async () => {
    setLoadingG(true);
    try {
      const res = await productService.getTagGroups();
      setGroups(res.data?.data || []);
    } catch { message.error('Failed to load tag groups'); }
    finally { setLoadingG(false); }
  }, []);

  const fetchValues = useCallback(async (gid) => {
    if (!gid) { setValues([]); return; }
    setLoadingV(true);
    try {
      const res = await productService.getTagValues(gid);
      setValues(res.data?.data || []);
    } catch { message.error('Failed to load tag values'); }
    finally { setLoadingV(false); }
  }, []);

  useEffect(() => { fetchGroups(); }, [fetchGroups]);

  const handleSelectGroup = (gid) => {
    setSelectedGroupId(gid);
    fetchValues(gid);
  };

  const handleCreateGroup = async (vals) => {
    setConfirmLoading(true);
    try {
      await productService.createTagGroup(vals);
      message.success('Tag group created');
      setGroupModal(false);
      groupForm.resetFields();
      fetchGroups();
    } catch (err) { message.error(err.response?.data?.message || 'Failed'); }
    finally { setConfirmLoading(false); }
  };

  const handleDeleteGroup = async (id) => {
    try {
      await productService.deleteTagGroup(id);
      message.success('Tag group deleted');
      if (selectedGroupId === id) { setSelectedGroupId(null); setValues([]); }
      fetchGroups();
    } catch (err) { message.error(err.response?.data?.message || 'Delete failed'); }
  };

  const handleCreateValue = async (vals) => {
    setConfirmLoading(true);
    try {
      await productService.createTagValue({ ...vals, tagGroupId: selectedGroupId });
      message.success('Tag value created');
      setValueModal(false);
      valueForm.resetFields();
      fetchValues(selectedGroupId);
    } catch (err) { message.error(err.response?.data?.message || 'Failed'); }
    finally { setConfirmLoading(false); }
  };

  const handleDeleteValue = async (id) => {
    try {
      await productService.deleteTagValue(id);
      message.success('Tag value deleted');
      fetchValues(selectedGroupId);
    } catch (err) { message.error(err.response?.data?.message || 'Delete failed'); }
  };

  const openMapModal = async () => {
    setMapModal(true);
    mapForm.resetFields();
    setSkus([]);
    setAllTagValues([]);
    setMapProductId(null);
    try {
      const res = await productService.getProducts();
      setProducts(res.data?.data || []);
      const gRes = await productService.getTagGroups();
      const gs = gRes.data?.data || [];
      const tvs = [];
      for (const g of gs) {
        try {
          const vRes = await productService.getTagValues(g.id);
          (vRes.data?.data || []).forEach((v) => tvs.push({ ...v, groupName: g.name }));
        } catch { /* skip */ }
      }
      setAllTagValues(tvs);
    } catch { message.error('Failed to load mapping data'); }
  };

  const handleProductChangeForMap = async (pid) => {
    setMapProductId(pid);
    mapForm.setFieldValue('skuId', undefined);
    setSkus([]);
    if (!pid) return;
    try {
      const res = await productService.getSkus(pid);
      setSkus(res.data?.data || []);
    } catch { message.error('Failed to load SKUs'); }
  };

  const handleMapSubmit = async (vals) => {
    setConfirmLoading(true);
    try {
      await productService.mapSkuTags({ skuId: vals.skuId, tagValueIds: vals.tagValueIds });
      message.success('Tags mapped to SKU');
      setMapModal(false);
      mapForm.resetFields();
    } catch (err) { message.error(err.response?.data?.message || 'Mapping failed'); }
    finally { setConfirmLoading(false); }
  };

  const handleFilterBySlug = async () => {
    if (!filterSlug.trim()) { message.warning('Enter a tag value slug'); return; }
    setFilterLoading(true);
    try {
      const res = await productService.getSkusByTag(filterSlug.trim());
      setFilteredSkus(res.data?.data || []);
    } catch { message.error('Failed to filter SKUs'); }
    finally { setFilterLoading(false); }
  };

  const groupColumns = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: 'Name', dataIndex: 'name' },
    { title: 'Slug', dataIndex: 'slug' },
    ...(isAdmin ? [{
      title: '', width: 50,
      render: (_, r) => (
        <Popconfirm title="Delete group?" onConfirm={() => handleDeleteGroup(r.id)} okButtonProps={{ danger: true }}>
          <Button size="small" danger icon={<DeleteOutlined />} type="text" />
        </Popconfirm>
      ),
    }] : []),
  ];

  const valueColumns = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: 'Name', dataIndex: 'name' },
    { title: 'Slug', dataIndex: 'slug' },
    ...(isAdmin ? [{
      title: '', width: 50,
      render: (_, r) => (
        <Popconfirm title="Delete value?" onConfirm={() => handleDeleteValue(r.id)} okButtonProps={{ danger: true }}>
          <Button size="small" danger icon={<DeleteOutlined />} type="text" />
        </Popconfirm>
      ),
    }] : []),
  ];

  const filteredSkuColumns = [
    { title: 'SKU ID', dataIndex: 'id', width: 80 },
    { title: 'SKU Code', dataIndex: 'skuCode' },
    { title: 'Selling Price', dataIndex: 'sellingPrice', render: (v) => `₹${Number(v || 0).toFixed(2)}` },
    { title: 'Status', dataIndex: 'status', render: (v) => <Tag color={v === 'ACTIVE' ? 'green' : 'default'}>{v}</Tag> },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
        <Title level={4} style={{ margin: 0 }}>Tag Management</Title>
        <Space>
          {canWrite && <Button icon={<LinkOutlined />} onClick={openMapModal}>Map Tags to SKU</Button>}
        </Space>
      </div>

      <div style={{ display: 'flex', gap: 20, flexWrap: 'wrap', marginBottom: 24 }}>
        <Card
          title="Tag Groups"
          style={{ flex: 1, minWidth: 350 }}
          extra={
            <Space>
              <Tooltip title="Refresh"><Button size="small" icon={<ReloadOutlined />} onClick={fetchGroups} /></Tooltip>
              {canWrite && <Button size="small" icon={<PlusOutlined />} onClick={() => { groupForm.resetFields(); setGroupModal(true); }}>Add</Button>}
            </Space>
          }
        >
          <Table
            columns={groupColumns}
            dataSource={groups}
            rowKey="id"
            size="small"
            loading={loadingG}
            pagination={false}
            onRow={(r) => ({
              onClick: () => handleSelectGroup(r.id),
              style: { cursor: 'pointer', background: r.id === selectedGroupId ? '#e6f7ff' : undefined },
            })}
            locale={{ emptyText: <Empty description="No tag groups" image={Empty.PRESENTED_IMAGE_SIMPLE} /> }}
          />
        </Card>

        <Card
          title={selectedGroupId ? 'Tag Values' : 'Tag Values — Select a group'}
          style={{ flex: 1, minWidth: 350 }}
          extra={canWrite && selectedGroupId && (
            <Button size="small" icon={<PlusOutlined />} onClick={() => { valueForm.resetFields(); setValueModal(true); }}>Add</Button>
          )}
        >
          {!selectedGroupId ? (
            <Empty description="Click a tag group to view values" image={Empty.PRESENTED_IMAGE_SIMPLE} />
          ) : (
            <Table
              columns={valueColumns}
              dataSource={values}
              rowKey="id"
              size="small"
              loading={loadingV}
              pagination={false}
              locale={{ emptyText: <Empty description="No tag values" image={Empty.PRESENTED_IMAGE_SIMPLE} /> }}
            />
          )}
        </Card>
      </div>

      <Card title="Filter SKUs by Tag Slug" bordered={false}>
        <Space size="middle" style={{ marginBottom: 16 }}>
          <Input
            placeholder="e.g. electronics"
            value={filterSlug}
            onChange={(e) => setFilterSlug(e.target.value)}
            onPressEnter={handleFilterBySlug}
            style={{ width: 260 }}
            prefix={<SearchOutlined />}
            allowClear
          />
          <Button type="primary" onClick={handleFilterBySlug} loading={filterLoading}>Search</Button>
        </Space>
        {filteredSkus.length > 0 ? (
          <Table columns={filteredSkuColumns} dataSource={filteredSkus} rowKey="id" size="small" pagination={{ pageSize: 10 }} />
        ) : (
          <Empty description="Search by tag slug to find SKUs" image={Empty.PRESENTED_IMAGE_SIMPLE} />
        )}
      </Card>

      {/* Create Tag Group Modal */}
      <Modal title="New Tag Group" open={groupModal} onCancel={() => setGroupModal(false)} onOk={() => groupForm.submit()} confirmLoading={confirmLoading} destroyOnClose>
        <Form form={groupForm} layout="vertical" onFinish={handleCreateGroup} style={{ marginTop: 16 }}>
          <Form.Item name="name" label="Name" rules={[{ required: true, message: 'Required' }, { min: 2 }]}>
            <Input placeholder="e.g. Color" />
          </Form.Item>
          <Form.Item name="slug" label="Slug" rules={[{ required: true, message: 'Required' }, { pattern: /^[a-z0-9-]+$/, message: 'lowercase, numbers, hyphens only' }]}>
            <Input placeholder="e.g. color" />
          </Form.Item>
        </Form>
      </Modal>

      {/* Create Tag Value Modal */}
      <Modal title="New Tag Value" open={valueModal} onCancel={() => setValueModal(false)} onOk={() => valueForm.submit()} confirmLoading={confirmLoading} destroyOnClose>
        <Form form={valueForm} layout="vertical" onFinish={handleCreateValue} style={{ marginTop: 16 }}>
          <Form.Item name="name" label="Name" rules={[{ required: true, message: 'Required' }, { min: 2 }]}>
            <Input placeholder="e.g. Red" />
          </Form.Item>
          <Form.Item name="slug" label="Slug" rules={[{ required: true, message: 'Required' }, { pattern: /^[a-z0-9-]+$/, message: 'lowercase, numbers, hyphens only' }]}>
            <Input placeholder="e.g. red" />
          </Form.Item>
        </Form>
      </Modal>

      {/* Map Tags to SKU Modal */}
      <Modal title="Map Tags to SKU" open={mapModal} onCancel={() => setMapModal(false)} onOk={() => mapForm.submit()} confirmLoading={confirmLoading} width={520} destroyOnClose>
        <Form form={mapForm} layout="vertical" onFinish={handleMapSubmit} style={{ marginTop: 16 }}>
          <Form.Item label="Product">
            <Select showSearch optionFilterProp="label" placeholder="Select product" onChange={handleProductChangeForMap} value={mapProductId} allowClear
              options={products.map((p) => ({ value: p.id, label: p.name }))} />
          </Form.Item>
          <Form.Item name="skuId" label="SKU" rules={[{ required: true, message: 'Select a SKU' }]}>
            <Select showSearch optionFilterProp="label" placeholder="Select SKU" disabled={!mapProductId}
              options={skus.map((s) => ({ value: s.id, label: `${s.skuCode} (₹${s.sellingPrice})` }))} />
          </Form.Item>
          <Form.Item name="tagValueIds" label="Tag Values" rules={[{ required: true, message: 'Select at least one tag value' }]}>
            <Select mode="multiple" placeholder="Select tag values" optionFilterProp="label" showSearch
              options={allTagValues.map((tv) => ({ value: tv.id, label: `${tv.name} (${tv.groupName})` }))} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
