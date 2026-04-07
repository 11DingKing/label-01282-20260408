import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './styles/global.scss'
import App from './App.vue'
import router from './router'
import store from './store'

Vue.use(ElementUI, { size: 'medium' })
Vue.config.productionTip = false

Vue.filter('formatTime', val => {
  if (!val) return ''
  return val.replace('T', ' ').replace(/\.\d+$/, '').substring(0, 19)
})

new Vue({ router, store, render: h => h(App) }).$mount('#app')
