import axios from 'axios'
import { Message } from 'element-ui'
import store from '@/store'
import router from '@/router'

const api = axios.create({
  baseURL: process.env.VUE_APP_API_URL || '/api',
  timeout: 15000
})

api.interceptors.request.use(config => {
  const token = store.state.token
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

let isRedirecting = false

api.interceptors.response.use(
  res => {
    if (res.data.code === 200) return res.data
    Message.error(res.data.message || '请求失败')
    return Promise.resolve({ _error: true, code: res.data.code, message: res.data.message, data: { records: [], total: 0 } })
  },
  err => {
    if (err.response && err.response.status === 401) {
      store.commit('LOGOUT')
      if (!isRedirecting && router.currentRoute.path !== '/login') {
        isRedirecting = true
        router.replace('/login').catch(() => {}).finally(() => { isRedirecting = false })
        Message.error('登录已过期，请重新登录')
      }
    } else if (err.response && err.response.status === 429) {
      Message.warning(err.response.data?.message || '请求过于频繁，请稍后再试')
    } else {
      Message.error(err.response?.data?.message || '网络错误')
    }
    return Promise.resolve({ _error: true, data: { records: [], total: 0 } })
  }
)

export default {
  // Auth
  login: data => api.post('/auth/login', data),
  loginByPhone: data => api.post('/auth/login/phone', data),
  register: data => api.post('/auth/register', data),
  registerByPhone: data => api.post('/auth/register/phone', data),
  sendSmsCode: data => api.post('/auth/sms/send', data),
  resetPassword: data => api.post('/auth/resetPassword', data),
  // User
  getUserInfo: () => api.get('/user/info'),
  updateUserInfo: data => api.put('/user/info', data),
  updatePassword: data => api.put('/user/password', data),
  sign: () => api.post('/user/sign'),
  getPointRecords: params => api.get('/user/points', { params }),
  getExpiringPoints: () => api.get('/user/points/expiring'),
  extendPointExpiry: () => api.post('/user/points/extend'),
  getProfileCompletion: () => api.get('/user/profile/completion'),
  getLevelPrivileges: () => api.get('/user/level/privileges'),
  claimMonthlySubsidy: () => api.post('/user/subsidy/claim'),
  // Product
  getProducts: params => api.get('/product/list', { params }),
  getProductDetail: id => api.get(`/product/detail/${id}`),
  searchProducts: params => api.get('/product/search', { params }),
  getSearchHistory: () => api.get('/product/search/history'),
  clearSearchHistory: () => api.delete('/product/search/history'),
  getSearchSuggestions: keyword => api.get('/product/search/suggest', { params: { keyword } }),
  getCategories: () => api.get('/product/category'),
  toggleFavorite: productId => api.post('/product/favorite', null, { params: { productId } }),
  getFavorites: params => api.get('/product/favorites', { params }),
  getComments: (productId, params) => api.get(`/product/comments/${productId}`, { params }),
  // Cart
  getCart: () => api.get('/cart/list'),
  addToCart: data => api.post('/cart/add', data),
  updateCart: data => api.put('/cart/update', data),
  deleteCart: data => api.delete('/cart/delete', { data }),
  checkAllCart: checked => api.put('/cart/checkAll', null, { params: { checked } }),
  // Order
  createOrder: data => api.post('/order/create', data),
  getOrders: params => api.get('/order/list', { params }),
  getOrderDetail: id => api.get(`/order/${id}`),
  cancelOrder: id => api.put(`/order/cancel/${id}`),
  confirmOrder: id => api.put(`/order/confirm/${id}`),
  applyAfterSale: data => api.post('/order/after-sale', data),
  addComment: data => api.post('/order/comment', data),
  // Address
  getAddresses: () => api.get('/address/list'),
  saveAddress: data => api.post('/address/save', data),
  deleteAddress: id => api.delete(`/address/${id}`),
  // Game
  getWheelInfo: () => api.get('/game/wheel/info'),
  playWheel: () => api.post('/game/wheel/play'),
  shareForExtraTimes: () => api.post('/game/wheel/share'),
  playWheelMonthlyFree: () => api.post('/game/wheel/monthly-free'),
  playScratch: () => api.post('/game/scratch/play'),
  getGameRecords: params => api.get('/game/records', { params }),
  // Task
  getTasks: params => api.get('/task/list', { params }),
  claimTask: taskId => api.post(`/task/claim/${taskId}`),
  // Message
  getMessages: params => api.get('/message/list', { params }),
  markRead: id => api.put(`/message/read/${id}`),
  markAllRead: () => api.put('/message/readAll'),
  getUnreadCount: () => api.get('/message/unread'),
  // Share
  submitShare: data => api.post('/share/submit', data),
  getShares: params => api.get('/share/list', { params }),
  // Help
  createHelp: () => api.post('/help/create'),
  getHelpList: () => api.get('/help/list'),
  getHelpDetail: helpCode => api.get(`/help/detail/${helpCode}`),
  assist: helpCode => api.post(`/help/assist/${helpCode}`),
  // Seckill
  getSeckills: () => api.get('/seckill/list'),
  seckillExchange: data => api.post('/seckill/exchange', data),
  // Rank
  getPointsRank: () => api.get('/rank/points'),
  getExchangeRank: () => api.get('/rank/exchange'),
  // File
  uploadFile: file => {
    const fd = new FormData()
    fd.append('file', file)
    return api.post('/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' }, timeout: 30000 })
  }
}
