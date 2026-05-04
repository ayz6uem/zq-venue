import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { Layout, Menu } from 'antd'
import { useState } from 'react'
import {
  HomeOutlined,
  EnvironmentOutlined,
  CalendarOutlined,
  UserOutlined,
  SettingOutlined,
} from '@ant-design/icons'
import HomePage from '@/pages/home'
import VenueListPage from '@/pages/venue/list'
import VenueDetailPage from '@/pages/venue/detail'
import ActivityListPage from '@/pages/activity/list'
import ActivityDetailPage from '@/pages/activity/detail'
import MyBookingsPage from '@/pages/user/bookings'
import AdminPage from '@/pages/admin'

const { Header, Sider, Content } = Layout

function App() {
  const [collapsed, setCollapsed] = useState(false)

  const menuItems = [
    {
      key: '/',
      icon: <HomeOutlined />,
      label: '社区首页',
    },
    {
      key: '/venues',
      icon: <EnvironmentOutlined />,
      label: '场地预约',
    },
    {
      key: '/activities',
      icon: <CalendarOutlined />,
      label: '活动报名',
    },
    {
      key: '/my-bookings',
      icon: <UserOutlined />,
      label: '我的预约',
    },
    {
      key: '/admin',
      icon: <SettingOutlined />,
      label: '管理后台',
    },
  ]

  return (
    <BrowserRouter>
      <Layout style={{ minHeight: '100vh' }}>
        <Sider
          collapsible
          collapsed={collapsed}
          onCollapse={(value) => setCollapsed(value)}
          theme="light"
        >
          <div style={{
            height: 64,
            margin: 16,
            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
            borderRadius: 8,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#fff',
            fontWeight: 'bold',
            fontSize: collapsed ? 12 : 16,
          }}>
            {collapsed ? '社区' : '社区预约系统'}
          </div>
          <Menu
            theme="light"
            mode="inline"
            defaultSelectedKeys={['/']}
            items={menuItems}
            onClick={({ key }) => {
              window.location.href = key
            }}
          />
        </Sider>
        <Layout>
          <Header style={{
            padding: '0 24px',
            background: '#fff',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'flex-end',
            boxShadow: '0 2px 8px rgba(0,0,0,0.06),
          }}>
            <div style={{ display: 'flex', gap: 16 }}>
              <span>欢迎，居民</span>
            </div>
          </Header>
          <Content style={{ margin: 16, background: '#fff', borderRadius: 8 }}>
            <Routes>
              <Route path="/" element={<HomePage />} />
              <Route path="/venues" element={<VenueListPage />} />
              <Route path="/venues/:id" element={<VenueDetailPage />} />
              <Route path="/activities" element={<ActivityListPage />} />
              <Route path="/activities/:id" element={<ActivityDetailPage />} />
              <Route path="/my-bookings" element={<MyBookingsPage />} />
              <Route path="/admin/*" element={<AdminPage />} />
            </Routes>
          </Content>
        </Layout>
      </Layout>
    </BrowserRouter>
  )
}

export default App
