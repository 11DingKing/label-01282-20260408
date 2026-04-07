<template>
  <div class="container user-page" v-if="user">
    <div class="user-header-card">
      <div class="header-bg"></div>
      <div class="header-content">
        <div class="user-avatar" @click="!uploading && $refs.avatarInput.click()" :title="uploading ? '上传中...' : '点击更换头像'">
          <img v-if="showAvatar" :src="avatarUrl" @error="avatarError = true" />
          <div v-else class="text-avatar">{{ user.nickname ? user.nickname.charAt(0) : 'U' }}</div>
          <div class="level-badge">LV{{ user.level }}</div>
          <div class="avatar-overlay" :style="{ opacity: uploading ? 1 : '' }"><span>{{ uploading ? '⏳' : '📷' }}</span></div>
          <input ref="avatarInput" type="file" accept="image/*" style="display:none" @change="uploadAvatar" />
        </div>
        <div class="user-info">
          <h2>{{ user.nickname }}</h2>
          <p>{{ user.username }} | {{ user.phone || '未绑定手机' }}</p>
          <div class="points-display">
            <span class="big-points">{{ user.points | points }}</span>
            <span class="pts-label">可用积分</span>
          </div>
          <div class="level-progress">
            <span>累计积分: {{ user.totalPoints | points }}</span>
            <el-progress :percentage="levelProgress" :stroke-width="8" color="#ff9900" />
          </div>
        </div>
      </div>
    </div>

    <!-- 等级特权卡片 -->
    <div class="card" v-if="privileges">
      <h3>🏅 我的等级特权 (LV{{ user.level }})</h3>
      <div class="privilege-grid">
        <div class="privilege-item" :class="{ active: privileges.discount < 100 }">
          <span class="priv-icon">🏷️</span><span class="priv-name">兑换折扣</span>
          <span class="priv-val">{{ privileges.discount < 100 ? (privileges.discount / 10.0).toFixed(1) + '折' : '—' }}</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.signMultiplier > 1 }">
          <span class="priv-icon">📅</span><span class="priv-name">签到翻倍</span>
          <span class="priv-val">{{ privileges.signMultiplier > 1 ? privileges.signMultiplier + 'x' : '—' }}</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.wheelExtraTimes > 0 }">
          <span class="priv-icon">🎡</span><span class="priv-name">转盘加次</span>
          <span class="priv-val">{{ privileges.wheelExtraTimes > 0 ? '+' + privileges.wheelExtraTimes + '次' : '—' }}</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.newProductPriority }">
          <span class="priv-icon">✨</span><span class="priv-name">新品优先</span>
          <span class="priv-val">{{ privileges.newProductPriority ? '✓' : '—' }}</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.afterSaleAutoApprove }">
          <span class="priv-icon">🛡️</span><span class="priv-name">售后免审</span>
          <span class="priv-val">{{ privileges.afterSaleAutoApprove ? '✓' : '—' }}</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.pointExpireWarnDays > 7 }">
          <span class="priv-icon">⏰</span><span class="priv-name">过期预警</span>
          <span class="priv-val">{{ privileges.pointExpireWarnDays }}天</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.monthlySubsidy > 0 }">
          <span class="priv-icon">💰</span><span class="priv-name">每月补贴</span>
          <span class="priv-val">{{ privileges.monthlySubsidy > 0 ? privileges.monthlySubsidy + '分' : '—' }}</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.dedicatedService }">
          <span class="priv-icon">👩‍💼</span><span class="priv-name">专属客服</span>
          <span class="priv-val">{{ privileges.dedicatedService ? '✓' : '—' }}</span>
        </div>
        <div class="privilege-item" :class="{ active: privileges.freeShipping }">
          <span class="priv-icon">🚚</span><span class="priv-name">免运费</span>
          <span class="priv-val">{{ privileges.freeShipping ? '✓' : '—' }}</span>
        </div>
      </div>
      <div v-if="privileges.monthlySubsidy > 0" class="subsidy-area">
        <span>本月{{ privileges.monthlySubsidy }}积分补贴：</span>
        <el-button v-if="!privileges.subsidyClaimed" type="warning" size="small" @click="claimSubsidy" :loading="claimingSubsidy" round>立即领取</el-button>
        <el-tag v-else type="success" size="small">已领取 ✓</el-tag>
      </div>
      <div v-if="privileges.dedicatedService" class="dedicated-service">
        <span>👩‍💼 至尊专属客服热线：</span><el-tag type="danger">400-888-6666</el-tag>
        <span class="service-note">7×24小时为您服务</span>
      </div>
    </div>

    <div class="card">
      <h3>个人信息</h3>
      <el-form :model="form" label-width="80px" style="max-width:500px;margin-top:16px">
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item><el-button type="primary" @click="save" :loading="saving" round>保存</el-button></el-form-item>
      </el-form>
    </div>
    <div class="card">
      <h3>修改密码</h3>
      <el-form :model="pwdForm" label-width="80px" style="max-width:500px;margin-top:16px">
        <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
        <el-form-item><el-button type="primary" @click="changePwd" round>修改密码</el-button></el-form-item>
      </el-form>
    </div>
    <div class="card invite-card">
      <div class="invite-content">
        <h3>🎉 邀请好友</h3>
        <p>分享给好友注册，双方各得300积分</p>
      </div>
      <div class="invite-code">
        <span class="code-label">邀请码</span>
        <span class="code-value">{{ user.inviteCode }}</span>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { form: { nickname: '', phone: '' }, pwdForm: { oldPassword: '', newPassword: '' }, saving: false, privileges: null, claimingSubsidy: false, uploading: false, avatarError: false } },
  computed: {
    user() { return this.$store.state.user },
    avatarUrl() {
      const a = this.user && this.user.avatar
      if (!a) return ''
      if (a.startsWith('http')) return a
      return a
    },
    showAvatar() {
      return this.user && this.user.avatar && !this.user.avatar.includes('default') && !this.avatarError
    },
    levelProgress() { const t = [0, 0, 5000, 10000, 20000, 35000, 50000]; const lv = this.user.level; const cur = this.user.totalPoints; const next = t[Math.min(lv + 1, 6)]; const prev = t[lv]; return next > prev ? Math.min(100, Math.round((cur - prev) / (next - prev) * 100)) : 100 }
  },
  async mounted() {
    const res = await api.getUserInfo(); this.$store.commit('SET_USER', res.data); this.form.nickname = res.data.nickname; this.form.phone = res.data.phone
    try { const pRes = await api.getLevelPrivileges(); this.privileges = pRes.data } catch (e) {}
  },
  methods: {
    async save() { this.saving = true; try { const res = await api.updateUserInfo(this.form); this.$store.commit('SET_USER', res.data); this.$message.success('保存成功') } finally { this.saving = false } },
    async changePwd() { if (!this.pwdForm.oldPassword || !this.pwdForm.newPassword) return this.$message.warning('请填写密码'); await api.updatePassword(this.pwdForm); this.$message.success('密码修改成功'); this.pwdForm = { oldPassword: '', newPassword: '' } },
    async claimSubsidy() { this.claimingSubsidy = true; try { const res = await api.claimMonthlySubsidy(); this.$message.success(res.data.message); this.privileges.subsidyClaimed = true; const u = await api.getUserInfo(); this.$store.commit('SET_USER', u.data) } catch (e) {} finally { this.claimingSubsidy = false } },
    async uploadAvatar(e) {
      const file = e.target.files[0]
      if (!file) return
      if (file.size > 5 * 1024 * 1024) return this.$message.warning('图片不能超过5MB')
      this.uploading = true
      try {
        const res = await api.uploadFile(file)
        if (res._error) { this.$message.error(res.message || '上传失败'); return }
        const avatar = res.data
        const updateRes = await api.updateUserInfo({ nickname: this.form.nickname, phone: this.form.phone, avatar })
        if (!updateRes._error) {
          this.$store.commit('SET_USER', updateRes.data)
          this.avatarError = false
          this.$message.success('头像更新成功')
        }
      } catch (err) { this.$message.error('上传失败') }
      finally { this.uploading = false }
      e.target.value = ''
    }
  }
}
</script>

