<template>
  <div class="container">
    <div class="sign-card">
      <div class="sign-bg"></div>
      <div class="sign-content">
        <div class="sign-info">
          <h2>每日签到</h2>
          <p>已连续签到 <span class="sign-days">{{ signDays }}</span> 天</p>
          <p class="sign-tip">连续签到7天额外+200积分 | 周六积分翻倍日</p>
        </div>
        <el-button class="sign-btn" size="large" :loading="signing" @click="doSign" :disabled="signed">
          {{ signed ? '今日已签到 ✓' : '立即签到 +50' }}
        </el-button>
      </div>
    </div>

    <!-- 积分即将过期弹窗 -->
    <el-dialog title="⚠️ 积分即将过期提醒" :visible.sync="expiryDialogVisible" width="420px" center>
      <div style="text-align:center;padding:10px 0">
        <p style="font-size:16px;margin-bottom:12px">您有 <span style="color:#FF4757;font-weight:700;font-size:22px">{{ expiringInfo.totalPoints }}</span> 积分</p>
        <p style="color:#999;font-size:14px">将在 {{ expiringInfo.warnDays }} 天内过期（共{{ expiringInfo.count }}笔）</p>
        <p style="color:#999;font-size:13px;margin-top:8px">完成任务可延长有效期30天</p>
      </div>
      <span slot="footer">
        <el-button @click="expiryDialogVisible = false">知道了</el-button>
        <el-button type="warning" @click="expiryDialogVisible = false; extendExpiry()">立即延长有效期</el-button>
      </span>
    </el-dialog>

    <!-- 积分有效期延长 -->
    <div class="card extend-card">
      <div class="extend-icon">⏰</div>
      <div class="extend-info">
        <h3>积分即将过期？</h3>
        <p>完成此任务可延长即将过期积分有效期30天</p>
      </div>
      <el-button type="warning" size="small" :loading="extending" @click="extendExpiry" round>延长有效期</el-button>
    </div>

    <!-- 资料完善提示 -->
    <div class="card profile-card" v-if="profileCompletion && !profileCompletion.completed">
      <h3>📝 完善资料赚积分 <el-tag size="mini" type="warning">+100积分</el-tag></h3>
      <div class="profile-items">
        <div class="profile-item" :class="{ done: profileCompletion.hasPhone }">
          <i :class="profileCompletion.hasPhone ? 'el-icon-success' : 'el-icon-warning'" />
          <span>绑定手机号</span>
          <el-button v-if="!profileCompletion.hasPhone" type="text" size="mini" @click="$router.push('/user')">去完善</el-button>
        </div>
        <div class="profile-item" :class="{ done: profileCompletion.hasAvatar }">
          <i :class="profileCompletion.hasAvatar ? 'el-icon-success' : 'el-icon-warning'" />
          <span>上传头像</span>
          <el-button v-if="!profileCompletion.hasAvatar" type="text" size="mini" @click="$router.push('/user')">去完善</el-button>
        </div>
        <div class="profile-item" :class="{ done: profileCompletion.hasAddress }">
          <i :class="profileCompletion.hasAddress ? 'el-icon-success' : 'el-icon-warning'" />
          <span>添加收货地址</span>
          <el-button v-if="!profileCompletion.hasAddress" type="text" size="mini" @click="$router.push('/address')">去完善</el-button>
        </div>
      </div>
    </div>

    <div class="card">
      <div class="rules-header">
        <h3>积分规则</h3>
        <router-link to="/points/rules" class="rules-link">查看完整图文教程 ></router-link>
      </div>
      <div class="rules-grid">
        <div class="rule-item" v-for="r in rules" :key="r.name">
          <span class="rule-icon">{{ r.icon }}</span>
          <div class="rule-text">
            <span class="rule-name">{{ r.name }}</span>
            <span class="rule-pts">+{{ r.points }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="card">
      <h3>积分明细</h3>
      <el-table :data="records" v-loading="loading" style="margin-top:12px">
        <el-table-column prop="description" label="描述" />
        <el-table-column label="积分" width="120">
          <template slot-scope="{ row }">
            <span :class="row.points > 0 ? 'pts-plus' : 'pts-minus'">{{ row.points > 0 ? '+' : '' }}{{ row.points }}</span>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template slot-scope="{ row }">{{ row.createdAt | formatTime }}</template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > 0" :current-page.sync="page" :page-size="20" :total="total" layout="prev, pager, next" @current-change="loadRecords" style="text-align:center;margin-top:16px" />
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      signed: false, signing: false, extending: false, signDays: 0,
      records: [], page: 1, total: 0, loading: false, profileCompletion: null,
      expiryDialogVisible: false, expiringInfo: { count: 0, totalPoints: 0, warnDays: 7, hasExpiring: false },
      rules: [
        { icon: '📅', name: '每日签到', points: 50 }, { icon: '👥', name: '邀请好友', points: 300 },
        { icon: '📝', name: '完善资料', points: 100 }, { icon: '📸', name: '晒单奖励', points: 200 },
        { icon: '🎮', name: '游戏奖励', points: '50-1000' }, { icon: '📋', name: '完成任务', points: '20-300' }
      ]
    }
  },
  async mounted() {
    const user = this.$store.state.user
    if (user && user.lastSignDate) {
      const today = new Date().toISOString().slice(0, 10)
      this.signed = user.lastSignDate.slice(0, 10) === today
      this.signDays = user.signDays || 0
    }
    this.loadRecords(); this.loadProfileCompletion(); this.checkExpiringPoints()
  },
  methods: {
    async doSign() {
      this.signing = true
      try {
        const res = await api.sign()
        let msg = `签到成功！获得 ${res.data.points} 积分`
        if (res.data.usedDoubleCard) msg += '（已使用积分翻倍卡）'
        this.$message.success(msg)
        this.signed = true; this.signDays = res.data.signDays
        const u = await api.getUserInfo(); this.$store.commit('SET_USER', u.data)
      } finally { this.signing = false }
    },
    async loadRecords() { this.loading = true; try { const res = await api.getPointRecords({ page: this.page, size: 20 }); this.records = res.data.records || []; this.total = res.data.total || 0 } finally { this.loading = false } },
    async extendExpiry() { this.extending = true; try { const res = await api.extendPointExpiry(); this.$message.success(res.data.message) } catch (e) {} finally { this.extending = false } },
    async loadProfileCompletion() { try { const res = await api.getProfileCompletion(); this.profileCompletion = res.data } catch (e) {} },
    async checkExpiringPoints() { try { const res = await api.getExpiringPoints(); this.expiringInfo = res.data; if (res.data.hasExpiring) this.expiryDialogVisible = true } catch (e) {} }
  }
}
</script>

