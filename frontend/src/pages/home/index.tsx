import { useEffect, useState } from 'react'
import {
  Carousel,
  Card,
  Row,
  Col,
  Button,
  Tag,
  Space,
  Typography,
  Statistic,
  Empty,
} from 'antd'
import {
  EnvironmentOutlined,
  CalendarOutlined,
  UserOutlined,
  BellOutlined,
  ClockCircleOutlined,
  ArrowRightOutlined,
} from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { activityApi, announcementApi } from '@/services/api'
import type { Activity, Announcement } from '@/types'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const { Title, Text } = Typography

const Countdown = ({ time }: { time: Date }) => {
  const [timeLeft, setTimeLeft] = useState('')

  useEffect(() => {
    const updateCountdown = () => {
      const now = new Date()
      const diff = time.getTime() - now.getTime()

      if (diff <= 0) {
        setTimeLeft('已开始')
        return
      }

      const hours = Math.floor(diff / (1000 * 60 * 60))
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
      const seconds = Math.floor((diff % (1000 * 60)) / 1000)

      if (hours > 24) {
        const days = Math.floor(hours / 24)
        setTimeLeft(`${days}天${hours % 24}小时后开始`)
      } else {
        setTimeLeft(`${hours}小时${minutes}分${seconds}秒后开始`)
      }
    }

    updateCountdown()
    const timer = setInterval(updateCountdown, 1000)
    return () => clearInterval(timer)
  }, [time])

  return (
    <Tag color="orange" style={{ fontSize: 14, padding: '4px 12px' }}>
      <ClockCircleOutlined style={{ marginRight: 4 }} />
      {timeLeft}
    </Tag>
  )
}

const HomePage = () => {
  const navigate = useNavigate()
  const [announcements, setAnnouncements] = useState<Announcement[]>([])
  const [activities, setActivities] = useState<Activity[]>([])
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    fetchData()
  }, [])

  const fetchData = async () => {
    setLoading(true)
    try {
      const [announcementList, activityList] = await Promise.all([
        announcementApi.getActive(5),
        activityApi.getUpcoming(8),
      ])
      setAnnouncements(announcementList)
      setActivities(activityList)
    } catch (error) {
      console.error('获取数据失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const quickActions = [
    {
      icon: <EnvironmentOutlined style={{ fontSize: 32, color: '#1890ff' }} />,
      title: '场地预约',
      description: '预约社区公共场地',
      path: '/venues',
      color: '#e6f7ff',
    },
    {
      icon: <CalendarOutlined style={{ fontSize: 32, color: '#52c41a' }} />,
      title: '活动报名',
      description: '参加社区精彩活动',
      path: '/activities',
      color: '#f6ffed',
    },
    {
      icon: <UserOutlined style={{ fontSize: 32, color: '#fa8c16' }} />,
      title: '我的预约',
      description: '查看我的预约记录',
      path: '/my-bookings',
      color: '#fff7e6',
    },
    {
      icon: <BellOutlined style={{ fontSize: 32, color: '#722ed1' }} />,
      title: '社区公告',
      description: '查看社区最新通知',
      path: '/admin/announcements',
      color: '#f9f0ff',
    },
  ]

  const carouselItems = announcements.map((item) => ({
    key: item.id,
    title: item.title,
    content: item.content,
    publishedAt: item.publishedAt,
  }))

  return (
    <div style={{ padding: 24 }}>
      {/* 公告轮播 */}
      {announcements.length > 0 && (
        <div style={{ marginBottom: 24 }}>
          <Card
            title={
              <span>
                <BellOutlined style={{ marginRight: 8 }} />
                最新公告
              </span>
            }
          >
            <Carousel
              autoplay
              dotPosition="bottom"
              style={{ background: '#fafafa', borderRadius: 8, padding: 24 }}
            >
              {carouselItems.map((item) => (
                <div key={item.key}>
                  <Title level={4} style={{ color: '#1890ff' }}>
                    {item.title}
                  </Title>
                  <Text type="secondary">{item.content}</Text>
                  <div style={{ marginTop: 8 }}>
                    <Text type="secondary">
                      发布时间: {dayjs(item.publishedAt).format('YYYY-MM-DD HH:mm')}
                    </Text>
                  </div>
                </div>
              ))}
            </Carousel>
          </Card>
        </div>
      )}

      {/* 快捷入口 */}
      <div style={{ marginBottom: 24 }}>
        <Title level={4} style={{ marginBottom: 16 }}>
          快捷入口
        </Title>
        <Row gutter={[16, 16]}>
          {quickActions.map((action, index) => (
            <Col xs={12} sm={12} md={6} key={index}>
              <Card
                hoverable
                style={{ background: action.color, border: 'none', cursor: 'pointer' }}
                onClick={() => navigate(action.path)}
              >
                <div style={{ textAlign: 'center' }}>
                  <div style={{ marginBottom: 12 }}>{action.icon}</div>
                  <Title level={5} style={{ marginBottom: 4 }}>
                    {action.title}
                  </Title>
                  <Text type="secondary" style={{ fontSize: 12 }}>
                    {action.description}
                  </Text>
                </div>
              </Card>
            </Col>
          ))}
        </Row>
      </div>

      {/* 热门活动 */}
      <div>
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            marginBottom: 16,
          }}
        >
          <Title level={4} style={{ margin: 0 }}>
            <CalendarOutlined style={{ marginRight: 8 }} />
            热门活动
          </Title>
          <Button type="link" onClick={() => navigate('/activities')}>
            查看全部 <ArrowRightOutlined />
          </Button>
        </div>

        {activities.length === 0 ? (
          <Empty description="暂无活动" />
        ) : (
          <Row gutter={[16, 16]}>
            {activities.map((activity) => (
              <Col xs={24} sm={12} md={8} lg={6} key={activity.id}>
                <Card
                  hoverable
                  cover={
                    <div
                      style={{
                        height: 160,
                        background: `linear-gradient(135deg, #667eea 0%, #764ba2 100%)`,
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        fontSize: 48,
                        color: '#fff',
                      }}
                    >
                      <CalendarOutlined />
                    </div>
                  }
                  actions={[
                    <Button
                      type="link"
                      onClick={() => navigate(`/activities/${activity.id}`)}
                    >
                      查看详情
                    </Button>,
                  ]}
                >
                  <Card.Meta
                    title={
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <span
                          style={{
                            overflow: 'hidden',
                            textOverflow: 'ellipsis',
                            whiteSpace: 'nowrap',
                            maxWidth: '70%',
                          }}
                        >
                          {activity.title}
                        </span>
                        {activity.timeLeftSeconds && activity.timeLeftSeconds > 0 && (
                          <Countdown time={new Date(Date.now() + activity.timeLeftSeconds * 1000)} />
                        )}
                      </div>
                    }
                    description={
                      <Space direction="vertical" style={{ width: '100%' }}>
                        <Tag color="blue">{activity.category}</Tag>
                        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                          <Text type="secondary">
                            报名: {activity.currentParticipants}/{activity.maxParticipants}
                          </Text>
                          {activity.canRegister && (
                            <Tag color="green">报名中</Tag>
                          )}
                        </div>
                      </Space>
                    }
                  />
                </Card>
              </Col>
            ))}
          </Row>
        )}
      </div>
    </div>
  )
}

export default HomePage
