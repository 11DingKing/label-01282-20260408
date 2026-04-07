import Vue from 'vue'
import Vuex from 'vuex'
Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    token: localStorage.getItem('pm_token') || '',
    user: JSON.parse(localStorage.getItem('pm_user') || 'null'),
    cartCount: 0
  },
  mutations: {
    SET_AUTH(state, { token, user }) {
      state.token = token
      state.user = user
      localStorage.setItem('pm_token', token)
      localStorage.setItem('pm_user', JSON.stringify(user))
    },
    SET_USER(state, user) {
      state.user = user
      localStorage.setItem('pm_user', JSON.stringify(user))
    },
    LOGOUT(state) {
      state.token = ''
      state.user = null
      state.cartCount = 0
      localStorage.removeItem('pm_token')
      localStorage.removeItem('pm_user')
    },
    SET_CART_COUNT(state, count) {
      state.cartCount = count
    }
  },
  getters: {
    isLoggedIn: state => !!state.token,
    userLevel: state => state.user ? state.user.level : 1,
    userPoints: state => state.user ? state.user.points : 0
  }
})
