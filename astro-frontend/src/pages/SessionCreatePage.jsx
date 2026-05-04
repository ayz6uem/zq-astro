import React, { useState } from 'react'
import {
  Card,
  Form,
  Input,
  DatePicker,
  TimePicker,
  Select,
  InputNumber,
  Button,
  message,
  Row,
  Col,
  Divider,
  Space,
  Tag,
  AutoComplete,
  Upload,
} from 'antd'
import { PlusOutlined, MinusCircleOutlined, UploadOutlined } from '@ant-design/icons'
import dayjs from 'dayjs'
import api from '../services/api'

const { TextArea } = Input

const weatherOptions = [
  { value: 'CLEAR', label: '晴朗' },
  { value: 'PARTLY_CLOUDY', label: '多云' },
  { value: 'HAZY', label: '有霾' },
]

const objectTypeOptions = [
  { value: 'STAR', label: '恒星' },
  { value: 'NEBULA', label: '星云' },
  { value: 'GALAXY', label: '星系' },
  { value: 'PLANET', label: '行星' },
  { value: 'MOON', label: '月球' },
  { value: 'COMET', label: '彗星' },
  { value: 'ASTEROID', label: '小行星' },
  { value: 'METEOR_SHOWER', label: '流星雨' },
  { value: 'DOUBLE_STAR', label: '双星' },
  { value: 'CLUSTER', label: '星团' },
]

const qualityOptions = [
  { value: 'EXCELLENT', label: '极佳' },
  { value: 'GOOD', label: '良好' },
  { value: 'FAIR', label: '一般' },
  { value: 'POOR', label: '较差' },
]

