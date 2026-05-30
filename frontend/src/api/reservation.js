import http from './http'

// 座位列表
export const fetchSeats = () => http.get('/seats')

// 创建预约
export const createReservation = (payload) => http.post('/reservations', payload)

// 获取“我”的预约列表
export const fetchMyReservations = (userId = 1) =>
  http.get('/reservations/me', { params: { userId } })

// 取消预约
export const cancelReservation = (id) => http.post(`/reservations/${id}/cancel`)

// 签到
export const checkInReservation = (id) => http.post(`/reservations/${id}/checkin`)

// 评价
export const rateReservation = (id, payload) =>
  http.post(`/reservations/${id}/rate`, payload)
