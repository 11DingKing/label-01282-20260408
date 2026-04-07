import axios from 'axios'
import { Message } from 'element-ui'
import store from '@/store'
import router from '@/router'

const api = axios.create({ baseURL: process.env.VUE_APP_API_URL || '/api', timeout: 15000 })
api.interceptors.request.use(config => { const token = store.state.token; if (token) config.headers.Authorization = `Bearer ${token}`; return config })
api.interceptors.response.use(
  res => { if (res.data.code === 200) return res.data; Message.error(res.data.message || '请求失败'); return Promise.reject(res.data) },
  err => { if (err.response && err.response.status === 401) { store.commit('LOGOUT'); router.push('/login') } else { Message.error(err.response?.data?.message || '网络错误') }; return Promise.reject(err) }
)

export default {
  login: data => api.post('/auth/admin/login', data),
  getDashboard: () => api.get('/admin/dashboard'),
  getUsers: params => api.get('/admin/users', { params }),
  adjustPoints: data => api.post('/admin/user/points', data),
  resetPassword: data => api.post('/admin/user/resetPassword', data),
  getProducts: params => api.get('/admin/products', { params }),
  saveProduct: data => api.post('/admin/product/save', data),
  toggleProductStatus: id => api.put(`/admin/product/status/${id}`),
  deleteProduct: id => api.delete(`/admin/product/${id}`),
  getCategories: () => api.get('/product/category'),
  saveCategory: data => api.post('/admin/category/save', data),
  getOrders: params => api.get('/admin/orders', { params }),
  shipOrder: data => api.post('/admin/order/ship', data),
  getAfterSales: params => api.get('/admin/afterSales', { params }),
  handleAfterSale: data => api.post('/admin/afterSale/handle', data),
  getPrizes: params => api.get('/admin/game/prizes', { params }),
  savePrize: data => api.post('/admin/game/prize/save', data),
  getTasks: params => api.get('/admin/tasks', { params }),
  saveTask: data => api.post('/admin/task/save', data),
  getShares: params => api.get('/admin/shares', { params }),
  auditShare: data => api.post('/admin/share/audit', data),
  getPointConfigs: () => api.get('/admin/point/configs'),
  updatePointConfig: data => api.post('/admin/point/config/update', data),
  monthlyLuckyDraw: () => api.post('/admin/lucky/draw'),
  checkExpiryWarnings: () => api.post('/admin/expiry/check'),
  uploadFile: file => {
    const fd = new FormData()
    fd.append('file', file)
    return api.post('/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' }, timeout: 30000 })
  }
}
