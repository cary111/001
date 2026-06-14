import { createRouter, createWebHistory } from 'vue-router'
import DroneManagement from '../views/DroneManagement.vue'

const routes = [
  {
    path: '/',
    redirect: '/drones'
  },
  {
    path: '/drones',
    name: 'DroneManagement',
    component: DroneManagement
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router