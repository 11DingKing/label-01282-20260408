<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <span class="login-icon">🎁</span>
        <h2>积分商城管理后台</h2>
        <p>请使用管理员账号登录</p>
      </div>
      <el-form :model="form" :rules="rules" ref="form" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" prefix-icon="el-icon-user" placeholder="管理员账号" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" prefix-icon="el-icon-lock" placeholder="密码" show-password size="large" @keyup.enter.native="login" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="login" class="login-btn">登 录</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="login-bg-decor"></div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      loading: false,
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  methods: {
    login() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await api.login(this.form)
          this.$store.commit('SET_AUTH', res.data)
          this.$router.push('/')
        } finally {
          this.loading = false
        }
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
  background: $admin-sidebar;
  position: relative;
  overflow: hidden;
}

.login-bg-decor {
  position: absolute;
  width: 600px;
  height: 600px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 153, 0, 0.15), transparent 70%);
  top: -200px;
  right: -100px;
  pointer-events: none;
}

.login-card {
  width: 420px;
  background: $admin-card;
  border-radius: $admin-radius-lg;
  box-shadow: $admin-shadow-lg;
  padding: 48px 40px 36px;
  position: relative;
  z-index: 1;
  animation: fadeInUp .5s $admin-ease;
}

.login-header {
  text-align: center;
  margin-bottom: 36px;
}
.login-icon { font-size: 48px; display: block; margin-bottom: 16px; }
.login-header h2 {
  font-size: 22px;
  font-weight: 700;
  color: $admin-text;
  margin-bottom: 8px;
  letter-spacing: -0.02em;
}
.login-header p { color: $admin-text-muted; font-size: 14px; }

.login-form {
  .el-form-item { margin-bottom: 20px; }
}

.login-btn {
  width: 100%;
  height: 44px !important;
  font-size: 15px !important;
  font-weight: 600 !important;
  border-radius: $admin-radius !important;
  letter-spacing: 0.05em;
}
</style>
