<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-left">
        <div class="brand">
          <span class="brand-icon">🎁</span>
          <h1>积分福利商城</h1>
          <p>赚积分 · 玩游戏 · 享特权 · 兑好物</p>
        </div>
      </div>
      <div class="login-right">
        <h2>用户登录</h2>
        <el-form :model="form" :rules="rules" ref="form" @submit.native.prevent="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" prefix-icon="el-icon-user" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" prefix-icon="el-icon-lock" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="rememberMe">记住登录</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleLogin" style="width:100%" round>登 录</el-button>
          </el-form-item>
        </el-form>
        <div class="login-footer">
          还没有账号？<router-link to="/register">立即注册</router-link>
          <span class="divider">|</span>
          <router-link to="/forgot-password">忘记密码</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      loading: false,
      rememberMe: false,
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    const saved = localStorage.getItem('rememberLogin')
    if (saved) {
      try {
        const data = JSON.parse(saved)
        this.form.username = data.username || ''
        this.form.password = data.password || ''
        this.rememberMe = true
      } catch (e) { /* ignore */ }
    }
  },
  methods: {
    handleLogin() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await api.login(this.form)
          if (res._error) return
          this.$store.commit('SET_AUTH', res.data)
          if (this.rememberMe) {
            localStorage.setItem('rememberLogin', JSON.stringify({ username: this.form.username, password: this.form.password }))
          } else {
            localStorage.removeItem('rememberLogin')
          }
          this.$message.success('登录成功')
          this.$router.push(this.$route.query.redirect || '/')
        } catch (e) { /* ignore */ } finally { this.loading = false }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1A1A2E 0%, #2D2D44 50%, #1A1A2E 100%);
  position: relative;
  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background: radial-gradient(circle at 30% 40%, rgba(255,80,0,.15) 0%, transparent 50%),
                radial-gradient(circle at 70% 60%, rgba(255,153,0,.1) 0%, transparent 50%);
  }
}
.login-box {
  display: flex;
  width: 860px;
  min-height: 520px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 24px 64px rgba(0,0,0,.3);
  position: relative;
  z-index: 1;
}
.login-left {
  flex: 1;
  background: linear-gradient(135deg, #ff9900, #ffb84d);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}
.brand {
  text-align: center;
  color: #fff;
}
.brand-icon {
  font-size: 64px;
  display: block;
  margin-bottom: 16px;
}
.brand h1 {
  font-size: 28px;
  margin-bottom: 10px;
  font-weight: 700;
}
.brand p {
  opacity: .85;
  font-size: 14px;
}
.login-right {
  flex: 1;
  padding: 44px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.login-right h2 {
  font-size: 24px;
  margin-bottom: 28px;
  color: #333;
  font-weight: 700;
}
.login-footer {
  text-align: center;
  margin-top: 18px;
  color: #999;
  .divider {
    margin: 0 8px;
    color: #ddd;
  }
  a {
    color: #ff9900;
    font-weight: 500;
  }
}
</style>
