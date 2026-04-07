import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'
Vue.use(VueRouter)

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue') },
  { path: '/', component: () => import('@/views/Layout.vue'), meta: { auth: true }, children: [
    { path: '', redirect: 'dashboard' },
    { path: 'dashboard', component: () => import('@/views/Dashboard.vue') },
    { path: 'users', component: () => import('@/views/Users.vue') },
    { path: 'products', component: () => import('@/views/Products.vue') },
    { path: 'orders', component: () => import('@/views/AdminOrders.vue') },
    { path: 'games', component: () => import('@/views/Games.vue') },
    { path: 'tasks', component: () => import('@/views/AdminTasks.vue') },
    { path: 'shares', component: () => import('@/views/Shares.vue') },
    { path: 'aftersales', component: () => import('@/views/AfterSales.vue') },
    { path: 'point-config', component: () => import('@/views/PointConfig.vue') }
  ]}
]

const router = new VueRouter({ routes })
router.beforeEach((to, from, next) => {
  if (to.meta.auth && !store.getters.isLoggedIn) next('/login')
  else next()
})
export default router
