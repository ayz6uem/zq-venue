import { useState, useEffect } from 'react'
import {
  Card,
  Row,
  Col,
  Tag,
  Button,
  Input,
  Select,
  Pagination,
  Empty,
  Image,
  Typography,
  Space,
  Badge,
} from 'antd'
import {
  EnvironmentOutlined,
  UserOutlined,
  ClockCircleOutlined,
  SafetyOutlined,
  DollarOutlined,
  SearchOutlined,
} from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { venueApi } from '@/services/api'
import { VenueStatusLabels, VenueTypeLabels, VenueStatus } from '@/types'
import type { Venue } from '@/types'

const { Title, Text } = Typography
const { Search } = Input
const { Option } = Select

const VenueListPage = () => {
  const navigate = useNavigate()
  const [venues, setVenues] = useState<Venue[]>([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({
    current: 1,
    pageSize: 12,
    total: 0,
  })
  const [searchText, setSearchText] = useState('')
  const [filterType, setFilterType] = useState<string>('')
  const [filterStatus, setFilterStatus] = useState<string>('')

  const fetchVenues = async () => {
    setLoading(true)
    try {
      const result = await venueApi.getList({
        pageNum: pagination.current,
        pageSize: pagination.pageSize,
        type: filterType || undefined,
        status: filterStatus || undefined,
      })
      setVenues(result.records)
      setPagination((prev) => ({
        ...prev,
        total: result.total,
      }))
    } catch (error) {
      console.error('获取场地列表失败:', error)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchVenues()
  }, [pagination.current, pagination.pageSize, filterType, filterStatus])

  const handleSearch = (value: string) => {
    setSearchText(value)
    setPagination((prev) => ({ ...prev, current: 1 }))
  }

  const handleTypeChange = (value: string) => {
    setFilterType(value)
    setPagination((prev) => ({ ...prev, current: 1 }))
  }

  const handleStatusChange = (value: string) => {
    setFilterStatus(value)
    setPagination((prev) => ({ ...prev, current: 1 }))
  }

  const getStatusBadge = (status: string) => {
    switch (status) {
      case VenueStatus.AVAILABLE:
        return <Badge status="success" text={VenueStatusLabels[status as VenueStatus]} />
      case VenueStatus.MAINTENANCE:
        return <Badge status="warning" text={VenueStatusLabels[status as VenueStatus]} />
      case VenueStatus.CLOSED:
        return <Badge status="error" text={VenueStatusLabels[status as VenueStatus]} />
      default:
        return <Badge status="default" text={status} />
    }
  }

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 24 }}>
        <Title level={2}>
          <EnvironmentOutlined style={{ marginRight: 8 }} />
          场地预约
        </Title>
        <Text type="secondary">选择合适的场地进行预约</Text>
      </div>

      {/* 搜索和筛选 */}
      <Card style={{ marginBottom: 24 }}>
        <Row gutter={[16, 16]} align="middle">
          <Col xs={24} sm={12} md={8}>
            <Search
              placeholder="搜索场地名称"
              allowClear
              enterButton={<SearchOutlined />}
              size="large"
              onSearch={handleSearch}
              onChange={(e) => setSearchText(e.target.value)}
            />
          </Col>
          <Col xs={24} sm={12} md={6}>
            <Select
              placeholder="场地类型"
              allowClear
              size="large"
              style={{ width: '100%' }}
              value={filterType || undefined}
              onChange={handleTypeChange}
            >
              {Object.entries(VenueTypeLabels).map(([key, label]) => (
                <Option key={key} value={key}>
                  {label}
                </Option>
              ))}
            </Select>
          </Col>
          <Col xs={24} sm={12} md={6}>
            <Select
              placeholder="场地状态"
              allowClear
              size="large"
              style={{ width: '100%' }}
              value={filterStatus || undefined}
              onChange={handleStatusChange}
            >
              {Object.entries(VenueStatusLabels).map(([key, label]) => (
                <Option key={key} value={key}>
                  {label}
                </Option>
              ))}
            </Select>
          </Col>
        </Row>
      </Card>

      {/* 场地列表 */}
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
      ) : venues.length === 0 ? (
        <Empty description="暂无场地" />
      ) : (
        <Row gutter={[16, 16]}>
          {venues.map((venue) => (
            <Col xs={24} sm={12} md={8} key={venue.id}>
              <Card
                hoverable
                cover={
                  venue.images && venue.images.length > 0 ? (
                    <Image
                      src={venue.images[0]}
                      alt={venue.name}
                      style={{ height: 200, objectFit: 'cover' }}
                      preview
                    />
                  ) : (
                    <div
                      style={{
                        height: 200,
                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        fontSize: 64,
                        color: '#fff',
                      }}
                    >
                      <EnvironmentOutlined />
                    </div>
                  )
                }
                actions={[
                  <Button
                    type="primary"
                    disabled={venue.status !== VenueStatus.AVAILABLE}
                    onClick={() => navigate(`/venues/${venue.id}`)}
                  >
                    {venue.status === VenueStatus.AVAILABLE ? '立即预约' : '暂不可用'}
                  </Button>,
                ]}
              >
                <Card.Meta
                  title={
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <span>{venue.name}</span>
                      {getStatusBadge(venue.status)}
                    </div>
                  }
                  description={
                    <Space direction="vertical" style={{ width: '100%', marginTop: 8 }}>
                      <Tag color="blue">
                        {VenueTypeLabels[venue.type as keyof typeof VenueTypeLabels] || venue.type}
                      </Tag>
                      <Space wrap>
                        <Text type="secondary">
                          <UserOutlined style={{ marginRight: 4 }} />
                          容量: {venue.capacity}人
                        </Text>
                        <Text type="secondary">
                          <DollarOutlined style={{ marginRight: 4 }} />
                          ¥{venue.hourlyFee}/小时
                        </Text>
                      </Space>
                      <Space wrap>
                        <Text type="secondary">
                          <ClockCircleOutlined style={{ marginRight: 4 }} />
                          {venue.openTime} - {venue.closeTime}
                        </Text>
                      </Space>
                      {venue.facilities && venue.facilities.length > 0 && (
                        <div>
                          <Text type="secondary" style={{ marginRight: 8 }}>
                            <SafetyOutlined style={{ marginRight: 4 }} />
                            设施:
                          </Text>
                          {venue.facilities.slice(0, 3).map((f, i) => (
                            <Tag key={i} size="small">
                              {f}
                            </Tag>
                          ))}
                          {venue.facilities.length > 3 && (
                            <Tag size="small">+{venue.facilities.length - 3}</Tag>
                          )}
                        </div>
                      )}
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

export default VenueListPage