function SessionCreatePage() {
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)
  const [celestialSuggestions, setCelestialSuggestions] = useState([])
  const [observatories, setObservatories] = useState([])

  const handleCelestialSearch = async (q) => {
    if (!q || q.length < 2) return
    try {
      const response = await api.get('/objects/search', { params: { q } })
      const data = response.data || []
      const suggestions = data.map((item) => ({
        value: item.objectName,
        label: `${item.objectName} (${item.catalogId || item.constellation || ''})`,
        data: item,
      }))
      setCelestialSuggestions(suggestions)
    } catch (error) {
      console.error('搜索天体失败:', error)
    }
  }

  const onCelestialSelect = (value, option) => {
    if (option.data) {
      const { objectName, objectType, catalogId, constellation, rightAscension, declination, magnitude } = option.data
      form.setFieldsValue({
        objectName,
        objectType,
        catalogId,
        constellation,
        rightAscension,
        declination,
        magnitude,
      })
    }
  }

  const onFinish = async (values) => {
    setLoading(true)
    try {
      const sessionData = {
        ...values,
        date: values.date?.format('YYYY-MM-DD'),
        startTime: values.startTime?.format('HH:mm:ss'),
        endTime: values.endTime?.format('HH:mm:ss'),
        targets: values.targets?.map((target) => ({
          ...target,
          exposureSettings: target.exposureSettings ? {
            exposureSeconds: target.exposureSeconds,
            iso: target.iso,
            fStop: target.fStop,
            filter: target.filter,
          } : undefined,
        })),
      }
      delete sessionData.targets

      const response = await api.post('/sessions', sessionData)
      const sessionId = response.data?.id

      if (sessionId && values.targets?.length > 0) {
        for (const target of values.targets) {
          const targetData = {
            objectName: target.objectName,
            objectType: target.objectType,
            catalogId: target.catalogId,
            constellation: target.constellation,
            rightAscension: target.rightAscension,
            declination: target.declination,
            magnitude: target.magnitude,
            totalExposureTime: target.totalExposureTime,
            frames: target.frames,
            quality: target.quality,
            notes: target.notes,
            exposureSettings: {
              exposureSeconds: target.exposureSeconds,
              iso: target.iso,
              fStop: target.fStop,
              filter: target.filter,
            },
          }
          await api.post(`/sessions/${sessionId}/targets`, targetData)
        }
      }

      message.success('观测会话创建成功')
      form.resetFields()
    } catch (error) {
      message.error(error.response?.data?.message || '创建失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <Card title="新建观测会话" className="page-card">
        <Form
          form={form}
          name="session-create"
          onFinish={onFinish}
          layout="vertical"
          initialValues={{
            seeing: 3,
            transparency: 3,
          }}
        >
          <Card title="基本信息" className="form-card" size="small">
            <Row gutter={16}>
              <Col xs={24} sm={8}>
                <Form.Item
                  name="date"
                  label="观测日期"
                  rules={[{ required: true, message: '请选择观测日期' }]}
                >
                  <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                </Form.Item>
              </Col>
              <Col xs={24} sm={8}>
                <Form.Item
                  name="startTime"
                  label="开始时间"
                  rules={[{ required: true, message: '请选择开始时间' }]}
                >
                  <TimePicker style={{ width: '100%' }} format="HH:mm" />
                </Form.Item>
              </Col>
              <Col xs={24} sm={8}>
                <Form.Item
                  name="endTime"
                  label="结束时间"
                  rules={[{ required: true, message: '请选择结束时间' }]}
                >
                  <TimePicker style={{ width: '100%' }} format="HH:mm" />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Card title="观测条件" className="form-card" size="small">
            <Row gutter={16}>
              <Col xs={24} sm={6}>
                <Form.Item name="weatherCondition" label="天气状况">
                  <Select options={weatherOptions} placeholder="选择天气" />
                </Form.Item>
              </Col>
              <Col xs={24} sm={6}>
                <Form.Item name="seeing" label="视宁度 (1-5)">
                  <InputNumber min={1} max={5} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col xs={24} sm={6}>
                <Form.Item name="transparency" label="透明度 (1-5)">
                  <InputNumber min={1} max={5} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col xs={24} sm={6}>
                <Form.Item name="temperature" label="温度 (°C)">
                  <InputNumber style={{ width: '100%' }} placeholder="如: 15" />
                </Form.Item>
              </Col>
            </Row>
            <Row gutter={16}>
              <Col xs={24} sm={8}>
                <Form.Item name="humidity" label="湿度 (%)">
                  <InputNumber min={0} max={100} style={{ width: '100%' }} placeholder="如: 60" />
                </Form.Item>
              </Col>
              <Col xs={24} sm={8}>
                <Form.Item name="windSpeed" label="风速 (km/h)">
                  <InputNumber min={0} style={{ width: '100%' }} placeholder="如: 5" />
                </Form.Item>
              </Col>
              <Col xs={24} sm={8}>
                <Form.Item name="moonPhase" label="月相 (%)">
                  <InputNumber min={0} max={100} style={{ width: '100%' }} placeholder="如: 50" />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Divider>观测目标</Divider>

          <Form.List name="targets">
            {(fields, { add, remove }) => (
              <>
                {fields.map(({ key, name, ...restField }, index) => (
                  <Card
                    key={key}
                    title={`目标 ${index + 1}`}
                    className="form-card target-card"
                    size="small"
                    extra={
                      fields.length > 1 ? (
                        <MinusCircleOutlined onClick={() => remove(name)} style={{ color: '#ff4d4f' }} />
                      ) : null
                    }
                  >
                    <Row gutter={16}>
                      <Col xs={24} sm={12}>
                        <Form.Item
                          {...restField}
                          name={[name, 'objectName']}
                          label="天体名称"
                          rules={[{ required: true, message: '请输入天体名称' }]}
                        >
                          <AutoComplete
                            options={celestialSuggestions}
                            onSearch={handleCelestialSearch}
                            onSelect={onCelestialSelect}
                            placeholder="搜索天体 (如 M31, NGC 7000)"
                            style={{ width: '100%' }}
                          />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={12}>
                        <Form.Item
                          {...restField}
                          name={[name, 'objectType']}
                          label="天体类型"
                          rules={[{ required: true, message: '请选择天体类型' }]}
                        >
                          <Select options={objectTypeOptions} placeholder="选择类型" />
                        </Form.Item>
                      </Col>
                    </Row>
                    <Row gutter={16}>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'catalogId']} label="星表编号">
                          <Input placeholder="如: M31, NGC 7000" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'constellation']} label="星座">
                          <Input placeholder="如: Andromeda" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'rightAscension']} label="赤经 (J2000)">
                          <Input placeholder="如: 00h42m44s" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'declination']} label="赤纬 (J2000)">
                          <Input placeholder="如: +41°16'09\"" />
                        </Form.Item>
                      </Col>
                    </Row>
                    <Row gutter={16}>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'magnitude']} label="星等">
                          <InputNumber step={0.1} style={{ width: '100%' }} placeholder="如: 3.4" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'totalExposureTime']} label="总曝光时长 (秒)">
                          <InputNumber min={0} style={{ width: '100%' }} placeholder="如: 1800" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'frames']} label="拍摄帧数">
                          <InputNumber min={1} style={{ width: '100%' }} placeholder="如: 30" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'quality']} label="拍摄质量">
                          <Select options={qualityOptions} placeholder="选择质量" />
                        </Form.Item>
                      </Col>
                    </Row>
                    <Divider dashed>曝光参数</Divider>
                    <Row gutter={16}>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'exposureSeconds']} label="单张曝光 (秒)">
                          <InputNumber min={0} style={{ width: '100%' }} placeholder="如: 60" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'iso']} label="ISO">
                          <InputNumber min={100} style={{ width: '100%' }} placeholder="如: 1600" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'fStop']} label="光圈 f/">
                          <InputNumber min={0} step={0.1} style={{ width: '100%' }} placeholder="如: 2.8" />
                        </Form.Item>
                      </Col>
                      <Col xs={24} sm={6}>
                        <Form.Item {...restField} name={[name, 'filter']} label="滤镜">
                          <Input placeholder="如: LRGB, Ha" />
                        </Form.Item>
                      </Col>
                    </Row>
                    <Form.Item {...restField} name={[name, 'notes']} label="备注">
                      <TextArea rows={2} placeholder="记录观测过程中的任何特殊情况..." />
                    </Form.Item>
                  </Card>
                ))}
                <Form.Item>
                  <Button type="dashed" onClick={() => add()} block icon={<PlusOutlined />}>
                    添加观测目标
                  </Button>
                </Form.Item>
              </>
            )}
          </Form.List>

          <Form.Item name="notes" label="会话备注">
            <TextArea rows={3} placeholder="记录本次观测会话的整体备注..." />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit" loading={loading} size="large">
                保存观测会话
              </Button>
              <Button size="large" onClick={() => form.resetFields()}>
                重置
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}

export default SessionCreatePage
