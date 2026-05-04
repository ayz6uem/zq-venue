import { useState, useEffect } from 'react'
import {
  Card,
  Table,
  Tag,
  Button,
  Typography,
  Space,
  Modal,
  Empty,
  message,
  Tabs,
  Descriptions,
  Divider,
} from 'antd'
import {
  CalendarOutlined,
  UserOutlined,
  ClockCircleOutlined,
  EnvironmentOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons'
import { bookingApi } from '@/services/api'
import { VenueBookingStatusLabels, VenueBookingStatus } from '@/types'
import type { VenueBooking } from '@/types'
import dayjs from 'dayjs'

const { Title, Text } = Typography
const { TabPane } = Tabs
const { confirm } = Modal

const MyBookingsPage = () => {
  const [bookings, setBookings] = useState<VenueBooking[]>([])
  const [loading, setLoading] = useState(false)
  const [activeTab, setActiveTab] = useState('all')
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [selectedBooking, setSelectedBooking] = useState<VenueBooking | null>(null)

  const fetchBookings = async () => {
    setLoading(true)
    try {
      const result = await bookingApi.getMyBookings({
        status: activeTab !== 'all' ? activeTab : undefined,
      })
      setBookings(result.records)
    } catch (error) {
      console.error('获取预约列表失败:', error)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchBookings()
  }, [activeTab])

  const handleCancelBooking = (booking: VenueBooking) => {
    confirm({
      title: '确认取消预约',
      icon: <ExclamationCircleOutlined />,
      content: '您确定要取消这个预约吗？取消后将无法恢复。',
      okText: '确认取消',
      okType: 'danger',
      cancelText: '再想想',
      onOk() {
        return bookingApi
          .cancel(booking.id)
          .then(() => {
            message.success('预约已取消')
            fetchBookings()
          })
          .catch((error) => {
            message.error(error.message || '取消失败')
          })
      },
    })
  }

  const getStatusTag = (status: string) => {
    let color = 'default'
    switch (status) {
      case VenueBookingStatus.PENDING:
        color = 'warning'
        break
      case VenueBookingStatus.CONFIRMED:
        color = 'success'
        break
      case VenueBookingStatus.CANCELLED:
        color = 'default'
        break
      case VenueBookingStatus.COMPLETED:
        color = 'blue'
        break
      case VenueBookingStatus.NO_SHOW:
        color = 'red'
        break
    }
    return <Tag color={color}>{VenueBookingStatusLabels[status as VenueBookingStatus]}</Tag>
  }

  const columns = [
    {
      title: '场地名称',
      dataIndex: 'venueName',
      key: 'venueName',
      render: (text: string, record: VenueBooking) => (
        <Space>
          <EnvironmentOutlined />
          {text || '场地'}
        </Space>
      ),
    },
    {
      title: '预约时间',
      key: 'time',
      render: (_: any, record: VenueBooking) => (
        <Space direction="vertical" size={0}>
          <Text>
            <CalendarOutlined style={{ marginRight: 4 }} />
            {dayjs(record.startTime).format('YYYY-MM-DD')}
          </Text>
          <Text type="secondary">
            <ClockCircleOutlined style={{ marginRight: 4 }} />
            {dayjs(record.startTime).format('HH:mm')} - {dayjs(record.endTime).format('HH:mm')}
          </Text>
        </Space>
      ),
    },
    {
      title: '预约用途',
      dataIndex: 'purpose',
      key: 'purpose',
      ellipsis: true,
    },
    {
      title: '参加人数',
      dataIndex: 'attendeeCount',
      key: 'attendeeCount',
      render: (count: number) => (
        <Text>
          <UserOutlined style={{ marginRight: 4 }} />
          {count}人
        </Text>
      ),
    },
    {
      title: '费用',
      dataIndex: 'fee',
      key: 'fee',
      render: (fee: number) => <Text strong>¥{fee}</Text>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: string) => getStatusTag(status),
    },
    {
      title: '操作',
      key: 'action',
      render: (_: any, record: VenueBooking) => (
        <Space>
          <Button type="link" onClick={() => showDetail(record)}>
            详情
          </Button>
          {record.canCancel && (
            <Button type="link" danger onClick={() => handleCancelBooking(record)}>
              取消
            </Button>
          )}
        </Space>
      ),
    },
  ]

  const showDetail = (booking: VenueBooking) => {
    setSelectedBooking(booking)
    setDetailModalVisible(true)
  }

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 24 }}>
        <Title level={2}>
          <CalendarOutlined style={{ marginRight: 8 }} />
          我的预约
        </Title>
        <Text type="secondary">查看和管理我的场地预约记录</Text>
      </div>

      <Card>
        <Tabs activeKey={activeTab} onChange={setActiveTab}>
          <TabPane tab="全部预约" key="all" />
          <TabPane tab="待确认" key={VenueBookingStatus.PENDING} />
          <TabPane tab="已确认" key={VenueBookingStatus.CONFIRMED} />
          <TabPane tab="已完成" key={VenueBookingStatus.COMPLETED} />
          <TabPane tab="已取消" key={VenueBookingStatus.CANCELLED} />
        </Tabs>

        {bookings.length === 0 ? (
          <Empty description="暂无预约记录" style={{ padding: 48 }} />
        ) : (
          <Table
            columns={columns}
            dataSource={bookings}
            rowKey="id"
            loading={loading}
            pagination={{
              showSizeChanger: true,
              showQuickJumper: true,
              showTotal: (total) => `共 ${total} 条记录`,
            }}
          />
        )}
      </Card>

      {/* 详情弹窗 */}
      <Modal
        title="预约详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setDetailModalVisible(false)}>
            关闭
          </Button>,
          selectedBooking?.canCancel && (
            <Button
              key="cancel"
              type="primary"
              danger
              onClick={() => {
                setDetailModalVisible(false)
                handleCancelBooking(selectedBooking)
              }}
            >
              取消预约
            </Button>
          ),
        ]}
        width={600}
      >
        {selectedBooking && (
          <div>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="场地名称" span={2}>
                {selectedBooking.venueName || '场地'}
              </Descriptions.Item>
              <Descriptions.Item label="预约日期">
                {dayjs(selectedBooking.startTime).format('YYYY-MM-DD')}
              </Descriptions.Item>
              <Descriptions.Item label="预约时段">
                {dayjs(selectedBooking.startTime).format('HH:mm')} -{' '}
                {dayjs(selectedBooking.endTime).format('HH:mm')}
              </Descriptions.Item>
              <Descriptions.Item label="预约用途" span={2}>
                {selectedBooking.purpose}
              </Descriptions.Item>
              <Descriptions.Item label="参加人数">
                {selectedBooking.attendeeCount}人
              </Descriptions.Item>
              <Descriptions.Item label="预约费用">
                <Text strong>¥{selectedBooking.fee}</Text>
              </Descriptions.Item>
              <Descriptions.Item label="预约状态">
                {getStatusTag(selectedBooking.status)}
              </Descriptions.Item>
              <Descriptions.Item label="创建时间">
                {dayjs(selectedBooking.createdAt).format('YYYY-MM-DD HH:mm')}
              </Descriptions.Item>
            </Descriptions>

            <Divider />

            <div style={{ padding: 16, background: '#fff7e6', borderRadius: 8 }}>
              <Text type="secondary">
                <ExclamationCircleOutlined style={{ marginRight: 4 }} />
                注意：预约时间前24小时可取消，24小时内不可取消
              </Text>
            </div>
          </div>
        )}
      </Modal>
    </div>
  )
}

export default MyBookingsPage
