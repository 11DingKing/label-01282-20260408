import Vue from 'vue'
import Vuex from 'vuex'
Vue.use(Vuex)
export default new Vuex.Store({
  state: {
    token: localStorage.getItem('admin_token') || '',
    user: JSON.parse(localStorage.getItem('admin_user') || 'null')
  },
  mutations: {
    SET_AUTH(state, { token, user }) { state.token = token; state.user = user; localStorage.setItem('admin_token', token); localStorage.setItem('admin_user', JSON.stringify(user)) },
    LOGOUT(state) { state.token = ''; state.user = null; localStorage.removeItem('admin_token'); localStorage.removeItem('admin_user') }
  },
  getters: { isLoggedIn: state => !!state.token }
})
