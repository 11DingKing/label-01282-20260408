import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import App from './App.vue'
import router from './router'
import store from './store'
import './styles/global.scss'

Vue.use(ElementUI, { size: 'medium' })
Vue.config.productionTip = false

// 静默处理已由 toast 提示过的业务错误，避免 webpack overlay 弹出
window.addEventListener('unhandledrejection', e => { e.preventDefault() })

// 时间格式化
Vue.filter('formatTime', val => {
  if (!val) return ''
  return val.replace('T', ' ').replace(/\.\d+$/, '').substring(0, 19)
})

// 时间格式化
Vue.filter('formatTime', val => {
  if (!val) return ''
  return val.replace('T', ' ').replace(/\.\d+$/, '').substring(0, 19)
})

// 积分格式化
Vue.filter('points', val => {
  if (!val && val !== 0) return '0'
  return val.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
})

new Vue({ router, store, render: h => h(App) }).$mount('#app')
