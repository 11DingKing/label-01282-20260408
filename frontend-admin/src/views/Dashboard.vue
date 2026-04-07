<template>
  <div class="dashboard" v-loading="loading">
    <!-- Stat Cards -->
    <div class="stat-grid">
      <div class="stat-card" v-for="(s, i) in statCards" :key="i" :class="'stat-' + s.theme">
        <div class="stat-icon-wrap"><i :class="s.icon"></i></div>
        <div class="stat-body">
          <p class="stat-label">{{ s.label }}</p>
          <h3 class="stat-value">{{ s.value }}</h3>
        </div>
      </div>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="card-head">
          <h3>📊 近7天积分发放 / 消耗</h3>
        </div>
        <table class="data-table">
          <thead><tr><th>日期</th><th>发放</th><th>消耗</th></tr></thead>
          <tbody>
            <tr v-for="s in pointStats" :key="s.date">
              <td class="date-cell">{{ s.date.substring(5) }}</td>
              <td><div class="bar-row"><div class="bar bar-green" :style="{ width: barW(s.earned, maxEarned) }"></div><span>{{ s.earned }}</span></div></td>
              <td><div class="bar-row"><div class="bar bar-red" :style="{ width: barW(s.spent, maxSpent) }"></div><span>{{ s.spent }}</span></div></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="chart-card">
        <div class="card-head">
          <h3>👥 近7天活跃用户</h3>
        </div>
        <table class="data-table">
          <thead><tr><th>日期</th><th>活跃用户数</th></tr></thead>
          <tbody>
            <tr v-for="s in activeStats" :key="s.date">
              <td class="date-cell">{{ s.date.substring(5) }}</td>
              <td><div class="bar-row"><div class="bar bar-indigo" :style="{ width: barW(s.activeUsers, maxActive) }"></div><span>{{ s.activeUsers }}</span></div></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Monthly Operations -->
    <div class="ops-card">
      <div class="card-head"><h3>📅 月度运营操作</h3></div>
      <div class="ops-grid">
        <div class="ops-item">
          <div class="ops-icon" style="background:linear-gradient(135deg,#ff9900,#ffad33)">🎰</div>
          <div class="ops-body">
            <h4>每月幸运抽选</h4>
            <p>从LV6用户中随机抽选幸运用户，发放至尊专属幸运券（500积分抵扣）</p>
            <div class="ops-action">
              <el-button type="primary" size="small" :loading="luckyDrawing" @click="doLuckyDraw" icon="el-icon-present">执行抽选</el-button>
              <span v-if="luckyResult" class="ops-result success">{{ luckyResult }}</span>
            </div>
          </div>
        </div>
        <div class="ops-item">
          <div class="ops-icon" style="background:linear-gradient(135deg,#F59E0B,#EF4444)">🔔</div>
          <div class="ops-body">
            <h4>积分过期预警</h4>
            <p>检查所有用户即将过期的积分，发送站内预警消息提醒用户及时使用</p>
            <div class="ops-action">
              <el-button type="warning" size="small" :loading="expiryChecking" @click="doExpiryCheck" icon="el-icon-bell">执行检查</el-button>
              <span v-if="expiryResult" class="ops-result warn">{{ expiryResult }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Rankings -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="card-head"><h3>🏆 商品兑换排行 TOP10</h3></div>
        <el-table :data="data.topProducts || []" size="small" :show-header="true">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="name" label="商品" />
          <el-table-column prop="sales" label="兑换量" width="100" />
          <el-table-column prop="pointsPrice" label="积分" width="100" />
        </el-table>
      </div>
      <div class="chart-card">
        <div class="card-head"><h3>👑 用户积分排行 TOP10</h3></div>
        <el-table :data="data.topUsers || []" size="small" :show-header="true">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="nickname" label="用户" />
          <el-table-column prop="totalPoints" label="累计积分" width="100" />
          <el-table-column label="等级" width="80">
            <template slot-scope="{ row }">LV{{ row.level }}</template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      data: {},
      loading: true,
      luckyDrawing: false,
      expiryChecking: false,
      luckyResult: '',
      expiryResult: ''
    }
  },
  computed: {
    statCards() {
      return [
        { label: '注册用户', value: this.data.userCount || 0, icon: 'el-icon-user', theme: 'indigo' },
        { label: '上架商品', value: this.data.productCount || 0, icon: 'el-icon-goods', theme: 'green' },
        { label: '总订单数', value: this.data.orderCount || 0, icon: 'el-icon-document', theme: 'amber' },
        { label: '待发货', value: this.data.pendingOrders || 0, icon: 'el-icon-truck', theme: 'red' }
      ]
    },
    pointStats() { return this.data.pointStats || [] },
    activeStats() { return this.data.activeStats || [] },
    maxEarned() { return Math.max(1, ...this.pointStats.map(s => s.earned)) },
    maxSpent() { return Math.max(1, ...this.pointStats.map(s => s.spent)) },
    maxActive() { return Math.max(1, ...this.activeStats.map(s => s.activeUsers)) }
  },
  async mounted() {
    try {
      const res = await api.getDashboard()
      this.data = res.data || {}
    } finally { this.loading = false }
  },
  methods: {
    barW(val, max) { return Math.round((val / max) * 100) + '%' },
    async doLuckyDraw() {
      this.luckyDrawing = true
      try { const res = await api.monthlyLuckyDraw(); this.luckyResult = res.data.message } catch (e) { this.luckyResult = '操作失败' } finally { this.luckyDrawing = false }
    },
    async doExpiryCheck() {
      this.expiryChecking = true
      try { const res = await api.checkExpiryWarnings(); this.expiryResult = `已通知 ${res.data.notifiedCount} 位用户` } catch (e) { this.expiryResult = '操作失败' } finally { this.expiryChecking = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard { animation: fadeInUp .4s $admin-ease; }

/* Stat Cards */
.stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card {
  background: $admin-card;
  border-radius: $admin-radius;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: $admin-shadow-sm;
  transition: all .25s $admin-ease;
  &:hover { transform: translateY(-2px); box-shadow: $admin-shadow-md; }
}
.stat-icon-wrap {
  width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  i { font-size: 22px; color: #fff; }
}
.stat-indigo .stat-icon-wrap { background: linear-gradient(135deg, #ff9900, #ffad33); }
.stat-green .stat-icon-wrap { background: linear-gradient(135deg, #10B981, #34D399); }
.stat-amber .stat-icon-wrap { background: linear-gradient(135deg, #F59E0B, #FBBF24); }
.stat-red .stat-icon-wrap { background: linear-gradient(135deg, #EF4444, #F87171); }
.stat-label { font-size: 13px; color: $admin-text-muted; margin-bottom: 4px; }
.stat-value { font-size: 26px; font-weight: 700; color: $admin-text; letter-spacing: -0.02em; }

/* Chart Cards */
.charts-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 20px; }
.chart-card {
  background: $admin-card;
  border-radius: $admin-radius;
  padding: 20px 24px;
  box-shadow: $admin-shadow-sm;
}
.card-head { margin-bottom: 16px; h3 { font-size: 15px; font-weight: 600; color: $admin-text; } }

.data-table { width: 100%; border-collapse: collapse; font-size: 13px; }
.data-table th { padding: 8px 10px; text-align: left; color: $admin-text-muted; font-weight: 500; border-bottom: 1px solid $admin-border; }
.data-table td { padding: 8px 10px; border-bottom: 1px solid $admin-border-light; }
.date-cell { color: $admin-text-secondary; font-weight: 500; font-variant-numeric: tabular-nums; }
.bar-row { display: flex; align-items: center; gap: 8px; }
.bar { height: 18px; border-radius: 4px; min-width: 3px; transition: width .4s $admin-ease; }
.bar-green { background: linear-gradient(90deg, #10B981, #34D399); }
.bar-red { background: linear-gradient(90deg, #EF4444, #F87171); }
.bar-indigo { background: linear-gradient(90deg, #ff9900, #ffcc66); }
.bar-row span { font-size: 12px; color: $admin-text-secondary; white-space: nowrap; font-variant-numeric: tabular-nums; }

/* Operations */
.ops-card {
  background: $admin-card;
  border-radius: $admin-radius;
  padding: 20px 24px;
  box-shadow: $admin-shadow-sm;
  margin-bottom: 20px;
}
.ops-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-top: 12px; }
.ops-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  border-radius: $admin-radius-sm;
  border: 1px solid $admin-border;
  transition: all .2s;
  &:hover { border-color: $admin-primary; box-shadow: 0 2px 8px rgba(255,153,0,.08); }
}
.ops-icon {
  width: 44px; height: 44px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px; flex-shrink: 0;
}
.ops-body { flex: 1; h4 { font-size: 14px; font-weight: 600; margin-bottom: 4px; } p { font-size: 12px; color: $admin-text-muted; line-height: 1.5; margin-bottom: 10px; } }
.ops-action { display: flex; align-items: center; gap: 12px; }
.ops-result { font-size: 12px; font-weight: 500; &.success { color: $admin-accent; } &.warn { color: $admin-accent-warm; } }


</style>
