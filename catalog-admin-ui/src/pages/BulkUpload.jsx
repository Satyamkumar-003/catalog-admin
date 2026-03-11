import { useState } from 'react';
import {
  Typography, Upload, Button, Card, message, Alert, Space, Progress,
  Descriptions, Result,
} from 'antd';
import {
  UploadOutlined, FileTextOutlined, InboxOutlined, CheckCircleOutlined,
} from '@ant-design/icons';
import productService from '../services/productService';

const { Title, Text, Paragraph } = Typography;
const { Dragger } = Upload;

export default function BulkUpload() {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const beforeUpload = (f) => {
    const isCSV = f.type === 'text/csv' || f.name.endsWith('.csv');
    if (!isCSV) {
      message.error('Only CSV files are allowed');
      return Upload.LIST_IGNORE;
    }
    if (f.size > 5 * 1024 * 1024) {
      message.error('File must be smaller than 5MB');
      return Upload.LIST_IGNORE;
    }
    setFile(f);
    setResult(null);
    setError('');
    return false;
  };

  const handleUpload = async () => {
    if (!file) { message.warning('Select a CSV file first'); return; }
    setUploading(true);
    setProgress(10);
    setError('');
    setResult(null);
    try {
      setProgress(40);
      const res = await productService.bulkUploadProducts(file);
      setProgress(100);
      setResult(res.data?.data || res.data);
      message.success('Bulk upload successful');
      setFile(null);
    } catch (err) {
      setProgress(0);
      const msg = err.response?.data?.message || err.response?.data?.error || 'Upload failed';
      setError(msg);
    } finally {
      setUploading(false);
    }
  };

  const reset = () => {
    setFile(null);
    setResult(null);
    setError('');
    setProgress(0);
  };

  return (
    <div>
      <Title level={4}>Bulk Product Upload</Title>

      <Card bordered={false} style={{ maxWidth: 700, marginBottom: 24 }}>
        <Paragraph type="secondary">
          Upload a CSV file with columns:{' '}
          <Text code>product_name, department_id, brand_id, description, base_price, threshold_price, sku_code, selling_price, quantity</Text>
        </Paragraph>

        <Dragger
          accept=".csv"
          beforeUpload={beforeUpload}
          fileList={file ? [file] : []}
          onRemove={() => { setFile(null); setResult(null); setError(''); }}
          maxCount={1}
          disabled={uploading}
          style={{ padding: '20px 0' }}
        >
          <p className="ant-upload-drag-icon"><InboxOutlined /></p>
          <p className="ant-upload-text">Click or drag a CSV file here</p>
          <p className="ant-upload-hint">Only .csv files up to 5MB are supported</p>
        </Dragger>

        {uploading && <Progress percent={progress} status="active" style={{ marginTop: 16 }} />}

        <div style={{ marginTop: 20, display: 'flex', gap: 8 }}>
          <Button
            type="primary"
            icon={<UploadOutlined />}
            onClick={handleUpload}
            loading={uploading}
            disabled={!file}
          >
            {uploading ? 'Uploading...' : 'Upload'}
          </Button>
          <Button onClick={reset} disabled={uploading}>Reset</Button>
        </div>
      </Card>

      {error && (
        <Alert
          message="Upload Failed"
          description={error}
          type="error"
          showIcon
          closable
          style={{ maxWidth: 700, marginBottom: 16 }}
          onClose={() => setError('')}
        />
      )}

      {result && (
        <Card bordered={false} style={{ maxWidth: 700 }}>
          <Result
            status="success"
            title="Upload Successful"
            subTitle={result.message || `${result.rowsProcessed || 0} rows processed`}
            extra={<Button onClick={reset}>Upload Another</Button>}
          />
        </Card>
      )}
    </div>
  );
}
