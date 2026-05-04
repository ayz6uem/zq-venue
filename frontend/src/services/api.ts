import axios, { AxiosInstance, AxiosResponse } from 'axios'
import { message } from 'antd'
import type { ApiResponse, PageResult, Venue, VenueBooking, Activity, ActivityRegistration, Announcement, VenueAvailability, Statistics } from '@/types'

const axiosInstance: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

axiosInstance.interceptors.response.use(
  (response) => {
    const { data } = response
    if (data.code !== 200) {
      message.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message))
    }
    return response
  },
  (error) => {
    message.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

const request = async <T>(url: string, options?: any): Promise<T> => {
  const response: AxiosResponse<ApiResponse<T>> = await axiosInstance({
    url,
    ...options,
  })
  return response.data.data
}

export const venueApi = {
  getList: (params?: {
    pageNum?: number
    pageSize?: number
    type?: string
    status?: string
  }): Promise<PageResult<Venue>> => {
    return request<PageResult<Venue>>('/venues', {
      method: 'GET',
      params,
    })
  },

  getDetail: (id: number): Promise<Venue> => {
    return request<Venue>(`/venues/${id}`, {
      method: 'GET',
    })
  },

  getAvailability: (id: number, date?: string): Promise<VenueAvailability> => {
    return request<VenueAvailability>(`/venues/${id}/availability`, {
      method: 'GET',
      params: { date },
    })
  },

  create: (data: any): Promise<Venue> => {
    return request<Venue>('/venues', {
      method: 'POST',
      data,
    })
  },

  update: (id: number, data: any): Promise<Venue> => {
    return request<Venue>(`/venues/${id}`, {
      method: 'PUT',
      data,
    })
  },

  delete: (id: number): Promise<void> => {
    return request<void>(`/venues/${id}`, {
      method: 'DELETE',
    })
  },
}

export const bookingApi = {
  create: (data: any): Promise<VenueBooking> => {
    return request<VenueBooking>('/venue-bookings', {
      method: 'POST',
      data,
    })
  },

  getMyBookings: (params?: {
    pageNum?: number
    pageSize?: number
    status?: string
  }): Promise<PageResult<VenueBooking>> => {
    return request<PageResult<VenueBooking>>('/venue-bookings/mine', {
      method: 'GET',
      params,
    })
  },

  cancel: (id: number): Promise<VenueBooking> => {
    return request<VenueBooking>(`/venue-bookings/${id}/cancel`, {
      method: 'PUT',
    })
  },

  confirm: (id: number): Promise<VenueBooking> => {
    return request<VenueBooking>(`/venue-bookings/${id}/confirm`, {
      method: 'PUT',
    })
  },
}

export const activityApi = {
  getList: (params?: {
    pageNum?: number
    pageSize?: number
    category?: string
    status?: string
  }): Promise<PageResult<Activity>> => {
    return request<PageResult<Activity>>('/activities', {
      method: 'GET',
      params,
    })
  },

  getUpcoming: (limit?: number): Promise<Activity[]> => {
    return request<Activity[]>('/activities/upcoming', {
      method: 'GET',
      params: { limit },
    })
  },

  getDetail: (id: number): Promise<Activity> => {
    return request<Activity>(`/activities/${id}`, {
      method: 'GET',
    })
  },

  create: (data: any): Promise<Activity> => {
    return request<Activity>('/activities', {
      method: 'POST',
      data,
    })
  },

  update: (id: number, data: any): Promise<Activity> => {
    return request<Activity>(`/activities/${id}`, {
      method: 'PUT',
      data,
    })
  },

  cancel: (id: number): Promise<void> => {
    return request<void>(`/activities/${id}`, {
      method: 'DELETE',
    })
  },

  register: (id: number, participants: number): Promise<ActivityRegistration> => {
    return request<ActivityRegistration>(`/activities/${id}/register`, {
      method: 'POST',
      data: { participants },
    })
  },

  checkIn: (id: number, registrationId: number): Promise<ActivityRegistration> => {
    return request<ActivityRegistration>(`/activities/${id}/checkin`, {
      method: 'POST',
      data: { registrationId },
    })
  },

  getRegistrations: (id: number): Promise<ActivityRegistration[]> => {
    return request<ActivityRegistration[]>(`/activities/${id}/registrations`, {
      method: 'GET',
    })
  },

  exportRegistrations: (id: number): string => {
    return `/api/activities/${id}/registrations/export`
  },
}

export const announcementApi = {
  getList: (params?: {
    pageNum?: number
    pageSize?: number
  }): Promise<PageResult<Announcement>> => {
    return request<PageResult<Announcement>>('/announcements', {
      method: 'GET',
      params,
    })
  },

  getActive: (limit?: number): Promise<Announcement[]> => {
    return request<Announcement[]>('/announcements/active', {
      method: 'GET',
      params: { limit },
    })
  },

  getDetail: (id: number): Promise<Announcement> => {
    return request<Announcement>(`/announcements/${id}`, {
      method: 'GET',
    })
  },

  create: (data: any): Promise<Announcement> => {
    return request<Announcement>('/announcements', {
      method: 'POST',
      data,
    })
  },

  update: (id: number, data: any): Promise<Announcement> => {
    return request<Announcement>(`/announcements/${id}`, {
      method: 'PUT',
      data,
    })
  },

  delete: (id: number): Promise<void> => {
    return request<void>(`/announcements/${id}`, {
      method: 'DELETE',
    })
  },
}

export const statisticsApi = {
  getOverview: (): Promise<Statistics> => {
    return request<Statistics>('/stats/overview', {
      method: 'GET',
    })
  },

  getVenueUsage: (params?: {
    startDate?: string
    endDate?: string
  }): Promise<any[]> => {
    return request<any[]>('/stats/venue-usage', {
      method: 'GET',
      params,
    })
  },

  getActivityParticipation: (params?: {
    startDate?: string
    endDate?: string
  }): Promise<any> => {
    return request<any>('/stats/activity-participation', {
      method: 'GET',
      params,
    })
  },

  getActivityCategory: (): Promise<any[]> => {
    return request<any[]>('/stats/activity-category', {
      method: 'GET',
    })
  },

  getSatisfactionTrend: (months?: number): Promise<any[]> => {
    return request<any[]>('/stats/satisfaction-trend', {
      method: 'GET',
      params: { months },
    })
  },
}

export { axiosInstance }
