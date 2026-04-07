<template>
  <div class="container">
    <div class="card help-landing" v-loading="loading">
      <div class="help-banner">
        <div class="help-icon">🤝</div>
        <h2>好友助力</h2>
      </div>
      <div v-if="detail" class="help-info">
        <div class="initiator">
          <div class="initiator-avatar">{{ detail.nickname ? detail.nickname.charAt(0) : '?' }}</div>
          <div>
            <div class="initiator-name">{{ detail.nickname }}</div>
            <div class="initiator-text">邀请你帮TA助力</div>
          </div>
        </div>
        <div class="progress-section">
          <div class="progress-label">助力进度 {{ detail.helpRecord.helpCount }} / 5</div>
          <el-progress :percentage="detail.helpRecord.helpCount / 5 * 100" :stroke-width="18" color="#ff9900" :show-text="false" />
          <div class="progress-tip" v-if="detail.neededCount > 0">还差 {{ detail.neededCount }} 人即可完成</div>
          <div class="progress-tip done" v-else>助力已完成 🎉</div>
        </div>
        <div v-if="assistResult" class="assist-result">
          <div class="result-icon">🎉</div>
          <div class="result-text">助力成功</div>
          <div class="result-msg">{{ assistResult.message }}</div>
        </div>
        <el-button v-if="!assistResult && detail.helpRecord.status === 0" type="primary" size="large" @click="doAssist" :loading="assisting" style="width:100%;margin-top:20px;height:48px;font-size:16px" round>帮TA助力</el-button>
        <el-button v-if="assistResult && !assistResult.loggedIn" type="warning" size="large" @click="$router.push('/login')" style="width:100%;margin-top:12px;height:44px" round>登录领取积分</el-button>
        <div v-if="detail.helpRecord.status === 1 && !assistResult" class="completed-msg">该助力任务已完成</div>
        <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { detail: null, assistResult: null, loading: true, assisting: false, errorMsg: '' } },
  computed: { isLoggedIn() { return this.$store.getters.isLoggedIn } },
  async mounted() { try { const res = await api.getHelpDetail(this.$route.params.helpCode); this.detail = res.data } catch (e) { this.errorMsg = e.message || '助力链接无效' } finally { this.loading = false } },
  methods: {
    async doAssist() {
      this.assisting = true; this.errorMsg = ''
      try {
        const res = await api.assist(this.$route.params.helpCode); this.assistResult = res.data
        if (this.detail) { this.detail.helpRecord.helpCount = res.data.helpCount; this.detail.neededCount = res.data.neededCount || 0; if (res.data.completed) this.detail.helpRecord.status = 1 }
      } catch (e) { this.errorMsg = e.message || '助力失败' } finally { this.assisting = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.help-landing { max-width: 480px; margin: 0 auto; }
.help-banner { text-align: center; padding: 28px 0 18px; }
.help-icon { font-size: 52px; margin-bottom: 8px; }
.help-banner h2 { color: $text-primary; font-weight: 700; }
.initiator { display: flex; align-items: center; gap: 14px; padding: 18px; background: $bg-warm; border-radius: $radius; margin-bottom: 22px; }
.initiator-avatar { width: 60px; height: 60px; border-radius: 50%; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #FF9900, #FF7A33); color: #fff; font-size: 24px; font-weight: 700; }
.initiator-name { font-weight: 600; font-size: 16px; }
.initiator-text { color: $text-light; font-size: 13px; margin-top: 2px; }
.progress-section { text-align: center; margin-bottom: 18px; }
.progress-label { font-size: 14px; color: $text-secondary; margin-bottom: 10px; }
.progress-tip { font-size: 13px; color: $text-light; margin-top: 10px; }
.progress-tip.done { color: $accent-green; font-weight: 600; }
.assist-result { text-align: center; padding: 24px; background: #F0FFF5; border-radius: $radius; margin-top: 18px; }
.result-icon { font-size: 44px; }
.result-text { font-size: 18px; font-weight: 700; color: $accent-green; margin: 8px 0; }
.result-msg { color: $text-secondary; font-size: 14px; }
.completed-msg { text-align: center; padding: 22px; color: $text-light; font-size: 14px; }
.error-msg { text-align: center; padding: 14px; color: #FF4757; font-size: 14px; margin-top: 14px; }
.text-avatar { display: flex; align-items: center; justify-content: center; color: #fff; font-size: 20px; font-weight: 700; }
</style>
