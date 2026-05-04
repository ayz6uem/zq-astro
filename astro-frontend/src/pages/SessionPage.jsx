import React, { useState, useEffect } from 'react'
import {
  Table,
  Card,
  Tag,
  Button,
  Space,
  message,
  Modal,
  Descriptions,
} from 'antd'
import { PlusOutlined, EyeOutlined, CalendarOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'

const WeatherTag = ({ condition }) => {
  const colors = {
    CLEAR: 'green',
    PARTLY_CLOUDY: 'gold',
    HAZY: 'orange',
  }
  const labels = {
    CLEAR: '晴朗',
    PARTLY_CLOUDY: '多云',
    HAZY: '有霾',
  }
  return <Tag color={colors[condition] || 'default'}>{labels[condition] || condition}</Tag>
}

function SessionPage() {
  const [sessions, setSessions] = useState([])
  const [loading, setLoading] = useState(true)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  const [detailModal, setDetailModal] = useState({ visible: false, session: null })
  const navigate = useNavigate()

  useEffect(() => {
    loadSessions()
  }, [pagination.current, pagination.pageSize])

  const loadSessions = async () => {
    setLoading(true)
    try {
      const response = await api.get('/sessions', {
        params: {
          page: pagination.current,
          size: pagination.pageSize,
        },
      })
      const data = response.data || {}
      setSessions(data.records || [])
      setPagination((prev) => ({
        ...prev,
        total: data.total || 0,
      }))
    } catch (error) {
      message.error('加载观测会话列表失败')
    } finally {
      setLoading(false)
    }
  }

  const showDetail = (session) => {
    setDetailModal({ visible: true, session })
  }

  const columns = [
    {
      title: '观测日期',
      dataIndex: 'date',
      key: 'date',
      render: (text) => <Tag icon={<CalendarOutlined />}>{text}</Tag>,
    },
    {
      title: '开始时间',
      dataIndex: 'startTime',
      key: 'startTime',
    },
    {
      title: '结束时间',
      dataIndex: 'endTime',
      key: 'endTime',
    },
    {
      title: '天气',
      dataIndex: 'weatherCondition',
      key: 'weatherCondition',
      render: (condition) => <WeatherTag condition={condition} />,
    },
    {
      title: '视宁度',
      dataIndex: 'seeing',
      key: 'seeing',
      render: (val) => (val ? `⭐ ${val}/5` : '-'),
    },
    {
      title: '透明度',
      dataIndex: 'transparency',
      key: 'transparency',
      render: (val) => (val ? `⭐ ${val}/5` : '-'),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => showDetail(record)}>
            详情
          </Button>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <Card
        title="观测会话列表"
        className="page-card"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate('/sessions/create')}>
            新建观测
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={sessions}
          rowKey="id"
          loading={loading}
          pagination={{
            ...pagination,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total) => `共 ${total} 条记录`,
            onChange: (page, pageSize) => setPagination((prev) => ({ ...prev, current: page, pageSize })),
          }}
        />
      </Card>

      <Modal
        title="观测会话详情"
        open={detailModal.visible}
        onCancel={() => setDetailModal({ visible: false, session: null })}
        footer={null}
        width={800}
      >
        {detailModal.session && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="观测日期" span={2}>
              {detailModal.session.date}
            </Descriptions.Item>
            <Descriptions.Item label="开始时间">
              {detailModal.session.startTime}
            </Descriptions.Item>
            <Descriptions.Item label="结束时间">
              {detailModal.session.endTime}
            </Descriptions.Item>
            <Descriptions.Item label="天气状况">
              <WeatherTag condition={detailModal.session.weatherCondition} />
            </Descriptions.Item>
            <Descriptions.Item label="视宁度">
              {detailModal.session.seeing ? `${detailModal.session.seeing}/5` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="透明度">
              {detailModal.session.transparency ? `${detailModal.session.transparency}/5` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="温度">
              {detailModal.session.temperature ? `${detailModal.session.temperature}°C` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="湿度">
              {detailModal.session.humidity ? `${detailModal.session.humidity}%` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="月相">
              {detailModal.session.moonPhase ? `${detailModal.session.moonPhase}%` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="备注">
              {detailModal.session.notes || '-'}
            </Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  )
}

export default SessionPage