<style lang="scss" scoped>
.user-header-card {
  position: relative; border-radius: $radius-lg; overflow: hidden; margin-bottom: 16px;
}
.header-bg {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, #FF9900 0%, #FF7A33 40%, #FF9900 100%);
}
.header-content {
  position: relative; z-index: 1; display: flex; gap: 32px; align-items: center; padding: 36px 32px;
}
.user-avatar {
  position: relative; flex-shrink: 0; cursor: pointer;
  img { width: 80px; height: 80px; border-radius: 50%; object-fit: cover; border: 3px solid #fff; box-shadow: 0 2px 8px rgba(0,0,0,.15); }
  &:hover .avatar-overlay { opacity: 1; }
}
.avatar-overlay {
  position: absolute; top: 0; left: 0; width: 80px; height: 80px; border-radius: 50%;
  background: rgba(0,0,0,.4); display: flex; align-items: center; justify-content: center;
  opacity: 0; transition: opacity .2s; pointer-events: none;
  span { font-size: 24px; }
}
.avatar-tip {
  text-align: center; font-size: 11px; color: rgba(255,255,255,.8); margin-top: 4px;
}
.level-badge {
  position: absolute; bottom: 2px; right: 2px; background: $card-bg; color: $primary-color;
  padding: 3px 10px; border-radius: 12px; font-size: 11px; font-weight: 700; box-shadow: $shadow;
}
.user-info { color: #fff; }
.user-info h2 { font-size: 22px; margin-bottom: 4px; font-weight: 700; }
.user-info > p { opacity: .8; margin-bottom: 14px; font-size: 13px; }
.points-display { display: flex; align-items: baseline; gap: 8px; margin-bottom: 10px; }
.big-points { font-size: 36px; font-weight: 700; letter-spacing: -0.03em; }
.pts-label { opacity: .8; font-size: 14px; }
.level-progress { width: 300px; span { font-size: 12px; opacity: .8; } }
.level-progress ::v-deep .el-progress-bar__outer { background: rgba(255,255,255,.2) !important; }

.privilege-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; margin-top: 16px; }
.privilege-item {
  display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 16px 8px;
  background: #F8F8FA; border-radius: $radius; font-size: 12px; color: $text-light;
  transition: all .25s $ease-out; border: 1px solid transparent;
}
.privilege-item.active {
  background: $bg-warm; color: $text-primary; border-color: rgba(255,80,0,.15);
  .priv-val { color: $primary-color; font-weight: 700; }
}
.priv-icon { font-size: 26px; }
.priv-name { font-size: 13px; font-weight: 500; }
.priv-val { font-size: 14px; }

.subsidy-area {
  margin-top: 16px; padding: 14px 18px; background: linear-gradient(135deg, #FFFDF5, #FFF8E6);
  border-radius: $radius; display: flex; align-items: center; gap: 12px; font-size: 14px; border: 1px solid #FFE8B0;
}
.dedicated-service {
  margin-top: 12px; padding: 14px 18px; background: #FFF5F5; border-radius: $radius;
  font-size: 14px; border: 1px solid #FFD6D6;
}
.service-note { margin-left: 8px; color: $text-light; font-size: 12px; }

.invite-card {
  display: flex; justify-content: space-between; align-items: center;
  background: linear-gradient(135deg, #FFF8F5, #FFF0E6); border: 1px solid #FFD6B0;
}
.invite-content h3 { margin-bottom: 4px; }
.invite-content p { font-size: 13px; color: $text-secondary; }
.invite-code { text-align: center; }
.code-label { display: block; font-size: 11px; color: $text-light; margin-bottom: 4px; }
.code-value {
  display: block; font-size: 20px; font-weight: 700; color: $primary-color;
  letter-spacing: 0.1em; font-family: 'DM Sans', monospace;
}
.text-avatar { width: 80px; height: 80px; border-radius: 50%; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #FF9900, #FF7A33); color: #fff; font-size: 32px; font-weight: 700; border: 3px solid #fff; box-shadow: 0 2px 8px rgba(0,0,0,.15); }
</style>
