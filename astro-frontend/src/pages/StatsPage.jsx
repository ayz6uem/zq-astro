import React, { useState, useEffect } from 'react'
import {
  Card,
  Row,
  Col,
  Statistic,
  Typography,
  Tag,
  message,
} from 'antd'
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  ResponsiveContainer,
  AreaChart,
  Area,
} from 'recharts'
import {
  TelescopeOutlined,
  FireOutlined,
  StarOutlined,
  ClockCircleOutlined,
} from '@ant-design/icons'
import api from '../services/api'

const { Title } = Typography

const COLORS = ['#0088FE', '#00C49F', '#FFBB28', '#FF8042', '#8884d8', '#82ca9d']

const objectTypeLabels = {
  STAR: '恒星',
  NEBULA: '星云',
  GALAXY: '星系',
  PLANET: '行星',
  MOON: '月球',
  COMET: '彗星',
  ASTEROID: '小行星',
  METEOR_SHOWER: '流星雨',
  DOUBLE_STAR: '双星',
  CLUSTER: '星团',
}

function StatsPage() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadStats()
  }, [])

  const loadStats = async () => {
    setLoading(true)
    try {
      const response = await api.get('/stats/personal')
      setStats(response.data)
    } catch (error) {
      message.error('加载统计数据失败')
    } finally {
      setLoading(false)
    }
  }

  const mockMonthlyData = [
    { month: '1月', sessions: 3, meteors: 15, hours: 8 },
    { month: '2月', sessions: 2, meteors: 8, hours: 6 },
    { month: '3月', sessions: 4, meteors: 12, hours: 12 },
    { month: '4月', sessions: 3, meteors: 20, hours: 10 },
    { month: '5月', sessions: 5, meteors: 30, hours: 15 },
    { month: '6月', sessions: 4, meteors: 18, hours: 12 },
    { month: '7月', sessions: 6, meteors: 25, hours: 18 },
    { month: '8月', sessions: 8, meteors: 45, hours: 24 },
    { month: '9月', sessions: 5, meteors: 22, hours: 14 },
    { month: '10月', sessions: 6, meteors: 35, hours: 16 },
    { month: '11月', sessions: 7, meteors: 60, hours: 20 },
    { month: '12月', sessions: 9, meteors: 80, hours: 28 },
  ]

  const mockTargetDistribution = [
    { name: '星系', value: 35 },
    { name: '星云', value: 25 },
    { name: '星团', value: 15 },
    { name: '行星', value: 12 },
    { name: '彗星', value: 8 },
    { name: '其他', value: 5 },
  ]

  const mockZhrData = [
    { hour: '20:00', zhr: 80, expected: 60 },
    { hour: '21:00', zhr: 95, expected: 70 },
    { hour: '22:00', zhr: 120, expected: 90 },
    { hour: '23:00', zhr: 145, expected: 110 },
    { hour: '00:00', zhr: 160, expected: 130 },
    { hour: '01:00', zhr: 150, expected: 140 },
    { hour: '02:00', zhr: 130, expected: 120 },
    { hour: '03:00', zhr: 100, expected: 90 },
    { hour: '04:00', zhr: 70, expected: 60 },
  ]

  const mockEquipmentStats = [
    { name: 'Celestron 8SE', usage: 45, quality: 85 },
    { name: 'Sky-Watcher EQ6-R', usage: 38, quality: 88 },
    { name: 'ZWO ASI2600MC', usage: 52, quality: 92 },
    { name: 'Canon EOS R5', usage: 25, quality: 78 },
    { name: 'Apochromat 102ED', usage: 30, quality: 82 },
  ]

  const quickStats = [
    {
      title: '年度观测次数',
      value: stats?.personalStats?.annualObservationCount || 0,
      icon: <TelescopeOutlined />,
      color: '#667eea',
    },
    {
      title: '累计观测时长',
      value: `${stats?.personalStats?.totalObservationHours?.toFixed(1) || 0} 小时`,
      icon: <ClockCircleOutlined />,
      color: '#764ba2',
    },
    {
      title: '流星上报总数',
      value: stats?.meteorStats?.showerReportCount ? 
        Object.values(stats.meteorStats.showerReportCount).reduce((a, b) => a + b, 0) : 0,
      icon: <FireOutlined />,
      color: '#f093fb',
      color: '#f5576c',
    },
    {
      title: '拍摄目标种类',
      value: mockTargetDistribution.length,
      icon: <StarOutlined />,
      color: '#4facfe',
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
        )}
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col xs={24} lg={12}>
          <Card title="年度观测趋势" className="chart-container">
            <ResponsiveContainer width="100%" height={300}>
              <AreaChart data={mockMonthlyData}>
                <defs>
                  <linearGradient id="colorSessions" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#667eea" stopOpacity={0.8}/>
                    <stop offset="95%" stopColor="#667eea" stopOpacity={0}/>
                  </linearGradient>
                  <linearGradient id="colorHours" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#764ba2" stopOpacity={0.8}/>
                    <stop offset="95%" stopColor="#764ba2" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis yAxisId="left" />
                <YAxis yAxisId="right" orientation="right" />
                <Tooltip />
                <Legend />
                <Area type="monotone" dataKey="sessions" stroke="#667eea" fillOpacity={1} fill="url(#colorSessions)" yAxisId="left" name="观测次数" />
                <Area type="monotone" dataKey="hours" stroke="#764ba2" fillOpacity={1} fill="url(#colorHours)" yAxisId="right" name="观测时长(小时)" />
              </AreaChart>
            </ResponsiveContainer>
          </Card>
        </Col>

        <Col xs={24} lg={12}>
          <Card title="拍摄目标分布" className="chart-container">
            <ResponsiveContainer width="100%" height={300}>
              <PieChart>
                <Pie
                  data={mockTargetDistribution}
                  cx="50%"
                  cy="50%"
                  labelLine={false}
                  label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                  outerRadius={100}
                  fill="#8884d8"
                  dataKey="value"
                >
                  {mockTargetDistribution.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col xs={24} lg={12}>
          <Card title="流星监测统计 - ZHR 拟合曲线" className="chart-container">
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={mockZhrData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="hour" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="zhr" stroke="#e94560" strokeWidth={3} dot={{ r: 5 }} name="实际观测 ZHR" />
                <Line type="monotone" dataKey="expected" stroke="#8884d8" strokeDasharray="5 5" name="预期 ZHR" />
              </LineChart>
            </ResponsiveContainer>
          </Card>
        </Col>

        <Col xs={24} lg={12}>
          <Card title="设备使用统计" className="chart-container">
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={mockEquipmentStats} layout="vertical">
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis type="number" />
                <YAxis dataKey="name" type="category" width={150} />
                <Tooltip />
                <Legend />
                <Bar dataKey="usage" fill="#667eea" name="使用次数" />
                <Bar dataKey="quality" fill="#764ba2" name="平均质量评分" />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>

      {stats?.meteorStats?.showerReportCount && Object.keys(stats.meteorStats.showerReportCount).length > 0 && (
        <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
          <Col xs={24}>
            <Card title="各流星雨报告数量统计" className="page-card">
              <div style={{ display: 'flex', gap: 24, flexWrap: 'wrap' }}>
                {Object.entries(stats.meteorStats.showerReportCount).map(([shower, count]) => {
                  const showerName = {
                    PERSEIDS: '英仙座',
                    LEONIDS: '狮子座',
                    GEMINIDS: '双子座',
                    QUADRANTIDS: '象限仪座',
                    ETA_AQUARIIDS: '宝瓶座η',
                    SPORADIC: '偶发流星',
                    OTHER: '其他',
                  }
                  return (
                    <div key={shower} style={{ textAlign: 'center', padding: 24, background: '#f5f5f5', borderRadius: 8, minWidth: 150 }}>
                      <div style={{ fontSize: 32, fontWeight: 'bold', color: '#667eea' }}>
                        {count}
                      </div>
                      <div style={{ marginTop: 8, color: '#666' }}>
                        {showerName[shower] || shower}
                      </div>
                    </div>
                  )
                })}
              </div>
            </Card>
          </Col>
        </Row>
      )}
    </div>
  )
}

export default StatsPage
