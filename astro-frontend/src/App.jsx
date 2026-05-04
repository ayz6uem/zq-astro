import React, { useState, useEffect } from 'react'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { Layout, Menu, Button, Dropdown, Avatar, theme } from 'antd'
import {
  UserOutlined,
  TelescopeOutlined,
  CalendarOutlined,
  StarOutlined,
  FireOutlined,
  FileTextOutlined,
  BarChartOutlined,
  LogoutOutlined,
} from '@ant-design/icons'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import DashboardPage from './pages/DashboardPage'
import SessionPage from './pages/SessionPage'
import SessionCreatePage from './pages/SessionCreatePage'
import MeteorPage from './pages/MeteorPage'
import MeteorCreatePage from './pages/MeteorCreatePage'
import EventPage from './pages/EventPage'
import ReportPage from './pages/ReportPage'
import ReportCreatePage from './pages/ReportCreatePage'
import StatsPage from './pages/StatsPage'
import { authService } from './services/auth'

const { Header, Sider, Content } = Layout

const ProtectedRoute = ({ children }) => {
  if (!authService.isAuthenticated()) {
    return <Navigate to="/login" replace />
  }
  return children
}

const PublicRoute = ({ children }) => {
  if (authService.isAuthenticated()) {
    return <Navigate to="/dashboard" replace />
  }
  return children
}

function App() {
  const [collapsed, setCollapsed] = useState(false)
  const [user, setUser] = useState(null)
  const [selectedKey, setSelectedKey] = useState('dashboard')

  useEffect(() => {
    const currentUser = authService.getCurrentUser()
    setUser(currentUser)
  }, [])

  const handleLogout = () => {
    authService.logout()
    setUser(null)
    window.location.href = '/login'
  }

  const userMenuItems = [
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ]

  const menuItems = [
    {
      key: 'dashboard',
      icon: <BarChartOutlined />,
      label: '数据概览',
      path: '/dashboard',
    },
    {
      key: 'session',
      icon: <TelescopeOutlined />,
      label: '观测记录',
      children: [
        {
          key: 'session-list',
          label: '会话列表',
          path: '/sessions',
        },
        {
          key: 'session-create',
          label: '新建观测',
          path: '/sessions/create',
        },
      ],
    },
    {
      key: 'meteor',
      icon: <FireOutlined />,
      label: '流星监测',
      children: [
        {
          key: 'meteor-list',
          label: '上报记录',
          path: '/meteors',
        },
        {
          key: 'meteor-create',
          label: '快速上报',
          path: '/meteors/create',
        },
      ],
    },
    {
      key: 'event',
      icon: <CalendarOutlined />,
      label: '天文事件',
      path: '/events',
    },
    {
      key: 'report',
      icon: <FileTextOutlined />,
      label: '观测报告',
      children: [
        {
          key: 'report-list',
          label: '报告列表',
          path: '/reports',
        },
        {
          key: 'report-create',
          label: '撰写报告',
          path: '/reports/create',
        },
      ],
    },
    {
      key: 'stats',
      icon: <StarOutlined />,
      label: '数据统计',
      path: '/stats',
    },
  ]

  const MainLayout = ({ children }) => {
    return (
      <Layout className="app-layout">
        <Header style={{ padding: '0 24px' }}>
          <div className="logo">
            <TelescopeOutlined style={{ marginRight: 8 }} />
            ZQ Astro
          </div>
          <div style={{ marginLeft: 'auto', display: 'flex', alignItems: 'center' }}>
            <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
              <Button type="text" style={{ color: 'white' }}>
                <Avatar icon={<UserOutlined />} style={{ marginRight: 8 }} />
                {user?.nickname || user?.username}
              </Button>
            </Dropdown>
          </div>
        </Header>
        <Layout>
          <Sider
            width={220}
            theme="dark"
            collapsible
            collapsed={collapsed}
            onCollapse={(value) => setCollapsed(value)}
          >
            <Menu
              mode="inline"
              selectedKeys={[selectedKey]}
              items={menuItems.map((item) => ({
                ...item,
                onClick: () => {
                  setSelectedKey(item.key)
                  if (item.path) {
                    window.location.href = item.path
                  }
                },
              }))}
            />
          </Sider>
          <Layout style={{ padding: '0 24px 24px' }}>
            <Content
              style={{
                padding: 24,
                margin: 0,
                minHeight: 280,
                background: '#f0f2f5',
              }}
            >
              {children}
            </Content>
          </Layout>
        </Layout>
      </Layout>
    )
  }

  return (
    <BrowserRouter>
      <Routes>
        <Route
          path="/login"
          element={
            <PublicRoute>
              <LoginPage />
            </PublicRoute>
          }
        />
        <Route
          path="/register"
          element={
            <PublicRoute>
              <RegisterPage />
            </PublicRoute>
          }
        />
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <MainLayout>
                <DashboardPage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/sessions"
          element={
            <ProtectedRoute>
              <MainLayout>
                <SessionPage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/sessions/create"
          element={
            <ProtectedRoute>
              <MainLayout>
                <SessionCreatePage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/meteors"
          element={
            <ProtectedRoute>
              <MainLayout>
                <MeteorPage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/meteors/create"
          element={
            <ProtectedRoute>
              <MainLayout>
                <MeteorCreatePage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/events"
          element={
            <ProtectedRoute>
              <MainLayout>
                <EventPage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/reports"
          element={
            <ProtectedRoute>
              <MainLayout>
                <ReportPage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/reports/create"
          element={
            <ProtectedRoute>
              <MainLayout>
                <ReportCreatePage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/stats"
          element={
            <ProtectedRoute>
              <MainLayout>
                <StatsPage />
              </MainLayout>
            </ProtectedRoute>
          }
        />
        <Route path="/" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
