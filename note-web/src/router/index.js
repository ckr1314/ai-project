import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('../views/HomeView.vue')
  },
  {
    path: '/trash',
    name: 'trash',
    component: () => import('../views/TrashView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
