export interface Venue {
  id: number
  name: string
  type: VenueType
  location: string
  capacity: number
  facilities: string[]
  images: string[]
  hourlyFee: number
  status: VenueStatus
  openTime: string
  closeTime: string
  contactName: string
  contactPhone: string
  usageRate?: number
}

export enum VenueType {
  HALL = 'HALL',
  MEETING_ROOM = 'MEETING_ROOM',
  OUTDOOR_FIELD = 'OUTDOOR_FIELD',
  SPORTS_COURT = 'SPORTS_COURT',
  KITCHEN = 'KITCHEN',
  GARDEN = 'GARDEN',
}

export const VenueTypeLabels: Record<VenueType, string> = {
  [VenueType.HALL]: '多功能厅',
  [VenueType.MEETING_ROOM]: '会议室',
  [VenueType.OUTDOOR_FIELD]: '户外场地',
  [VenueType.SPORTS_COURT]: '运动球场',
  [VenueType.KITCHEN]: '共享厨房',
  [VenueType.GARDEN]: '花园露台',
}

export enum VenueStatus {
  AVAILABLE = 'AVAILABLE',
  MAINTENANCE = 'MAINTENANCE',
  CLOSED = 'CLOSED',
}

export const VenueStatusLabels: Record<VenueStatus, string> = {
  [VenueStatus.AVAILABLE]: '可预约',
  [VenueStatus.MAINTENANCE]: '维护中',
  [VenueStatus.CLOSED]: '已关闭',
}

export interface VenueBooking {
  id: number
  venueId: number
  venueName?: string
  bookerId: number
  purpose: string
  startTime: string
  endTime: string
  attendeeCount: number
  status: VenueBookingStatus
  fee: number
  paidAt?: string
  createdAt: string
  canCancel?: boolean
}

export enum VenueBookingStatus {
  PENDING = 'PENDING',
  CONFIRMED = 'CONFIRMED',
  CANCELLED = 'CANCELLED',
  COMPLETED = 'COMPLETED',
  NO_SHOW = 'NO_SHOW',
}

export const VenueBookingStatusLabels: Record<VenueBookingStatus, string> = {
  [VenueBookingStatus.PENDING]: '待确认',
  [VenueBookingStatus.CONFIRMED]: '已确认',
  [VenueBookingStatus.CANCELLED]: '已取消',
  [VenueBookingStatus.COMPLETED]: '已完成',
  [VenueBookingStatus.NO_SHOW]: '未到场',
}

export interface Activity {
  id: number
  title: string
  description: string
  category: ActivityCategory
  coverImage: string
  venueId: number
  venueName?: string
  startTime: string
  endTime: string
  maxParticipants: number
  currentParticipants: number
  organizerId: number
  organizerType: OrganizerType
  status: ActivityStatus
  tags: string[]
  createdAt: string
  canRegister?: boolean
  hasRegistered?: boolean
  timeLeftSeconds?: number
}

export enum ActivityCategory {
  CULTURAL = 'CULTURAL',
  SPORTS = 'SPORTS',
  EDUCATIONAL = 'EDUCATIONAL',
  SOCIAL = 'SOCIAL',
  VOLUNTEER = 'VOLUNTEER',
  CHILDREN = 'CHILDREN',
  SENIOR = 'SENIOR',
}

export const ActivityCategoryLabels: Record<ActivityCategory, string> = {
  [ActivityCategory.CULTURAL]: '文化艺术',
  [ActivityCategory.SPORTS]: '体育运动',
  [ActivityCategory.EDUCATIONAL]: '教育培训',
  [ActivityCategory.SOCIAL]: '社交联谊',
  [ActivityCategory.VOLUNTEER]: '志愿服务',
  [ActivityCategory.CHILDREN]: '儿童活动',
  [ActivityCategory.SENIOR]: '老年活动',
}

export enum ActivityStatus {
  DRAFT = 'DRAFT',
  PUBLISHED = 'PUBLISHED',
  REGISTRATION_OPEN = 'REGISTRATION_OPEN',
  ONGOING = 'ONGOING',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED',
}

export const ActivityStatusLabels: Record<ActivityStatus, string> = {
  [ActivityStatus.DRAFT]: '草稿',
  [ActivityStatus.PUBLISHED]: '已发布',
  [ActivityStatus.REGISTRATION_OPEN]: '报名中',
  [ActivityStatus.ONGOING]: '进行中',
  [ActivityStatus.COMPLETED]: '已完成',
  [ActivityStatus.CANCELLED]: '已取消',
}

export enum OrganizerType {
  COMMUNITY = 'COMMUNITY',
  RESIDENT = 'RESIDENT',
  MERCHANT = 'MERCHANT',
}

export const OrganizerTypeLabels: Record<OrganizerType, string> = {
  [OrganizerType.COMMUNITY]: '社区居委会',
  [OrganizerType.RESIDENT]: '居民发起',
  [OrganizerType.MERCHANT]: '商家合作',
}

export interface ActivityRegistration {
  id: number
  activityId: number
  activityTitle?: string
  userId: number
  userName?: string
  userPhone?: string
  participants: number
  status: ActivityRegistrationStatus
  registeredAt: string
  checkInAt?: string
}

export enum ActivityRegistrationStatus {
  REGISTERED = 'REGISTERED',
  CHECKED_IN = 'CHECKED_IN',
  CANCELLED = 'CANCELLED',
}

export const ActivityRegistrationStatusLabels: Record<ActivityRegistrationStatus, string> = {
  [ActivityRegistrationStatus.REGISTERED]: '已报名',
  [ActivityRegistrationStatus.CHECKED_IN]: '已签到',
  [ActivityRegistrationStatus.CANCELLED]: '已取消',
}

export interface Announcement {
  id: number
  title: string
  content: string
  targetScope: TargetScope
  targetId?: number
  publishedAt: string
  expiresAt?: string
}

export enum TargetScope {
  ALL = 'ALL',
  SPECIFIC_VENUE = 'SPECIFIC_VENUE',
  SPECIFIC_ACTIVITY = 'SPECIFIC_ACTIVITY',
}

export interface TimeSlot {
  startTime: string
  endTime: string
  status: TimeSlotStatus
  bookingId?: number
}

export enum TimeSlotStatus {
  AVAILABLE = 'AVAILABLE',
  BOOKED = 'BOOKED',
  UNAVAILABLE = 'UNAVAILABLE',
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface VenueAvailability {
  venueId: number
  date: string
  timeSlots: TimeSlot[]
}

export interface Statistics {
  totalVenues: number
  totalBookings: number
  totalActivities: number
  totalRegistrations: number
  verifiedMembers: number
}
