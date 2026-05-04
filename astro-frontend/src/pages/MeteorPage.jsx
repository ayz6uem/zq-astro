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
  Badge,
} from 'antd'
import { PlusOutlined, EyeOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'

const showerLabels = {
  PERSEIDS: '英仙座流星雨',
  LEONIDS: '狮子座流星雨',
  GEMINIDS: '双子座流星雨',
  QUADRANTIDS: '象限仪座流星雨',
  ETA_AQUARIIDS: '宝瓶座η流星雨',
  SPORADIC: '偶发流星',
  OTHER: '其他',
}

const showerColors = {
  PERSEIDS: 'orange',
  LEONIDS: 'gold',
  GEMINIDS: 'blue',
  QUADRANTIDS: 'purple',
  ETA_AQUARIIDS: 'cyan',
  SPORADIC: 'default',
  OTHER: 'default',
}

const statusLabels = {
  PENDING_REVIEW: '待审核',
  VERIFIED: '已验证',
  REJECTED: '已拒绝',
}

const statusColors = {
  PENDING_REVIEW: 'warning',
  VERIFIED: 'success',
  REJECTED: 'error',
}

const colorLabels = {
  WHITE: '白色',
  YELLOW: '黄色',
  GREEN: '绿色',
  BLUE: '蓝色',
  RED: '红色',
  ORANGE: '橙色',
  MULTI: '多彩',
}

function MeteorPage() {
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
      const response = await api.get('/meteors', {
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
      message.error('加载流星报告列表失败')
    } finally {
      setLoading(false)
    }
  }

  const showDetail = (report) => {
    setDetailModal({ visible: true, report })
  }

  const columns = [
    {
      title: '流星雨',
      dataIndex: 'meteorShower',
      key: 'meteorShower',
      render: (shower) => (
        <Tag color={showerColors[shower] || 'default'}>
          {showerLabels[shower] || shower}
        </Tag>
      ),
    },
    {
      title: '观测时间',
      dataIndex: 'startTime',
      key: 'startTime',
    },
    {
      title: '观测数量',
      dataIndex: 'count',
      key: 'count',
      render: (count) => (
        <span className="meteor-badge">{count}</span>
      ),
    },
    {
      title: '估计亮度',
      dataIndex: 'estimatedMagnitude',
      key: 'estimatedMagnitude',
      render: (mag) => (mag ? `m=${mag}` : '-'),
    },
    {
      title: '颜色',
      dataIndex: 'color',
      key: 'color',
      render: (color) => colorLabels[color] || color,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Badge status={statusColors[status] || 'default'} text={statusLabels[status] || status} />
      ),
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
        title="流星观测报告列表"
        className="page-card"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate('/meteors/create')}>
            快速上报
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={reports}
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
        title="流星报告详情"
        open={detailModal.visible}
        onCancel={() => setDetailModal({ visible: false, report: null })}
        footer={null}
        width={800}
      >
        {detailModal.report && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="流星雨名称" span={2}>
              <Tag color={showerColors[detailModal.report.meteorShower] || 'default'}>
                {showerLabels[detailModal.report.meteorShower] || detailModal.report.meteorShower}
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="开始时间">
              {detailModal.report.startTime}
            </Descriptions.Item>
            <Descriptions.Item label="结束时间">
              {detailModal.report.endTime}
            </Descriptions.Item>
            <Descriptions.Item label="观测数量">
              <span className="meteor-badge">{detailModal.report.count}</span>
            </Descriptions.Item>
            <Descriptions.Item label="持续时间">
              {detailModal.report.durationSeconds ? `${detailModal.report.durationSeconds} 秒` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="估计亮度">
              {detailModal.report.estimatedMagnitude ? `m=${detailModal.report.estimatedMagnitude}` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="颜色">
              {colorLabels[detailModal.report.color] || detailModal.report.color}
            </Descriptions.Item>
            <Descriptions.Item label="持续尾迹">
              {detailModal.report.persistentTrain === 'YES' ? '是' : 
               detailModal.report.persistentTrain === 'NO' ? '否' : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="状态">
              <Badge status={statusColors[detailModal.report.status] || 'default'} text={statusLabels[detailModal.report.status] || detailModal.report.status} />
            </Descriptions.Item>
            <Descriptions.Item label="备注" span={2}>
              {detailModal.report.notes || '-'}
            </Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  )
}

export default MeteorPage