<style lang="scss" scoped>
.sign-card {
  position: relative; border-radius: $radius-lg; overflow: hidden; margin-bottom: 16px;
}
.sign-bg {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, #FF9900 0%, #FF7A33 50%, #FF9900 100%);
}
.sign-content {
  position: relative; z-index: 1; display: flex; justify-content: space-between; align-items: center; padding: 32px;
}
.sign-info { color: #fff; }
.sign-info h2 { font-size: 26px; font-weight: 700; margin-bottom: 6px; }
.sign-info p { opacity: .9; margin-top: 4px; }
.sign-days { font-size: 24px; font-weight: 700; }
.sign-tip { font-size: 12px; opacity: .75; margin-top: 4px; }
.sign-btn {
  background: rgba(255,255,255,.95) !important; color: $primary-color !important; border: none !important;
  font-size: 16px !important; padding: 14px 36px !important; font-weight: 600 !important;
  border-radius: $radius-xl !important; box-shadow: 0 4px 16px rgba(0,0,0,.15) !important;
  transition: all .25s $ease-out !important;
  &:hover { transform: translateY(-2px) !important; box-shadow: 0 6px 24px rgba(0,0,0,.2) !important; }
}

.extend-card {
  display: flex; align-items: center; gap: 16px;
  background: linear-gradient(135deg, #FFFDF5, #FFF8E6); border: 1px solid #FFE8B0;
}
.extend-icon { font-size: 32px; flex-shrink: 0; }
.extend-info { flex: 1; }
.extend-info h3 { font-size: 15px; margin-bottom: 4px; color: $text-primary; }
.extend-info p { font-size: 13px; color: $text-secondary; }

.profile-card h3 { margin-bottom: 14px; }
.profile-items { display: flex; gap: 24px; }
.profile-item { display: flex; align-items: center; gap: 6px; color: $text-light; &.done { color: $accent-green; } i { font-size: 16px; } }

.rules-header { display: flex; justify-content: space-between; align-items: center; }
.rules-link { color: $primary-color; font-size: 13px; font-weight: 500; }
.rules-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; margin-top: 14px; }
.rule-item {
  display: flex; align-items: center; gap: 12px; padding: 14px; background: #FAFAFA; border-radius: $radius;
  transition: all .2s; &:hover { background: $bg-warm; }
}
.rule-icon { font-size: 28px; flex-shrink: 0; }
.rule-text { display: flex; flex-direction: column; }
.rule-name { font-size: 13px; color: $text-secondary; }
.rule-pts { font-size: 15px; font-weight: 700; color: $primary-color; }

.pts-plus { color: $accent-green; font-weight: 600; }
.pts-minus { color: #FF4757; font-weight: 600; }
</style>
