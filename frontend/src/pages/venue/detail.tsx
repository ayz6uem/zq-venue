import { useState, useEffect } from 'react'
import {
  Card,
  Row,
  Col,
  Image,
  Carousel,
  Tag,
  Button,
  DatePicker,
  TimePicker,
  Input,
  InputNumber,
  Form,
  Typography,
  Space,
  Divider,
  Descriptions,
  message,
  Modal,
} from 'antd'
import {
  EnvironmentOutlined,
  UserOutlined,
  ClockCircleOutlined,
  SafetyOutlined,
  DollarOutlined,
  PhoneOutlined,
  CalendarOutlined,
} from '@ant-design/icons'
import { useParams, useNavigate } from 'react-router-dom'
import { venueApi, bookingApi } from '@/services/api'
import { VenueTypeLabels, VenueStatusLabels, TimeSlotStatus } from '@/types'
import type { Venue, VenueAvailability, TimeSlot } from '@/types'
import dayjs from 'dayjs'

const { Title, Text } = Typography
const { TextArea } = Input
const { RangePicker } = TimePicker

const VenueDetailPage = () => {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const [venue, setVenue] = useState<Venue | null>(null)
  const [availability, setAvailability] = useState<VenueAvailability | null>(null)
  const [loading, setLoading] = useState(false)
  const [bookingModalVisible, setBookingModalVisible] = useState(false)
  const [form] = Form.useForm()
  const [selectedDate, setSelectedDate] = useState(dayjs())

  useEffect(() => {
    if (id) {
      fetchVenueDetail(parseInt(id))
      fetchAvailability(parseInt(id), selectedDate.format('YYYY-MM-DD'))
    }
  }, [id])

  const fetchVenueDetail = async (venueId: number) => {
    setLoading(true)
    try {
      const result = await venueApi.getDetail(venueId)
      setVenue(result)
    } catch (error) {
      console.error('获取场地详情失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const fetchAvailability = async (venueId: number, date: string) => {
    try {
      const result = await venueApi.getAvailability(venueId, date)
      setAvailability(result)
    } catch (error) {
      console.error('获取场地可用时间失败:', error)
    }
  }

  const handleDateChange = (date: dayjs.Dayjs | null) => {
    if (date && id) {
      setSelectedDate(date)
      fetchAvailability(parseInt(id), date.format('YYYY-MM-DD'))
    }
  }

  const getTimeSlotStyle = (status: string) => {
    switch (status) {
      case TimeSlotStatus.AVAILABLE:
        return {
          background: '#f6ffed',
          borderColor: '#52c41a',
          color: '#52c41a',
        }
      case TimeSlotStatus.BOOKED:
        return {
          background: '#fff1f0',
          borderColor: '#ff7875',
          color: '#ff7875',
        }
      case TimeSlotStatus.UNAVAILABLE:
        return {
          background: '#f0f0f0',
          borderColor: '#d9d9d9',
          color: '#bfbfbf',
        }
      default:
        return {}
    }
  }

  const handleBooking = (values: any) => {
    if (!id) return

    const startTime = selectedDate
      .hour(values.timeRange[0].hour())
      .minute(values.timeRange[0].minute())
      .toDate()
    const endTime = selectedDate
      .hour(values.timeRange[1].hour())
      .minute(values.timeRange[1].minute())
      .toDate()

    bookingApi
      .create({
        venueId: parseInt(id),
        purpose: values.purpose,
        startTime: startTime.toISOString(),
        endTime: endTime.toISOString(),
        attendeeCount: values.attendeeCount,
      })
      .then(() => {
        message.success('预约成功')
        setBookingModalVisible(false)
        form.resetFields()
        fetchAvailability(parseInt(id), selectedDate.format('YYYY-MM-DD'))
      })
      .catch((error) => {
        message.error(error.message || '预约失败')
      })
  }

  if (loading && !venue) {
    return (
      <div style={{ padding: 24 }}>
        <Card loading>
          <Card.Meta title="加载中" description="请稍候..." />
        </Card>
      </div>
    )
  }

  if (!venue) {
    return (
      <div style={{ padding: 24, textAlign: 'center' }}>
        <Title level={3}>场地不存在</Title>
        <Button type="primary" onClick={() => navigate('/venues')}>
          返回场地列表
        </Button>
      </div>
    )
  }

  return (
    <div style={{ padding: 24 }}>
      <Button
        type="link"
        onClick={() => navigate('/venues')}
        style={{ marginBottom: 16 }}
      >
        ← 返回场地列表
      </Button>

      <Row gutter={[24, 24]}>
        <Col xs={24} lg={16}>
          {/* 图片轮播 */}
          <Card>
            {venue.images && venue.images.length > 0 ? (
              <Carousel autoplay>
                {venue.images.map((img, index) => (
                  <div key={index}>
                    <Image
                      src={img}
                      alt={`${venue.name} - ${index + 1}`}
                      style={{
                        width: '100%',
                        height: 400,
                        objectFit: 'cover',
                        borderRadius: 8,
                      }}
                      preview
                    />
                  </div>
                ))}
              </Carousel>
            ) : (
              <div
                style={{
                  height: 400,
                  background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  fontSize: 100,
                  color: '#fff',
                  borderRadius: 8,
                }}
              >
                <EnvironmentOutlined />
              </div>
            )}
          </Card>

          {/* 场地详情 */}
          <Card title="场地详情" style={{ marginTop: 24 }}>
            <Descriptions column={2} bordered>
              <Descriptions.Item label="场地名称">{venue.name}</Descriptions.Item>
              <Descriptions.Item label="场地类型">
                <Tag color="blue">
                  {VenueTypeLabels[venue.type as keyof typeof VenueTypeLabels] || venue.type}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="场地位置">{venue.location}</Descriptions.Item>
              <Descriptions.Item label="容纳人数">
                <UserOutlined style={{ marginRight: 4 }} />
                {venue.capacity}人
              </Descriptions.Item>
              <Descriptions.Item label="开放时间">
                <ClockCircleOutlined style={{ marginRight: 4 }} />
                {venue.openTime} - {venue.closeTime}
              </Descriptions.Item>
              <Descriptions.Item label="场地状态">
                <Tag
                  color={
                    venue.status === 'AVAILABLE'
                      ? 'success'
                      : venue.status === 'MAINTENANCE'
                      ? 'warning'
                      : 'error'
                  }
                >
                  {VenueStatusLabels[venue.status as keyof typeof VenueStatusLabels] || venue.status}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="每小时费用">
                <DollarOutlined style={{ marginRight: 4 }} />
                ¥{venue.hourlyFee}
              </Descriptions.Item>
              <Descriptions.Item label="联系方式">
                <PhoneOutlined style={{ marginRight: 4 }} />
                {venue.contactName} - {venue.contactPhone}
              </Descriptions.Item>
            </Descriptions>

            <Divider />

            <div>
              <Title level={5}>
                <SafetyOutlined style={{ marginRight: 8 }} />
                设施服务
              </Title>
              {venue.facilities && venue.facilities.length > 0 ? (
                <Space wrap size={[8, 8]}>
                  {venue.facilities.map((f, i) => (
                    <Tag key={i} color="blue">
                      {f}
                    </Tag>
                  ))}
                </Space>
              ) : (
                <Text type="secondary">暂无设施信息</Text>
              )}
            </div>
          </Card>
        </Col>

        <Col xs={24} lg={8}>
          {/* 可用时间 */}
          <Card
            title={
              <span>
                <CalendarOutlined style={{ marginRight: 8 }} />
                可用时间
              </span>
            }
            extra={
              <DatePicker
                value={selectedDate}
                onChange={handleDateChange}
                disabledDate={(current) => current && current < dayjs().startOf('day')}
              />
            }
          >
            {availability && availability.timeSlots.length > 0 ? (
              <div>
                <div style={{ marginBottom: 16 }}>
                  <Space size={[16, 8]} wrap>
                    <Space>
                      <div
                        style={{
                          width: 16,
                          height: 16,
                          background: '#f6ffed',
                          border: '1px solid #52c41a',
                          display: 'inline-block',
                          marginRight: 4,
                        }}
                      />
                      <Text>可选</Text>
                    </Space>
                    <Space>
                      <div
                        style={{
                          width: 16,
                          height: 16,
                          background: '#fff1f0',
                          border: '1px solid #ff7875',
                          display: 'inline-block',
                          marginRight: 4,
                        }}
                      />
                      <Text>已约</Text>
                    </Space>
                    <Space>
                      <div
                        style={{
                          width: 16,
                          height: 16,
                          background: '#f0f0f0',
                          border: '1px solid #d9d9d9',
                          display: 'inline-block',
                          marginRight: 4,
                        }}
                      />
                      <Text>不可用</Text>
                    </Space>
                  </Space>
                </div>

                <Row gutter={[8, 8]}>
                  {availability.timeSlots.map((slot, index) => (
                    <Col span={12} key={index}>
                      <div
                        style={{
                          padding: '8px 12px',
                          border: '1px solid',
                          borderRadius: 4,
                          textAlign: 'center',
                          ...getTimeSlotStyle(slot.status),
                        }}
                      >
                        {slot.startTime} - {slot.endTime}
                      </div>
                    </Col>
                  ))}
                </Row>
              </div>
            ) : (
              <Text type="secondary">暂无可用时段信息</Text>
            )}

            <Divider />

            <Button
              type="primary"
              size="large"
              block
              disabled={venue.status !== 'AVAILABLE'}
              onClick={() => setBookingModalVisible(true)}
            >
              立即预约
            </Button>
          </Card>
        </Col>
      </Row>

      {/* 预约弹窗 */}
      <Modal
        title="预约场地"
        open={bookingModalVisible}
        onCancel={() => setBookingModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form form={form} layout="vertical" onFinish={handleBooking}>
          <Form.Item label="预约日期">
            <DatePicker
              value={selectedDate}
              onChange={handleDateChange}
              disabledDate={(current) => current && current < dayjs().startOf('day')}
              style={{ width: '100%' }}
              disabled
            />
          </Form.Item>

          <Form.Item
            name="timeRange"
            label="预约时段"
            rules={[{ required: true, message: '请选择预约时段' }]}
          >
            <RangePicker
              format="HH:mm"
              minuteStep={60}
              style={{ width: '100%' }}
              disabledTime={() => ({
                disabledHours: () => [0, 1, 2, 3, 4, 5, 6, 7, 22, 23],
              })}
            />
          </Form.Item>

          <Form.Item
            name="attendeeCount"
            label="参加人数"
            rules={[
              { required: true, message: '请输入参加人数' },
              {
                type: 'number',
                min: 1,
                max: venue.capacity,
                message: `参加人数必须在1-${venue.capacity}人之间`,
              },
            ]}
          >
            <InputNumber
              min={1}
              max={venue.capacity}
              placeholder={`最多${venue.capacity}人`}
              style={{ width: '100%' }}
              addonAfter="人"
            />
          </Form.Item>

          <Form.Item
            name="purpose"
            label="预约用途"
            rules={[{ required: true, message: '请输入预约用途' }]}
          >
            <TextArea
              rows={3}
              placeholder="请简要说明预约用途"
              maxLength={200}
              showCount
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
              <ClockCircleOutlined style={{ marginRight: 4 }} />
              费用计算: 预约时长 × ¥{venue.hourlyFee}/小时
            </Text>
            <br />
            <Text type="secondary">
              注意: 预约时间前24小时可取消，24小时内不可取消
            </Text>
          </div>

          <Form.Item style={{ marginBottom: 0 }}>
            <Space>
              <Button type="primary" htmlType="submit" size="large">
                确认预约
              </Button>
              <Button size="large" onClick={() => setBookingModalVisible(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default VenueDetailPage
