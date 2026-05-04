import React, { useState, useEffect } from 'react'
import {
  Card,
  List,
  Tag,
  Button,
  Space,
  Avatar,
  Typography,
  message,
  Modal,
  Descriptions,
} from 'antd'
import { PlusOutlined, EyeOutlined, UserOutlined, CalendarOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import dayjs from 'dayjs'
import api from '../services/api'

const { Text, Paragraph } = Typography

const statusLabels = {
  DRAFT: '草稿',
  PUBLISHED: '已发布',
}

const statusColors = {
  DRAFT: 'default',
  PUBLISHED: 'green',
}

function ReportPage() {
  const [reports, setReports] = useState([])
  const [loading, setLoading] = useState(true)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  const [detailModal, setDetailModal] = useState({ visible: false, report: null })
  const navigate = useNavigate()

  useEffect(() => {
    loadReports()
  }, [pagination.current, pagination.pageSize])

  const loadReports = async () => {
    setLoading(true)
    try {
      const response = await api.get('/reports', {
        params: {
          page: pagination.current,
          size: pagination.pageSize,
        },
      })
      const data = response.data || {}
      setReports(data.records || [])
      setPagination((prev) => ({
        ...prev,
        total: data.total || 0,
      }))
    } catch (error) {
      message.error('加载观测报告列表失败')
    } finally {
      setLoading(false)
    }
  }

  const showDetail = (report) => {
    setDetailModal({ visible: true, report })
  }

  const renderReportContent = (content) => {
    if (!content) return null
    if (content.startsWith('<')) {
      return <div dangerouslySetInnerHTML={{ __html: content }} />
    }
    return <Paragraph>{content}</Paragraph>
  }

  return (
    <div>
      <Card
        title="观测报告列表"
        className="page-card"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate('/reports/create')}>
            撰写报告
          </Button>
        }
      >
        <List
          loading={loading}
          pagination={{
            ...pagination,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total) => `共 ${total} 条记录`,
            onChange: (page, pageSize) => setPagination((prev) => ({ ...prev, current: page, pageSize })),
          }}
          dataSource={reports}
          renderItem={(item) => (
            <List.Item
              actions={[
                <Button type="link" icon={<EyeOutlined />} onClick={() => showDetail(item)}>
                  查看详情
                </Button>,
              ]}
            >
              <List.Item.Meta
                avatar={<Avatar icon={<UserOutlined />} />}
                title={
                  <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                    <Text strong style={{ fontSize: 16 }}>{item.title}</Text>
                    <Tag color={statusColors[item.status] || 'default'}>
                      {statusLabels[item.status] || item.status}
                    </Tag>
                  </div>
                }
                description={
                  <div style={{ marginTop: 8 }}>
                    <div style={{ display: 'flex', gap: 16, color: '#666', marginBottom: 8 }}>
                      <span>
                        <CalendarOutlined style={{ marginRight: 4 }} />
                        提交时间: {dayjs(item.submittedAt).format('YYYY-MM-DD HH:mm')}
                      </span>
                      {item.highlights && (
                        <Text>亮点: {item.highlights}</Text>
                      )}
                    </div>
                    <Paragraph ellipsis={{ rows: 2 }} style={{ marginBottom: 0 }}>
                      {item.content}
                    </Paragraph>
                  </div>
                }
              />
            </List.Item>
          )}
        />
      </Card>

      <Modal
        title="观测报告详情"
        open={detailModal.visible}
        onCancel={() => setDetailModal({ visible: false, report: null })}
        footer={null}
        width={800}
      >
        {detailModal.report && (
          <div>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="报告标题" span={2}>
                <Text strong style={{ fontSize: 16 }}>
                  {detailModal.report.title}
                </Text>
              </Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={statusColors[detailModal.report.status] || 'default'}>
                  {statusLabels[detailModal.report.status] || detailModal.report.status}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="提交时间">
                {dayjs(detailModal.report.submittedAt).format('YYYY-MM-DD HH:mm')}
              </Descriptions.Item>
              {detailModal.report.highlights && (
                <Descriptions.Item label="亮点描述" span={2}>
                  {detailModal.report.highlights}
                </Descriptions.Item>
              )}
              {detailModal.report.conditions && (
                <Descriptions.Item label="观测条件" span={2}>
                  {detailModal.report.conditions}
                </Descriptions.Item>
              )}
            </Descriptions>

            <div style={{ marginTop: 24 }}>
              <div style={{
                padding: 24,
                background: '#fafafa',
                borderRadius: 8,
                border: '1px solid #e8e8e8',
                lineHeight: 1.8,
              }}>
                {renderReportContent(detailModal.report.content)}
              </div>
            </div>
          </div>
        )}
      </Modal>
    </div>
  )
}

export default ReportPage
