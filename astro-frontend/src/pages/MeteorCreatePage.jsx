import React, { useState } from 'react'
import {
  Card,
  Form,
  DatePicker,
  TimePicker,
  Select,
  InputNumber,
  Button,
  message,
  Row,
  Col,
  Space,
  Tag,
  Divider,
  Upload,
  Switch,
  Input,
  Alert,
} from 'antd'
import { PlusOutlined, MinusCircleOutlined, UploadOutlined, EnvironmentOutlined } from '@ant-design/icons'
import api from '../services/api'

const { TextArea } = Input

const showerOptions = [
  { value: 'PERSEIDS', label: '英仙座流星雨 (8月)' },
  { value: 'LEONIDS', label: '狮子座流星雨 (11月)' },
  { value: 'GEMINIDS', label: '双子座流星雨 (12月)' },
  { value: 'QUADRANTIDS', label: '象限仪座流星雨 (1月)' },
  { value: 'ETA_AQUARIIDS', label: '宝瓶座η流星雨 (5月)' },
  { value: 'SPORADIC', label: '偶发流星' },
  { value: 'OTHER', label: '其他' },
]

const colorOptions = [
  { value: 'WHITE', label: '白色' },
  { value: 'YELLOW', label: '黄色' },
  { value: 'GREEN', label: '绿色' },
  { value: 'BLUE', label: '蓝色' },
  { value: 'RED', label: '红色' },
  { value: 'ORANGE', label: '橙色' },
  { value: 'MULTI', label: '多彩' },
]

const weatherOptions = [
  { value: 'CLEAR', label: '晴朗' },
  { value: 'PARTLY_CLOUDY', label: '多云' },
  { value: 'HAZY', label: '有霾' },
]

