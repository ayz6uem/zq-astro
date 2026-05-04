import React, { useState, useEffect } from 'react'
import {
  Card,
  List,
  Tag,
  Calendar,
  Modal,
  Descriptions,
  Row,
  Col,
  Typography,
  Badge,
} from 'antd'
import { CalendarOutlined, ClockCircleOutlined, EnvironmentOutlined, ToolOutlined } from '@ant-design/icons'
import dayjs from 'dayjs'
import api from '../services/api'

const { Title, Text, Paragraph } = Typography

const eventTypeLabels = {
  ECLIPSE: '日食/月食',
  COMET_APPARITION: '彗星出现',
  METEOR_SHOWER: '流星雨',
  PLANETARY_ALIGNMENT: '行星连珠',
  LUNAR_OCCULTATION: '月掩星',
  NOVA: '新星',
}

const eventTypeColors = {
  ECLIPSE: 'gold',
  COMET_APPARITION: 'cyan',
  METEOR_SHOWER: 'orange',
  PLANETARY_ALIGNMENT: 'purple',
  LUNAR_OCCULTATION: 'blue',
  NOVA: 'magenta',
}

const statusLabels = {
  UPCOMING: '即将到来',
  ONGOING: '进行中',
  COMPLETED: '已完成',
}

const statusColors = {
  UPCOMING: 'success',
  ONGOING: 'processing',
  COMPLETED: 'default',
}

