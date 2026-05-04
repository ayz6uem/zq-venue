import { useState, useEffect } from 'react'
import {
  Card,
  Row,
  Col,
  Image,
  Tag,
  Button,
  Typography,
  Space,
  Divider,
  Descriptions,
  Modal,
  Form,
  InputNumber,
  message,
  Statistic,
  Progress,
  Empty,
  List,
  Avatar,
} from 'antd'
import {
  CalendarOutlined,
  UserOutlined,
  ClockCircleOutlined,
  EnvironmentOutlined,
  PhoneOutlined,
  SafetyOutlined,
  CheckCircleOutlined,
} from '@ant-design/icons'
import { useParams, useNavigate } from 'react-router-dom'
import { activityApi } from '@/services/api'
import { ActivityStatusLabels, ActivityCategoryLabels, OrganizerTypeLabels } from '@/types'
import type { Activity, ActivityRegistration } from '@/types'
import dayjs from 'dayjs'

const { Title, Text } = Typography

const ActivityDetailPage = () => {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const [activity, setActivity] = useState<Activity | null>(null)
  const [registrations, setRegistrations] = useState<ActivityRegistration[]>([])
  const [loading, setLoading] = useState(false)
  const [registerModalVisible, setRegisterModalVisible] = useState(false)
  const [form] = Form.useForm()

  useEffect(() => {
    if (id) {
      fetchActivityDetail(parseInt(id))
    }
  }, [id])

  const fetchActivityDetail = async (activityId: number) => {
    setLoading(true)
    try {
      const [activityResult, registrationResult] = await Promise.all([
        activityApi.getDetail(activityId),
        activityApi.getRegistrations(activityId),
      ])
      setActivity(activityResult)
      setRegistrations(registrationResult)
    } catch (error) {
      console.error('获取活动详情失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleRegister = (values: any) => {
    if (!id) return

    activityApi
      .register(parseInt(id), values.participants)
      .then(() => {
        message.success('报名成功')
        setRegisterModalVisible(false)
        form.resetFields()
        fetchActivityDetail(parseInt(id))
      })
      .catch((error) => {
        message.error(error.message || '报名失败')
      })
  }

  const handleExportRegistrations = () => {
    if (!id) return
    const url = activityApi.exportRegistrations(parseInt(id))
    window.open(url, '_blank')
  }

  if (loading && !activity) {
    return (
      <div style={{ padding: 24 }}>
        <Card loading>
          <Card.Meta title="加载中" description="请稍候..." />
        </Card>
      </div>
    )
  }

  if (!activity) {
    return (
      <div style={{ padding: 24, textAlign: 'center' }}>
        <Title level={3}>活动不存在</Title>
        <Button type="primary" onClick={() => navigate('/activities')}>
          返回活动列表
        </Button>
      </div>
    )
  }

  const registrationProgress =
    activity.maxParticipants > 0
      ? (activity.currentParticipants / activity.maxParticipants) * 100
      : 0

  return (
    <div style={{ padding: 24 }}>
      <Button
        type="link"
        onClick={() => navigate('/activities')}
        style={{ marginBottom: 16 }}
      >
        ← 返回活动列表
      </Button>

      <Row gutter={[24, 24]}>
        <Col xs={24} lg={16}>
          {/* 封面图 */}
          <Card>
            {activity.coverImage ? (
              <Image
                src={activity.coverImage}
                alt={activity.title}
                style={{
                  width: '100%',
                  height: 300,
                  objectFit: 'cover',
                  borderRadius: 8,
                }}
                preview
              />
            ) : (
              <div
                style={{
                  height: 300,
                  background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  fontSize: 80,
                  color: '#fff',
                  borderRadius: 8,
                }}
              >
                <CalendarOutlined />
              </div>
            )}
          </Card>

          {/* 活动详情 */}
          <Card title="活动详情" style={{ marginTop: 24 }}>
            <Descriptions column={2} bordered>
              <Descriptions.Item label="活动标题" span={2}>
                {activity.title}
              </Descriptions.Item>
              <Descriptions.Item label="活动分类">
                <Tag color="blue">
                  {ActivityCategoryLabels[activity.category as keyof typeof ActivityCategoryLabels] ||
                    activity.category}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="活动状态">
                <Tag
                  color={
                    activity.status === 'REGISTRATION_OPEN'
                      ? 'green'
                      : activity.status === 'ONGOING'
                      ? 'blue'
                      : activity.status === 'COMPLETED'
                      ? 'default'
                      : 'red'
                  }
                >
                  {ActivityStatusLabels[activity.status as keyof typeof ActivityStatusLabels] ||
                    activity.status}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="活动地点">
                <EnvironmentOutlined style={{ marginRight: 4 }} />
                {activity.venueName || '待定'}
              </Descriptions.Item>
              <Descriptions.Item label="活动时间">
                <ClockCircleOutlined style={{ marginRight: 4 }} />
                {dayjs(activity.startTime).format('YYYY-MM-DD HH:mm')} -{' '}
                {dayjs(activity.endTime).format('HH:mm')}
              </Descriptions.Item>
              <Descriptions.Item label="组织者">
                {OrganizerTypeLabels[activity.organizerType as keyof typeof OrganizerTypeLabels] ||
                  activity.organizerType}
              </Descriptions.Item>
              <Descriptions.Item label="报名人数">
                <UserOutlined style={{ marginRight: 4 }} />
                {activity.currentParticipants} / {activity.maxParticipants} 人
              </Descriptions.Item>
            </Descriptions>

            <Divider />

            <div>
              <Title level={5}>活动介绍</Title>
              <Text>{activity.description || '暂无活动介绍'}</Text>
            </div>

            <Divider />

            {activity.tags && activity.tags.length > 0 && (
              <div>
                <Title level={5}>
                  <SafetyOutlined style={{ marginRight: 8 }} />
                  活动标签
                </Title>
                <Space wrap size={[8, 8]}>
                  {activity.tags.map((tag, i) => (
                    <Tag key={i} color="orange">
                      {tag}
                    </Tag>
                  ))}
                </Space>
              </div>
            )}
          </Card>

          {/* 报名名单 */}
          <Card title="报名名单" style={{ marginTop: 24 }}>
            {registrations.length === 0 ? (
              <Empty description="暂无报名记录" />
            ) : (
              <List
                dataSource={registrations}
                renderItem={(item) => (
                  <List.Item>
                    <List.Item.Meta
                      avatar={<Avatar icon={<UserOutlined />} />}
                      title={
                        <Space>
                          <span>{item.userName || '用户'}</span>
                          <Tag
                            color={
                              item.status === 'CHECKED_IN'
                                ? 'green'
                                : item.status === 'CANCELLED'
                                ? 'red'
                                : 'blue'
                            }
                          >
                            {item.status === 'CHECKED_IN'
                              ? '已签到'
                              : item.status === 'CANCELLED'
                              ? '已取消'
                              : '已报名'}
                          </Tag>
                        </Space>
                      }
                      description={
                        <Space>
                          <Text type="secondary">
                            <UserOutlined style={{ marginRight: 4 }} />
                            {item.participants}人
                          </Text>
                          <Text type="secondary">
                            <ClockCircleOutlined style={{ marginRight: 4 }} />
                            {dayjs(item.registeredAt).format('YYYY-MM-DD HH:mm')}
                          </Text>
                          {item.checkInAt && (
                            <Text type="secondary">
                              <CheckCircleOutlined style={{ marginRight: 4 }} />
                              签到: {dayjs(item.checkInAt).format('HH:mm')}
                            </Text>
                          )}
                        </Space>
                      }
                    />
                  </List.Item>
                )}
              />
            )}

            {registrations.length > 0 && (
              <div style={{ marginTop: 16, textAlign: 'right' }}>
                <Button onClick={handleExportRegistrations}>导出报名名单</Button>
              </div>
            )}
          </Card>
        </Col>

        <Col xs={24} lg={8}>
          {/* 报名信息卡片 */}
          <Card>
            <div style={{ textAlign: 'center', marginBottom: 24 }}>
              <Statistic
                title="报名进度"
                value={activity.currentParticipants}
                suffix={`/ ${activity.maxParticipants}`}
                prefix={<UserOutlined />}
              />
            </div>

            <Progress
              percent={registrationProgress}
              status={activity.canRegister ? 'active' : 'normal'}
              strokeColor={{
                '0%': '#667eea',
                '100%': '#764ba2',
              }}
            />

            <div style={{ marginTop: 24 }}>
              <Space direction="vertical" style={{ width: '100%' }}>
                {activity.canRegister && !activity.hasRegistered && (
                  <Button
                    type="primary"
                    size="large"
                    block
                    onClick={() => setRegisterModalVisible(true)}
                  >
                    立即报名
                  </Button>
                )}

                {activity.hasRegistered && (
                  <Alert message="您已报名该活动" type="success" showIcon />
                )}

                {!activity.canRegister && !activity.hasRegistered && (
                  <Alert message="该活动暂不接受报名" type="warning" showIcon />
                )}

                <Divider />

                <Text type="secondary">
                  <PhoneOutlined style={{ marginRight: 4 }} />
                  如有疑问，请联系社区工作人员
                </Text>
              </Space>
            </div>
          </Card>

          {/* 分享卡片 */}
          <Card title="分享活动" style={{ marginTop: 24 }}>
            <Space wrap>
              <Button icon={<UserOutlined />}>分享到微信</Button>
              <Button icon={<SafetyOutlined />}>复制链接</Button>
            </Space>
          </Card>
        </Col>
      </Row>

      {/* 报名弹窗 */}
      <Modal
        title="活动报名"
        open={registerModalVisible}
        onCancel={() => setRegisterModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form form={form} layout="vertical" onFinish={handleRegister}>
          <Form.Item label="活动名称">
            <Text strong>{activity.title}</Text>
          </Form.Item>

          <Form.Item label="活动时间">
            <Text type="secondary">
              {dayjs(activity.startTime).format('YYYY-MM-DD HH:mm')} -{' '}
              {dayjs(activity.endTime).format('HH:mm')}
            </Text>
          </Form.Item>

          <Form.Item
            name="participants"
            label="参加人数"
            initialValue={1}
            rules={[
              { required: true, message: '请输入参加人数' },
              {
                type: 'number',
                min: 1,
                max: activity.maxParticipants - activity.currentParticipants,
                message: `参加人数必须在1-${
                  activity.maxParticipants - activity.currentParticipants
                }人之间`,
              },
            ]}
          >
            <InputNumber
              min={1}
              max={activity.maxParticipants - activity.currentParticipants}
              style={{ width: '100%' }}
              addonAfter="人"
            />
          </Form.Item>

          <div
            style={{
              padding: 16,
              background: '#fafafa',
              borderRadius: 8,
              marginBottom: 16,
            }}
          >
            <Text type="secondary">
              剩余名额: {activity.maxParticipants - activity.currentParticipants}人
            </Text>
          </div>

          <Form.Item style={{ marginBottom: 0 }}>
            <Space>
              <Button type="primary" htmlType="submit" size="large">
                确认报名
              </Button>
              <Button size="large" onClick={() => setRegisterModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default ActivityDetailPage
