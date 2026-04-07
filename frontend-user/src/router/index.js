import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'
Vue.use(VueRouter)

// 抑制 NavigationDuplicated 错误
const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => {
    if (err && err.name !== 'NavigationDuplicated') throw err
  })
}
const originalReplace = VueRouter.prototype.replace
VueRouter.prototype.replace = function replace(location) {
  return originalReplace.call(this, location).catch(err => {
    if (err && err.name !== 'NavigationDuplicated') throw err
  })
}

const routes = [
  { path: '/', name: 'Home', component: () => import('@/views/Home.vue') },
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('@/views/Register.vue') },
  { path: '/forgot-password', name: 'ForgotPassword', component: () => import('@/views/ForgotPassword.vue') },
  { path: '/product/:id', name: 'ProductDetail', component: () => import('@/views/ProductDetail.vue') },
  { path: '/search', name: 'Search', component: () => import('@/views/Search.vue') },
  { path: '/category', name: 'Category', component: () => import('@/views/Category.vue') },
  { path: '/cart', name: 'Cart', component: () => import('@/views/Cart.vue'), meta: { auth: true } },
  { path: '/order/confirm', name: 'OrderConfirm', component: () => import('@/views/OrderConfirm.vue'), meta: { auth: true } },
  { path: '/orders', name: 'Orders', component: () => import('@/views/Orders.vue'), meta: { auth: true } },
  { path: '/order/:id', name: 'OrderDetail', component: () => import('@/views/OrderDetail.vue'), meta: { auth: true } },
  { path: '/user', name: 'User', component: () => import('@/views/User.vue'), meta: { auth: true } },
  { path: '/points', name: 'Points', component: () => import('@/views/Points.vue'), meta: { auth: true } },
  { path: '/points/rules', name: 'PointsRules', component: () => import('@/views/PointsRules.vue') },
  { path: '/exchange/guide', name: 'ExchangeGuide', component: () => import('@/views/ExchangeGuide.vue') },
  { path: '/after-sale/policy', name: 'AfterSalePolicy', component: () => import('@/views/AfterSalePolicy.vue') },
  { path: '/game', name: 'Game', component: () => import('@/views/Game.vue'), meta: { auth: true } },
  { path: '/tasks', name: 'Tasks', component: () => import('@/views/Tasks.vue'), meta: { auth: true } },
  { path: '/messages', name: 'Messages', component: () => import('@/views/Messages.vue'), meta: { auth: true } },
  { path: '/address', name: 'Address', component: () => import('@/views/Address.vue'), meta: { auth: true } },
  { path: '/seckill', name: 'Seckill', component: () => import('@/views/Seckill.vue') },
  { path: '/rank', name: 'Rank', component: () => import('@/views/Rank.vue') },
  { path: '/favorites', name: 'Favorites', component: () => import('@/views/Favorites.vue'), meta: { auth: true } },
  { path: '/shares', name: 'Shares', component: () => import('@/views/Shares.vue') },
  { path: '/share/post', name: 'SharePost', component: () => import('@/views/SharePost.vue'), meta: { auth: true } },
  { path: '/help', name: 'Help', component: () => import('@/views/Help.vue'), meta: { auth: true } },
  { path: '/help/assist/:helpCode', name: 'HelpAssist', component: () => import('@/views/HelpAssist.vue') }
]

const router = new VueRouter({ routes, scrollBehavior() { return { x: 0, y: 0 } } })

router.afterEach(() => {
  window.scrollTo(0, 0)
})

router.beforeEach((to, from, next) => {
  if (to.meta.auth && !store.getters.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
