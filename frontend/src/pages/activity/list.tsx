import { useState, useEffect } from 'react'
import {
  Card,
  Row,
  Col,
  Tag,
  Button,
  Select,
  Pagination,
  Empty,
  Image,
  Typography,
  Space,
  Badge,
  Tabs,
} from 'antd'
import {
  CalendarOutlined,
  UserOutlined,
  ClockCircleOutlined,
  EnvironmentOutlined,
  SearchOutlined,
} from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { activityApi } from '@/services/api'
import { ActivityStatusLabels, ActivityCategoryLabels, ActivityStatus } from '@/types'
import type { Activity } from '@/types'
import dayjs from 'dayjs'

const { Title, Text } = Typography
const { TabPane } = Tabs
const { Option } = Select

const ActivityListPage = () => {
  const navigate = useNavigate()
  const [activities, setActivities] = useState<Activity[]>([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({
    current: 1,
    pageSize: 12,
    total: 0,
  })
  const [activeTab, setActiveTab] = useState('all')
  const [filterCategory, setFilterCategory] = useState<string>('')

  const fetchActivities = async () => {
    setLoading(true)
    try {
      const result = await activityApi.getList({
        pageNum: pagination.current,
        pageSize: pagination.pageSize,
        category: filterCategory || undefined,
        status: activeTab !== 'all' ? activeTab : undefined,
      })
      setActivities(result.records)
      setPagination((prev) => ({
        ...prev,
        total: result.total,
      }))
    } catch (error) {
      console.error('获取活动列表失败:', error)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchActivities()
  }, [pagination.current, pagination.pageSize, filterCategory, activeTab])

  const getStatusBadge = (status: string) => {
    switch (status) {
      case ActivityStatus.REGISTRATION_OPEN:
        return <Badge status="processing" text={ActivityStatusLabels[status as ActivityStatus]} />
      case ActivityStatus.ONGOING:
        return <Badge status="success" text={ActivityStatusLabels[status as ActivityStatus]} />
      case ActivityStatus.COMPLETED:
        return <Badge status="default" text={ActivityStatusLabels[status as ActivityStatus]} />
      case ActivityStatus.CANCELLED:
        return <Badge status="error" text={ActivityStatusLabels[status as ActivityStatus]} />
      default:
        return <Badge status="warning" text={ActivityStatusLabels[status as ActivityStatus] || status} />
    }
  }

  const getCategoryTag = (category: string) => {
    const label = ActivityCategoryLabels[category as keyof typeof ActivityCategoryLabels] || category
    return <Tag color="blue">{label}</Tag>
  }

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 24 }}>
        <Title level={2}>
          <CalendarOutlined style={{ marginRight: 8 }} />
          活动报名
        </Title>
        <Text type="secondary">浏览并报名参加社区活动</Text>
      </div>

      {/* 筛选 */}
      <Card style={{ marginBottom: 24 }}>
        <Row gutter={[16, 16]} align="middle">
          <Col xs={24} sm={12} md={8}>
            <Select
              placeholder="活动分类"
              allowClear
              style={{ width: '100%' }}
              value={filterCategory || undefined}
              onChange={(value) => {
                setFilterCategory(value)
                setPagination((prev) => ({ ...prev, current: 1 }))
              }}
            >
              {Object.entries(ActivityCategoryLabels).map(([key, label]) => (
                <Option key={key} value={key}>
                  {label}
                </Option>
              ))}
            </Select>
          </Col>
        </Row>
      </Card>

      {/* Tab 切换 */}
      <Tabs activeKey={activeTab} onChange={setActiveTab}>
        <TabPane tab="全部活动" key="all" />
        <TabPane tab="报名中" key={ActivityStatus.REGISTRATION_OPEN} />
        <TabPane tab="进行中" key={ActivityStatus.ONGOING} />
        <TabPane tab="已完成" key={ActivityStatus.COMPLETED} />
      </Tabs>

      {/* 活动列表 */}
      {loading ? (
        <Row gutter={[16, 16]}>
          {[1, 2, 3, 4, 5, 6].map((i) => (
            <Col xs={24} sm={12} md={8} key={i}>
              <Card loading>
                <Card.Meta title="加载中" description="请稍候..." />
              </Card>
            </Col>
          ))}
        </Row>
      ) : activities.length === 0 ? (
        <Empty description="暂无活动" />
      ) : (
        <Row gutter={[16, 16]}>
          {activities.map((activity) => (
            <Col xs={24} sm={12} md={8} key={activity.id}>
              <Card
                hoverable
                cover={
                  activity.coverImage ? (
                    <Image
                      src={activity.coverImage}
                      alt={activity.title}
                      style={{ height: 180, objectFit: 'cover' }}
                      preview
                    />
                  ) : (
                    <div
                      style={{
                        height: 180,
                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        fontSize: 56,
                        color: '#fff',
                      }}
                    >
                      <CalendarOutlined />
                    </div>
                  )
                }
                actions={[
                  <Button
                    type="link"
                    onClick={() => navigate(`/activities/${activity.id}`)}
                  >
                    查看详情
                  </Button>,
                  activity.canRegister && (
                    <Button
                      type="primary"
                      size="small"
                      onClick={() => navigate(`/activities/${activity.id}`)}
                    >
                      立即报名
                    </Button>
                  ),
                ].filter(Boolean)}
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
                      {getStatusBadge(activity.status)}
                    </div>
                  }
                  description={
                    <Space direction="vertical" style={{ width: '100%', marginTop: 8 }}>
                      {getCategoryTag(activity.category)}
                      <div>
                        <Text type="secondary">
                          <EnvironmentOutlined style={{ marginRight: 4 }} />
                          {activity.venueName || '待定'}
                        </Text>
                      </div>
                      <div>
                        <Text type="secondary">
                          <ClockCircleOutlined style={{ marginRight: 4 }} />
                          {dayjs(activity.startTime).format('YYYY-MM-DD HH:mm')}
                        </Text>
                      </div>
                      <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                        <Text type="secondary">
                          <UserOutlined style={{ marginRight: 4 }} />
                          报名: {activity.currentParticipants}/{activity.maxParticipants}
                        </Text>
                        <Tag color={activity.canRegister ? 'green' : 'default'}>
                          {activity.canRegister ? '可报名' : '已截止'}
                        </Tag>
                      </div>
                    </Space>
                  }
                />
              </Card>
            </Col>
          ))}
        </Row>
      )}

      {/* 分页 */}
      {pagination.total > 0 && (
        <div style={{ textAlign: 'center', marginTop: 24 }}>
          <Pagination
            current={pagination.current}
            pageSize={pagination.pageSize}
            total={pagination.total}
            showSizeChanger
            showQuickJumper
            showTotal={(total) => `共 ${total} 条记录`}
            onChange={(page, pageSize) =>
              setPagination((prev) => ({ ...prev, current: page, pageSize }))
            }
          />
        </div>
      )}
    </div>
  )
}

export default ActivityListPage
