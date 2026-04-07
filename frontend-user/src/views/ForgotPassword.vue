<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-left"><div class="brand"><span class="brand-icon">🔑</span><h1>找回密码</h1><p>通过手机号验证重置密码</p></div></div>
      <div class="login-right">
        <h2>找回密码</h2>
        <el-form :model="form" :rules="rules" ref="form">
          <el-form-item prop="phone"><el-input v-model="form.phone" prefix-icon="el-icon-phone" placeholder="请输入注册手机号" /></el-form-item>
          <el-form-item prop="code">
            <div style="display:flex;gap:8px">
              <el-input v-model="form.code" prefix-icon="el-icon-message" placeholder="请输入验证码" style="flex:1" />
              <el-button :disabled="countdown > 0" @click="sendCode">{{ countdown > 0 ? countdown + 's' : '获取验证码' }}</el-button>
            </div>
          </el-form-item>
          <el-form-item prop="newPassword"><el-input v-model="form.newPassword" type="password" prefix-icon="el-icon-lock" placeholder="请输入新密码" show-password /></el-form-item>
          <el-form-item><el-button type="primary" :loading="loading" @click="handleReset" style="width:100%">重置密码</el-button></el-form-item>
        </el-form>
        <div class="login-footer"><router-link to="/login">返回登录</router-link></div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      loading: false, countdown: 0,
      form: { phone: '', code: '', newPassword: '' },
      rules: {
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
        code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
        newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '至少6个字符', trigger: 'blur' }]
      }
    }
  },
  methods: {
    async sendCode() {
      if (!this.form.phone || !/^1[3-9]\d{9}$/.test(this.form.phone)) return this.$message.warning('请输入正确的手机号')
      try {
        const res = await api.sendSmsCode({ phone: this.form.phone })
        this.$message.success('验证码已发送: ' + res.data)
        this.countdown = 60
        const timer = setInterval(() => { this.countdown--; if (this.countdown <= 0) clearInterval(timer) }, 1000)
      } catch (e) {}
    },
    handleReset() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          await api.resetPassword(this.form)
          this.$message.success('密码重置成功，请使用新密码登录')
          this.$router.push('/login')
        } finally { this.loading = false }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #FF9900 0%, #FF9900 100%); }
.login-box { display: flex; width: 800px; min-height: 460px; background: #fff; border-radius: 12px; overflow: hidden; box-shadow: 0 20px 60px rgba(0,0,0,.2); }
.login-left { flex: 1; background: linear-gradient(135deg, #FF9900, #ff7a33); display: flex; align-items: center; justify-content: center; padding: 40px; }
.brand { text-align: center; color: #fff; } .brand-icon { font-size: 64px; display: block; margin-bottom: 16px; }
.brand h1 { font-size: 28px; margin-bottom: 8px; } .brand p { opacity: .9; font-size: 14px; }
.login-right { flex: 1; padding: 48px 40px; display: flex; flex-direction: column; justify-content: center; }
.login-right h2 { font-size: 24px; margin-bottom: 32px; color: #333; }
.login-footer { text-align: center; margin-top: 16px; color: #999; a { color: $primary-color; } }
</style>
