import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/seats' },
  {
    path: '/seats',
    name: 'seats',
    component: () => import('../views/SeatReservation.vue'),
    meta: { title: '座位预约' }
  },
  {
    path: '/my',
    name: 'my',
    component: () => import('../views/MyReservations.vue'),
    meta: { title: '我的预约' }
  }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
