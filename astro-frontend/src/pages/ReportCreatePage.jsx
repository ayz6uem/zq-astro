import React, { useState, useEffect } from 'react'
import {
  Card,
  Form,
  Input,
  Select,
  Button,
  message,
  Row,
  Col,
  Space,
  Upload,
  Tag,
} from 'antd'
import { UploadOutlined, SaveOutlined, PlusOutlined } from '@ant-design/icons'
import ReactQuill from 'react-quill'
import 'react-quill/dist/quill.snow.css'
import api from '../services/api'

const { TextArea } = Input

const statusOptions = [
  { value: 'DRAFT', label: '保存为草稿' },
  { value: 'PUBLISHED', label: '立即发布' },
]

function ReportCreatePage() {
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)
  const [content, setContent] = useState('')
  const [sessions, setSessions] = useState([])
  const [equipment, setEquipment] = useState([])

  useEffect(() => {
    loadSessions()
  }, [])

  const loadSessions = async () => {
    try {
      const response = await api.get('/sessions', {
        params: { page: 1, size: 50 },
      })
      const data = response.data || {}
      setSessions(data.records || [])
    } catch (error) {
      console.error('加载观测会话失败:', error)
    }
  }

  const onFinish = async (values) => {
    setLoading(true)
    try {
      const reportData = {
        ...values,
        content,
        submittedAt: new Date().toISOString(),
      }

      const response = await api.post('/reports', reportData)
      message.success(values.status === 'PUBLISHED' ? '报告发布成功' : '报告已保存为草稿')
      form.resetFields()
      setContent('')
    } catch (error) {
      message.error(error.response?.data?.message || '保存失败')
    } finally {
      setLoading(false)
    }
  }

  const quillModules = {
    toolbar: [
      ['bold', 'italic', 'underline', 'strike'],
      ['blockquote', 'code-block'],
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],
      [{ 'header': [1, 2, 3, false }],
      ['link', 'image'],
      ['clean']
    ],
  }

  return (
    <div>
      <Card title="撰写观测报告" className="page-card">
        <Form
          form={form}
          name="report-create"
          onFinish={onFinish}
          layout="vertical"
          initialValues={{
            status: 'DRAFT',
          }}
        >
          <Row gutter={16}>
            <Col xs={24}>
              <Form.Item
                name="title"
                label="报告标题"
                rules={[{ required: true, message: '请输入报告标题' }]}
              >
                <Input size="large" placeholder="请输入报告标题，如：2026年英仙座流星雨观测报告" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item name="sessionId" label="关联观测会话">
                <Select
                  options={sessions.map((s) => ({
                    value: s.id,
                    label: `${s.date} - ${s.startTime} ~ ${s.endTime}`,
                  }))}
                  placeholder="选择关联的观测会话（可选）"
                  allowClear
                />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="status"
                label="发布状态"
                rules={[{ required: true, message: '请选择发布状态' }]}
              >
                <Select options={statusOptions} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24}>
              <Form.Item name="conditions" label="观测条件总结">
                <TextArea
                  rows={2}
                  placeholder="简要描述本次观测的天气、视宁度、透明度等条件..."
                />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24}>
              <Form.Item name="highlights" label="亮点描述">
              <TextArea
                rows={2}
                placeholder="本次观测的亮点，如：首次拍摄到M42的细节、流星爆发等..."
              />
            </Form.Item>
            </Col>
          </Row>

          <Form.Item label="报告正文" required>
            <ReactQuill
              theme="snow"
              value={content}
              onChange={setContent}
              modules={quillModules}
              placeholder="在这里撰写详细的观测报告内容，支持富文本编辑..."
            />
          </Form.Item>

          <Form.Item name="equipmentUsed" label="使用的设备">
            <Select
              mode="tags"
              placeholder="输入使用的设备（可添加多个）"
              tokenSeparators={[',']}
              options={equipment.map((e) => ({
                value: `${e.brand} ${e.model}`,
                label: `${e.brand} ${e.model}`,
              }))}
            />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit" loading={loading} size="large" icon={<SaveOutlined />}>
                保存报告
              </Button>
              <Button size="large" onClick={() => {
                form.resetFields()
                setContent('')
              }}>
                重置
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}

export default ReportCreatePage