function MeteorCreatePage() {
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)
  const [location, setLocation] = useState(null)
  const [isBatch, setIsBatch] = useState(false)

  const getCurrentLocation = () => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          const { latitude, longitude, altitude } = position.coords
          setLocation({
            latitude,
            longitude,
            altitude: altitude || 0,
          })
          message.success('GPS定位成功')
        },
        (error) => {
          message.warning('无法获取GPS位置，请手动输入')
        }
      )
    } else {
      message.warning('您的浏览器不支持GPS定位')
    }
  }

  const onFinish = async (values) => {
    setLoading(true)
    try {
      const reportData = {
        ...values,
        startTime: values.startTime?.format('YYYY-MM-DD HH:mm:ss'),
        endTime: values.endTime?.format('YYYY-MM-DD HH:mm:ss'),
        location: location || values.locationJson ? JSON.parse(values.locationJson || '{}') : undefined,
        persistentTrain: values.persistentTrain ? 'YES' : 'NO',
      }

      const response = await api.post('/meteors', reportData)
      message.success('流星报告上报成功')
      form.resetFields()
      setLocation(null)
    } catch (error) {
      message.error(error.response?.data?.message || '上报失败')
    } finally {
      setLoading(false)
    }
  }

  const onBatchFinish = async (values) => {
    setLoading(true)
    try {
      const batchData = values.meteors?.map((m) => ({
        ...m,
        startTime: m.startTime?.format('YYYY-MM-DD HH:mm:ss'),
        persistentTrain: m.persistentTrain ? 'YES' : 'NO',
      })) || []

      const response = await api.post('/meteors/batch', batchData)
      message.success(`成功上报 ${batchData.length} 条流星记录`)
      form.resetFields()
    } catch (error) {
      message.error(error.response?.data?.message || '批量上报失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <Card
        title="快速上报流星观测"
        className="page-card"
        extra={
          <Space>
            <span style={{ marginRight: 8 }}>批量上报:</span>
            <Switch checked={isBatch} onChange={setIsBatch} />
          </Space>
        }
      >
        {!isBatch ? (
          <Form
            form={form}
            name="meteor-create"
            onFinish={onFinish}
            layout="vertical"
            initialValues={{
              count: 1,
              weatherCondition: 'CLEAR',
            }}
          >
            <Alert
              message="ZHR 计算说明"
              description="ZHR = (count / 观测时长) × (1 / sin(h)) × r^(6.5-limitmag)，其中 h 为辐射点高度角。系统将自动计算并校正。"
              type="info"
              showIcon
              style={{ marginBottom: 24 }}
            />

            <Card title="基本信息" className="form-card" size="small">
              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item
                    name="meteorShower"
                    label="流星雨名称"
                    rules={[{ required: true, message: '请选择流星雨' }]}
                  >
                    <Select options={showerOptions} placeholder="选择流星雨" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item
                    name="count"
                    label="观测数量 (颗)"
                    rules={[{ required: true, message: '请输入观测数量' }]}
                  >
                    <InputNumber min={1} style={{ width: '100%' }} />
                  </Form.Item>
                </Col>
              </Row>
            </Card>

            <Card title="观测时间" className="form-card" size="small">
              <Row gutter={16}>
                <Col xs={24} sm={8}>
                  <Form.Item
                    name="startTime"
                    label="开始时间"
                    rules={[{ required: true, message: '请选择开始时间' }]}
                  >
                    <DatePicker showTime style={{ width: '100%' }} />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={8}>
                  <Form.Item
                    name="endTime"
                    label="结束时间"
                    rules={[{ required: true, message: '请选择结束时间' }]}
                  >
                    <DatePicker showTime style={{ width: '100%' }} />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={8}>
                  <Form.Item name="durationSeconds" label="单颗持续时间 (秒)">
                    <InputNumber min={0} step={0.1} style={{ width: '100%' }} placeholder="如: 1.5" />
                  </Form.Item>
                </Col>
              </Row>
            </Card>

            <Card title="观测地点" className="form-card" size="small">
              <Row gutter={16}>
                <Col xs={24}>
                  <Button
                    type="dashed"
                    icon={<EnvironmentOutlined />}
                    onClick={getCurrentLocation}
                    block
                    style={{ marginBottom: 16 }}
                  >
                    使用 GPS 定位
                  </Button>
                  {location && (
                    <Tag color="green" style={{ fontSize: 14, padding: '4px 12px' }}>
                      纬度: {location.latitude.toFixed(6)}, 经度: {location.longitude.toFixed(6)}
                    </Tag>
                  )}
                </Col>
              </Row>
              <Row gutter={16} style={{ marginTop: 16 }}>
                <Col xs={24}>
                  <Form.Item name="locationJson" label="手动输入位置 (JSON格式)">
                    <TextArea
                      rows={2}
                      placeholder='{"latitude": 30.0, "longitude": 120.0, "altitude": 10}'
                    />
                  </Form.Item>
                </Col>
              </Row>
            </Card>

            <Card title="流星特征" className="form-card" size="small">
              <Row gutter={16}>
                <Col xs={24} sm={6}>
                  <Form.Item name="estimatedMagnitude" label="估计亮度 (星等)">
                    <InputNumber step={0.5} style={{ width: '100%' }} placeholder="如: -2" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={6}>
                  <Form.Item name="color" label="颜色">
                    <Select options={colorOptions} placeholder="选择颜色" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={6}>
                  <Form.Item name="persistentTrain" valuePropName="checked" label="持续尾迹">
                    <Switch checkedChildren="是" unCheckedChildren="否" />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={6}>
                  <Form.Item name="weatherCondition" label="天气状况">
                    <Select options={weatherOptions} />
                  </Form.Item>
                </Col>
              </Row>
            </Card>

            <Form.Item name="notes" label="备注">
              <TextArea rows={3} placeholder="记录这次流星观测的任何特殊情况..." />
            </Form.Item>

            <Form.Item>
              <Space>
                <Button type="primary" htmlType="submit" loading={loading} size="large">
                  提交上报
                </Button>
                <Button size="large" onClick={() => form.resetFields()}>
                  重置
                </Button>
              </Space>
            </Form.Item>
          </Form>
        ) : (
          <Form
            form={form}
            name="meteor-batch"
            onFinish={onBatchFinish}
            layout="vertical"
            initialValues={{
              meteors: [{}],
            }}
          >
            <Alert
              message="批量上报模式"
              description="同一观测时段内快速记录多颗流星。可以为每颗流星单独填写详细信息。"
              type="warning"
              showIcon
              style={{ marginBottom: 24 }}
            />

            <Form.List name="meteors">
              {(fields, { add, remove }) => (
                <>
                  {fields.map(({ key, name, ...restField }, index) => (
                    <Card
                      key={key}
                      title={`流星 ${index + 1}`}
                      className="form-card"
                      size="small"
                      extra={
                        fields.length > 1 ? (
                          <MinusCircleOutlined onClick={() => remove(name)} style={{ color: '#ff4d4f' }} />
                        ) : null
                      }
                    >
                      <Row gutter={16}>
                        <Col xs={24} sm={6}>
                          <Form.Item
                            {...restField}
                            name={[name, 'meteorShower']}
                            label="流星雨"
                            rules={[{ required: true, message: '请选择' }]}
                          >
                            <Select options={showerOptions} placeholder="选择" style={{ width: '100%' }} />
                          </Form.Item>
                        </Col>
                        <Col xs={24} sm={6}>
                          <Form.Item
                            {...restField}
                            name={[name, 'startTime']}
                            label="观测时间"
                          >
                            <DatePicker showTime style={{ width: '100%' }} />
                          </Form.Item>
                        </Col>
                        <Col xs={24} sm={6}>
                          <Form.Item
                            {...restField}
                            name={[name, 'estimatedMagnitude']}
                            label="亮度 (星等)"
                          >
                            <InputNumber step={0.5} style={{ width: '100%' }} placeholder="如: -1" />
                          </Form.Item>
                        </Col>
                        <Col xs={24} sm={6}>
                          <Form.Item
                            {...restField}
                            name={[name, 'color']}
                            label="颜色"
                          >
                            <Select options={colorOptions} placeholder="选择" style={{ width: '100%' }} />
                          </Form.Item>
                        </Col>
                      </Row>
                      <Row gutter={16}>
                        <Col xs={24} sm={8}>
                          <Form.Item
                            {...restField}
                            name={[name, 'persistentTrain']}
                            valuePropName="checked"
                            label="持续尾迹"
                          >
                            <Switch checkedChildren="是" unCheckedChildren="否" />
                          </Form.Item>
                        </Col>
                        <Col xs={24} sm={8}>
                          <Form.Item
                            {...restField}
                            name={[name, 'durationSeconds']}
                            label="持续时间 (秒)"
                          >
                            <InputNumber min={0} step={0.1} style={{ width: '100%' }} />
                          </Form.Item>
                        </Col>
                        <Col xs={24} sm={8}>
                          <Form.Item
                            {...restField}
                            name={[name, 'count']}
                            label="数量 (同特征)"
                          >
                            <InputNumber min={1} style={{ width: '100%' }} />
                          </Form.Item>
                        </Col>
                      </Row>
                    </Card>
                  ))}
                  <Form.Item>
                    <Button type="dashed" onClick={() => add()} block icon={<PlusOutlined />}>
                      添加流星记录
                    </Button>
                  </Form.Item>
                </>
              )}
            </Form.List>

            <Form.Item>
              <Space>
                <Button type="primary" htmlType="submit" loading={loading} size="large">
                  批量提交
                </Button>
                <Button size="large" onClick={() => form.resetFields()}>
                  重置
                </Button>
              </Space>
            </Form.Item>
          </Form>
        )}
      </Card>
    </div>
  )
}

export default MeteorCreatePage
