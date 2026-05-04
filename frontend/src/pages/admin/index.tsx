import { useState } from 'react'
import {
  Card,
  Row,
  Col,
  Statistic,
  Typography,
  Tabs,
  Empty,
} from 'antd'
import {
  CalendarOutlined,
  UserOutlined,
  EnvironmentOutlined,
  TeamOutlined,
  BarChartOutlined,
  SettingOutlined,
  BellOutlined,
} from '@ant-design/icons'
import { Route, Routes, useNavigate, useLocation } from 'react-router-dom'

const { Title, Text } = Typography
const { TabPane } = Tabs

const AdminPage = () => {
  const navigate = useNavigate()
  const location = useLocation()

  const getActiveKey = () => {
    const path = location.pathname
    if (path.includes('/admin/venues')) return 'venues'
    if (path.includes('/admin/activities')) return 'activities'
    if (path.includes('/admin/bookings')) return 'bookings'
    if (path.includes('/admin/announcements')) return 'announcements'
    if (path.includes('/admin/stats')) return 'stats'
    return 'overview'
  }

  const handleTabChange = (key: string) => {
    if (key === 'overview') {
      navigate('/admin')
    } else {
      navigate(`/admin/${key}`)
    }
  }

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 24 }}>
        <Title level={2}>
          <SettingOutlined style={{ marginRight: 8 }} />
          管理后台
        </Title>
        <Text type="secondary">场地、活动、预约、公告的管理入口</Text>
      </div>

      <Card>
        <Tabs activeKey={getActiveKey()} onChange={handleTabChange}>
          <TabPane
            tab={
              <span>
                <BarChartOutlined />
                数据概览
              </span>
            }
            key="overview"
          />
          <TabPane
            tab={
              <span>
                <EnvironmentOutlined />
                场地管理
              </span>
            }
            key="venues"
          />
          <TabPane
            tab={
              <span>
                <CalendarOutlined />
                活动管理
              </span>
            }
            key="activities"
          />
          <TabPane
            tab={
              <span>
                <UserOutlined />
                预约管理
              </span>
            }
            key="bookings"
          />
          <TabPane
            tab={
              <span>
                <BellOutlined />
                公告管理
              </span>
            }
            key="announcements"
          />
          <TabPane
            tab={
              <span>
                <BarChartOutlined />
                统计分析
              </span>
            }
            key="stats"
          />
        </Tabs>

        <div style={{ marginTop: 24 }}>
          <Routes>
            <Route path="/" element={<AdminOverview />} />
            <Route path="/venues" element={<AdminVenues />} />
            <Route path="/activities" element={<AdminActivities />} />
            <Route path="/bookings" element={<AdminBookings />} />
            <Route path="/announcements" element={<AdminAnnouncements />} />
            <Route path="/stats" element={<AdminStats />} />
          </Routes>
        </div>
      </Card>
    </div>
  )
}

const AdminOverview = () => {
  return (
    <div>
      <Row gutter={[16, 16]}>
        <Col xs={12} sm={12} md={6}>
          <Card>
            <Statistic
              title="场地总数"
              value={0}
              prefix={<EnvironmentOutlined />}
            />
          </Card>
        </Col>
        <Col xs={12} sm={12} md={6}>
          <Card>
            <Statistic
              title="活动总数"
              value={0}
              prefix={<CalendarOutlined />}
            />
          </Card>
        </Col>
        <Col xs={12} sm={12} md={6}>
          <Card>
            <Statistic
              title="预约总数"
              value={0}
              prefix={<UserOutlined />}
            />
          </Card>
        </Col>
        <Col xs={12} sm={12} md={6}>
          <Card>
            <Statistic
              title="注册居民"
              value={0}
              prefix={<TeamOutlined />}
            />
          </Card>
        </Col>
      </Row>

      <div style={{ marginTop: 24 }}>
        <Card title="快捷操作">
          <Text type="secondary">
            管理后台功能正在开发中，包括场地CRUD、活动审核、报名管理、公告管理、统计分析等功能。
          </Text>
        </Card>
      </div>
    </div>
  )
}

const AdminVenues = () => (
  <Empty description="场地管理模块开发中..." />
)

const AdminActivities = () => (
  <Empty description="活动管理模块开发中..." />
)

const AdminBookings = () => (
  <Empty description="预约管理模块开发中..." />
)

const AdminAnnouncements = () => (
  <Empty description="公告管理模块开发中..." />
)

const AdminStats = () => (
  <Empty description="统计分析模块开发中..." />
)

export default AdminPage
