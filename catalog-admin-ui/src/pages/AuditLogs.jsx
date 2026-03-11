import { useEffect, useState, useCallback } from 'react';
import {
  Typography, Table, Card, Select, Input, Space, Tag, Empty,
  message, Button, Tooltip, Modal,
} from 'antd';
import { ReloadOutlined, EyeOutlined } from '@ant-design/icons';
import productService from '../services/productService';

const { Title, Text } = Typography;

const ENTITY_TYPES = [
  'CATEGORY', 'SUBCATEGORY', 'DEPARTMENT', 'BRAND',
  'PRODUCT', 'SKU', 'INVENTORY', 'TAG', 'BULK_UPLOAD',
];

const ACTION_COLORS = {
  CREATE: 'green',
  UPDATE: 'blue',
  DELETE: 'red',
  BULK_UPLOAD: 'purple',
};

function JsonView({ data, label }) {
  if (!data) return <Text type="secondary">—</Text>;
  let parsed = data;
  if (typeof data === 'string') {
    try { parsed = JSON.parse(data); } catch { return <Text type="secondary">{data}</Text>; }
  }
  return (
    <pre style={{
      background: '#fafafa', padding: 8, borderRadius: 4, fontSize: 12,
      maxHeight: 300, overflow: 'auto', margin: 0, whiteSpace: 'pre-wrap', wordBreak: 'break-all',
    }}>
      {JSON.stringify(parsed, null, 2)}
    </pre>
  );
}

export default function AuditLogs() {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [pagination, setPagination] = useState({ current: 1, pageSize: 15, total: 0 });
  const [entityType, setEntityType] = useState(undefined);
  const [userId, setUserId] = useState('');
  const [detailModal, setDetailModal] = useState(null);

  const fetchLogs = useCallback(async (page = 1, pageSize = 15) => {
    setLoading(true);
    try {
      const params = {
        limit: pageSize,
        offset: (page - 1) * pageSize,
      };
      if (entityType) params.entityType = entityType;
      if (userId) params.userId = userId;
      const res = await productService.getAuditLogs(params);
      const logs = res.data?.data?.logs || res.data?.data || [];
      setData(logs);
      setPagination((prev) => ({ ...prev, current: page, pageSize, total: logs.length < pageSize ? (page - 1) * pageSize + logs.length : (page) * pageSize + 1 }));
    } catch {
      message.error('Failed to load audit logs');
    } finally {
      setLoading(false);
    }
  }, [entityType, userId]);

  useEffect(() => { fetchLogs(); }, [fetchLogs]);

  const handleTableChange = (pag) => {
    fetchLogs(pag.current, pag.pageSize);
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: 'User ID', dataIndex: 'userId', width: 80 },
    {
      title: 'Entity Type', dataIndex: 'entityType', width: 130,
      render: (v) => <Tag>{v}</Tag>,
    },
    { title: 'Entity ID', dataIndex: 'entityId', width: 80 },
    {
      title: 'Action', dataIndex: 'action', width: 120,
      render: (v) => <Tag color={ACTION_COLORS[v] || 'default'}>{v}</Tag>,
    },
    {
      title: 'Old Value', dataIndex: 'oldValue', ellipsis: true, width: 180, responsive: ['lg'],
      render: (v) => {
        if (!v) return <Text type="secondary">—</Text>;
        const str = typeof v === 'string' ? v : JSON.stringify(v);
        return <Text type="secondary" style={{ fontSize: 12 }}>{str.substring(0, 60)}…</Text>;
      },
    },
    {
      title: 'New Value', dataIndex: 'newValue', ellipsis: true, width: 180, responsive: ['lg'],
      render: (v) => {
        if (!v) return <Text type="secondary">—</Text>;
        const str = typeof v === 'string' ? v : JSON.stringify(v);
        return <Text type="secondary" style={{ fontSize: 12 }}>{str.substring(0, 60)}…</Text>;
      },
    },
    { title: 'Timestamp', dataIndex: 'createdAt', width: 170 },
    {
      title: '', width: 50, fixed: 'right',
      render: (_, record) => (
        <Tooltip title="View Details">
          <Button size="small" type="text" icon={<EyeOutlined />} onClick={() => setDetailModal(record)} />
        </Tooltip>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
        <Title level={4} style={{ margin: 0 }}>Audit Logs</Title>
        <Space wrap>
          <Select
            placeholder="Entity Type"
            style={{ width: 160 }}
            value={entityType}
            onChange={setEntityType}
            allowClear
            options={ENTITY_TYPES.map((t) => ({ value: t, label: t }))}
          />
          <Input
            placeholder="User ID"
            style={{ width: 120 }}
            value={userId}
            onChange={(e) => setUserId(e.target.value)}
            onPressEnter={() => fetchLogs(1)}
            allowClear
            type="number"
          />
          <Tooltip title="Refresh"><Button icon={<ReloadOutlined />} onClick={() => fetchLogs(1)} /></Tooltip>
        </Space>
      </div>

      <Card bordered={false} bodyStyle={{ padding: 0 }}>
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          size="middle"
          pagination={{
            ...pagination,
            showSizeChanger: true,
            pageSizeOptions: ['10', '15', '25', '50'],
          }}
          onChange={handleTableChange}
          scroll={{ x: 1100 }}
          locale={{ emptyText: <Empty description="No audit logs found" /> }}
        />
      </Card>

      <Modal
        title={`Audit Entry #${detailModal?.id || ''}`}
        open={!!detailModal}
        onCancel={() => setDetailModal(null)}
        footer={null}
        width={640}
      >
        {detailModal && (
          <div style={{ marginTop: 8 }}>
            <Space direction="vertical" style={{ width: '100%' }} size="middle">
              <div>
                <Text strong>User ID: </Text><Text>{detailModal.userId}</Text>
                <span style={{ margin: '0 16px' }}>|</span>
                <Text strong>Entity: </Text><Tag>{detailModal.entityType}</Tag>
                <Text strong>ID: </Text><Text>{detailModal.entityId}</Text>
                <span style={{ margin: '0 16px' }}>|</span>
                <Tag color={ACTION_COLORS[detailModal.action] || 'default'}>{detailModal.action}</Tag>
              </div>
              <div>
                <Text strong>Timestamp: </Text><Text>{detailModal.createdAt}</Text>
              </div>
              <div>
                <Text strong>Old Value:</Text>
                <JsonView data={detailModal.oldValue} />
              </div>
              <div>
                <Text strong>New Value:</Text>
                <JsonView data={detailModal.newValue} />
              </div>
            </Space>
          </div>
        )}
      </Modal>
    </div>
  );
}
