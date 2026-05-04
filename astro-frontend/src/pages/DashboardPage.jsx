import React, { useState, useEffect } from 'react'
import { Row, Col, Card, Statistic, List, Tag, Calendar } from 'antd'
import {
  TelescopeOutlined,
  FireOutlined,
  FileTextOutlined,
  StarOutlined,
} from '@ant-design/icons'
import api from '../services/api'

function DashboardPage() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadStats()
  }, [])

  const loadStats = async () => {
    try {
      const response = await api.get('/stats/personal')
      setStats(response.data)
    } catch (error) {
      console.error('加载统计数据失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const getListData = (value) => {
    let listData = []
    if (value.day() === 15) {
      listData = [
        { type: 'warning', content: '双子座流星雨极大期' },
      ]
    }
    return listData
  }

  const dateCellRender = (value) => {
    const listData = getListData(value)
    return (
      <ul className="events">
        {listData.map((item) => (
          <li key={item.content}>
            <Tag color={item.type === 'warning' ? 'orange' : 'blue'}>
              {item.content}
            </Tag>
          </li>
        ))}
      </ul>
    )
  }

  const quickStats = [
    {
      title: '年度观测次数',
      value: stats?.personalStats?.annualObservationCount || 0,
      icon: <TelescopeOutlined />,
      color: '#1890ff',
    },
    {
      title: '累计观测时长',
      value: `${stats?.personalStats?.totalObservationHours?.toFixed(1) || 0} 小时`,
      icon: <StarOutlined />,
      color: '#52c41a',
    },
    {
      title: '流星上报次数',
      value: stats?.meteorStats?.showerReportCount ? 
        Object.values(stats.meteorStats.showerReportCount).reduce((a, b) => a + b, 0) : 0,
      icon: <FireOutlined />,
      color: '#fa8c16',
    },
    {
      title: '观测报告',
      value: 0,
      icon: <FileTextOutlined />,
      color: '#722ed1',
    },
  ]

  return (
    <div>
      <Row gutter={[16, 16]}>
        {quickStats.map((stat, index) => (
          <Col xs={24} sm={12} lg={6} key={index}>
            <Card bordered={false} className="stats-card">
              <Statistic
                title={stat.title}
                value={stat.value}
                valueStyle={{ color: 'white', fontSize: 28 }}
              />
              <div style={{ marginTop: 12, fontSize: 32, opacity: 0.8 }}>
                {stat.icon}
              </div>
            </Card>
          </Col>
        ))}
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col xs={24} lg={12}>
          <Card title="观测日历" className="page-card">
            <Calendar cellRender={dateCellRender} fullscreen={false} />
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="即将到来的天文事件" className="page-card">
            <List
              dataSource={[
                {
                  title: '双子座流星雨极大期',
                  time: '2026-12-14 02:00',
                  type: 'meteor-shower',
                },
                {
                  title: '象限仪座流星雨极大期',
                  time: '2027-01-04 04:00',
                  type: 'meteor-shower',
                },
                {
                  title: '日偏食',
                  time: '2027-02-06',
                  type: 'eclipse',
                },
              ]}
              renderItem={(item) => (
                <List.Item className={`event-card ${item.type}`}>
                  <List.Item.Meta
                    title={item.title}
                    description={item.time}
                  />
                  <Tag color={item.type === 'meteor-shower' ? 'orange' : item.type === 'eclipse' ? 'gold' : 'blue'}>
                    {item.type === 'meteor-shower' ? '流星雨' : item.type === 'eclipse' ? '日食' : '其他'}
                  </Tag>
                </List.Item>
              )}
            />
          </Card>
        </Col>
      </Row>
    </div>
  )
}

export default DashboardPage