function EventPage() {
  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)
  const [detailModal, setDetailModal] = useState({ visible: false, event: null })
  const [selectedDate, setSelectedDate] = useState(dayjs())

  useEffect(() => {
    loadEvents()
  }, [])

  const loadEvents = async () => {
    setLoading(true)
    try {
      const response = await api.get('/celestial-events', {
        params: {
          page: 1,
          size: 100,
        },
      })
      const data = response.data || {}
      setEvents(data.records || [])
    } catch (error) {
      console.error('加载天文事件失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const showDetail = (event) => {
    setDetailModal({ visible: true, event })
  }

  const dateCellRender = (value) => {
    const dayEvents = events.filter((event) => {
      const eventStart = dayjs(event.startTime)
      const eventEnd = dayjs(event.endTime)
      return value.isBetween(eventStart, eventEnd, 'day', '[]')
    })

    return (
      <ul className="events">
        {dayEvents.map((event) => (
          <li key={event.id} style={{ cursor: 'pointer' }} onClick={() => showDetail(event)}>
            <Tag color={eventTypeColors[event.type] || 'default'}>
              {event.name}
            </Tag>
          </li>
        ))}
      </ul>
    )
  }

  const onPanelChange = (value) => {
    setSelectedDate(value)
  }

  return (
    <div>
      <Row gutter={[16, 16]}>
        <Col xs={24} lg={16}>
          <Card title="天文事件列表" className="page-card" loading={loading}>
            <List
              dataSource={events}
              renderItem={(item) => (
                <List.Item
                  className={`event-card ${item.type === 'METEOR_SHOWER' ? 'meteor-shower' : item.type === 'ECLIPSE' ? 'eclipse' : ''}`}
                  style={{ cursor: 'pointer' }}
                  onClick={() => showDetail(item)}
                >
                  <List.Item.Meta
                    title={
                      <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                        <Tag color={eventTypeColors[item.type] || 'default'}>
                          {eventTypeLabels[item.type] || item.type}
                        </Tag>
                        <Text strong>{item.name}</Text>
                        <Badge
                          status={statusColors[item.status] || 'default'}
                          text={statusLabels[item.status] || item.status}
                        />
                      </div>
                    }
                    description={
                      <div style={{ marginTop: 8 }}>
                        <div style={{ display: 'flex', gap: 24, color: '#666' }}>
                          <span>
                            <ClockCircleOutlined style={{ marginRight: 4 }} />
                            {dayjs(item.startTime).format('YYYY-MM-DD HH:mm')} - {dayjs(item.endTime).format('YYYY-MM-DD HH:mm')}
                          </span>
                          {item.visibility && (
                            <span>
                              <EnvironmentOutlined style={{ marginRight: 4 }} />
                              {item.visibility}
                            </span>
                          )}
                        </div>
                        <Paragraph style={{ marginTop: 8, marginBottom: 0, color: '#888' }} ellipsis={{ rows: 2 }}>
                          {item.description}
                        </Paragraph>
                      </div>
                    }
                  />
                </List.Item>
              )}
            />
          </Card>
        </Col>
        <Col xs={24} lg={8}>
          <Card title="流星雨日历" className="page-card">
            <Calendar
              cellRender={dateCellRender}
              onPanelChange={onPanelChange}
              fullscreen={false}
            />
          </Card>

          <Card title="年度主要流星雨" className="page-card" style={{ marginTop: 16 }}>
            <List
              size="small"
              dataSource={[
                { name: '象限仪座流星雨', date: '1月4日', zhr: 120, radiant: '牧夫座' },
                { name: '宝瓶座η流星雨', date: '5月6日', zhr: 50, radiant: '宝瓶座' },
                { name: '英仙座流星雨', date: '8月13日', zhr: 100, radiant: '英仙座' },
                { name: '狮子座流星雨', date: '11月17日', zhr: 20, radiant: '狮子座' },
                { name: '双子座流星雨', date: '12月14日', zhr: 150, radiant: '双子座' },
              ]}
              renderItem={(item) => (
                <List.Item>
                  <List.Item.Meta
                    title={
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <Text strong>{item.name}</Text>
                        <Tag color="orange">ZHR: {item.zhr}</Tag>
                      </div>
                    }
                    description={
                      <div style={{ display: 'flex', gap: 16, color: '#666' }}>
                        <span>极大期: {item.date}</span>
                        <span>辐射点: {item.radiant}</span>
                      </div>
                    }
                  />
                </List.Item>
              )}
            />
          </Card>
        </Col>
      </Row>

      <Modal
        title="天文事件详情"
        open={detailModal.visible}
        onCancel={() => setDetailModal({ visible: false, event: null })}
        footer={null}
        width={700}
      >
        {detailModal.event && (
          <div>
            <div style={{ marginBottom: 24 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 16 }}>
                <Tag color={eventTypeColors[detailModal.event.type] || 'default'}>
                  {eventTypeLabels[detailModal.event.type] || detailModal.event.type}
                </Tag>
                <Title level={3} style={{ margin: 0 }}>
                  {detailModal.event.name}
                </Title>
                <Badge
                  status={statusColors[detailModal.event.status] || 'default'}
                  text={statusLabels[detailModal.event.status] || detailModal.event.status}
                />
              </div>
            </div>

            <Descriptions bordered column={1}>
              <Descriptions.Item
                label={
                  <span>
                    <ClockCircleOutlined style={{ marginRight: 8 }} />
                    时间
                  </span>
                }
              >
                {dayjs(detailModal.event.startTime).format('YYYY-MM-DD HH:mm')} - {dayjs(detailModal.event.endTime).format('YYYY-MM-DD HH:mm')}
              </Descriptions.Item>
              {detailModal.event.visibility && (
                <Descriptions.Item
                  label={
                    <span>
                      <EnvironmentOutlined style={{ marginRight: 8 }} />
                      可见地区
                    </span>
                  }
                >
                  {detailModal.event.visibility}
                </Descriptions.Item>
              )}
              {detailModal.event.recommendedEquipment && (
                <Descriptions.Item
                  label={
                    <span>
                      <ToolOutlined style={{ marginRight: 8 }} />
                      推荐设备
                    </span>
                  }
                >
                  {detailModal.event.recommendedEquipment}
                </Descriptions.Item>
              )}
            </Descriptions>

            {detailModal.event.description && (
              <div style={{ marginTop: 24 }}>
                <Title level={4}>观测指南</Title>
                <div
                  dangerouslySetInnerHTML={{ __html: detailModal.event.description }}
                  style={{
                    lineHeight: 1.8,
                    color: '#333',
                  }}
                />
              </div>
            )}
          </div>
        )}
      </Modal>
    </div>
  )
}

export default EventPage
