<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-left">
        <div class="brand">
          <span class="brand-icon">🎁</span>
          <h1>积分福利商城</h1>
          <p>注册即送积分，开启兑换之旅</p>
        </div>
      </div>
      <div class="login-right">
        <h2>用户注册</h2>
        <el-tabs v-model="regType">
          <el-tab-pane label="账号注册" name="account">
            <el-form :model="form" :rules="rules" ref="form">
              <el-form-item prop="username"><el-input v-model="form.username" prefix-icon="el-icon-user" placeholder="请输入用户名" /></el-form-item>
              <el-form-item prop="password"><el-input v-model="form.password" type="password" prefix-icon="el-icon-lock" placeholder="请输入密码" show-password /></el-form-item>
              <el-form-item prop="phone"><el-input v-model="form.phone" prefix-icon="el-icon-phone" placeholder="请输入手机号(选填)" /></el-form-item>
              <el-form-item><el-input v-model="form.inviteCode" prefix-icon="el-icon-present" placeholder="邀请码(选填，双方各得300积分)" /></el-form-item>
              <el-form-item><el-button type="primary" :loading="loading" @click="handleRegister" style="width:100%" round>注 册</el-button></el-form-item>
            </el-form>
          </el-tab-pane>
          <el-tab-pane label="手机号注册" name="phone">
            <el-form :model="phoneForm" :rules="phoneRules" ref="phoneForm">
              <el-form-item prop="phone"><el-input v-model="phoneForm.phone" prefix-icon="el-icon-phone" placeholder="请输入手机号" /></el-form-item>
              <el-form-item prop="code">
                <div style="display:flex;gap:8px">
                  <el-input v-model="phoneForm.code" prefix-icon="el-icon-message" placeholder="请输入验证码" style="flex:1" />
                  <el-button :disabled="countdown > 0" @click="sendCode">{{ countdown > 0 ? countdown + 's' : '获取验证码' }}</el-button>
                </div>
              </el-form-item>
              <el-form-item><el-input v-model="phoneForm.inviteCode" prefix-icon="el-icon-present" placeholder="邀请码(选填)" /></el-form-item>
              <el-form-item><el-button type="primary" :loading="loading" @click="handlePhoneRegister" style="width:100%" round>注 册</el-button></el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
        <div class="login-footer">已有账号？<router-link to="/login">立即登录</router-link></div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      regType: 'account', loading: false, countdown: 0,
      form: { username: '', password: '', phone: '', inviteCode: '' },
      phoneForm: { phone: '', code: '', inviteCode: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 3, max: 20, message: '3-20个字符', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '至少6个字符', trigger: 'blur' }]
      },
      phoneRules: {
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
        code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
      }
    }
  },
  methods: {
    handleRegister() { this.$refs.form.validate(async valid => { if (!valid) return; this.loading = true; try { const res = await api.register(this.form); if (res._error) return; this.$store.commit('SET_AUTH', res.data); this.$message.success('注册成功'); this.$router.push('/') } finally { this.loading = false } }) },
    async sendCode() { if (!this.phoneForm.phone || !/^1[3-9]\d{9}$/.test(this.phoneForm.phone)) return this.$message.warning('请输入正确的手机号'); try { const res = await api.sendSmsCode({ phone: this.phoneForm.phone }); if (res._error) return; this.$message.success('验证码已发送: ' + res.data); this.countdown = 60; const timer = setInterval(() => { this.countdown--; if (this.countdown <= 0) clearInterval(timer) }, 1000) } catch (e) {} },
    handlePhoneRegister() { this.$refs.phoneForm.validate(async valid => { if (!valid) return; this.loading = true; try { const res = await api.registerByPhone(this.phoneForm); if (res._error) return; this.$store.commit('SET_AUTH', res.data); this.$message.success('注册成功'); this.$router.push('/') } finally { this.loading = false } }) }
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #1A1A2E 0%, #2D2D44 50%, #1A1A2E 100%);
  position: relative;
  &::before {
    content: ''; position: absolute; inset: 0;
    background: radial-gradient(circle at 30% 40%, rgba(255,80,0,.15) 0%, transparent 50%),
                radial-gradient(circle at 70% 60%, rgba(255,153,0,.1) 0%, transparent 50%);
  }
}
.login-box {
  display: flex; width: 860px; min-height: 540px; background: $card-bg;
  border-radius: $radius-lg; overflow: hidden; box-shadow: 0 24px 64px rgba(0,0,0,.3);
  position: relative; z-index: 1;
}
.login-left {
  flex: 1; background: linear-gradient(135deg, $primary-color, $primary-light);
  display: flex; align-items: center; justify-content: center; padding: 40px;
}
.brand { text-align: center; color: #fff; }
.brand-icon { font-size: 64px; display: block; margin-bottom: 16px; }
.brand h1 { font-size: 28px; margin-bottom: 10px; font-weight: 700; }
.brand p { opacity: .85; font-size: 14px; }
.login-right { flex: 1; padding: 44px; display: flex; flex-direction: column; justify-content: center; }
.login-right h2 { font-size: 24px; margin-bottom: 20px; color: $text-primary; font-weight: 700; }
.login-footer { text-align: center; margin-top: 14px; color: $text-light; a { color: $primary-color; font-weight: 500; } }
</style>
