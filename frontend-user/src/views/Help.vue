<template>
  <div class="container">
    <div class="card">
      <h2 class="page-title">🤝 好友助力</h2>
      <p class="help-desc">发起助力任务，邀请5位好友帮你助力，完成后获得100积分奖励。助力好友也能随机获得10~50积分。<br/><span class="help-warn">注意：每位用户每日最多助力3次，每个任务只能助力1次。</span></p>

      <el-button type="primary" @click="createHelp" :loading="creating" icon="el-icon-plus" style="margin-bottom:20px" round>发起新助力</el-button>

      <div v-if="currentHelp" class="current-help">
        <h3>当前助力任务</h3>
        <div class="help-progress-area">
          <el-progress :percentage="currentHelp.helpCount / 5 * 100" :format="() => currentHelp.helpCount + '/5'" :stroke-width="16" color="#ff9900" />
          <el-tag :type="currentHelp.status === 1 ? 'success' : 'warning'" size="small" style="margin-left:12px">
            {{ currentHelp.status === 1 ? '已完成' : '进行中' }}
          </el-tag>
        </div>
        <div class="help-link-area" v-if="currentHelp.status === 0">
          <el-input :value="helpLink" readonly size="small" style="flex:1">
            <template slot="prepend">助力链接</template>
          </el-input>
          <el-button type="primary" size="small" @click="copyLink" icon="el-icon-document-copy" round>复制链接</el-button>
        </div>
        <div v-if="currentHelp.status === 1" class="help-done">
          助力完成，已获得 <span class="points-highlight">{{ currentHelp.rewardPoints }}</span> 积分奖励
        </div>
      </div>

      <h3 style="margin-top:28px;margin-bottom:14px">历史助力记录</h3>
      <el-table :data="records" size="small" v-loading="loading">
        <el-table-column prop="helpCode" label="助力码" width="140" />
        <el-table-column label="进度" width="120"><template slot-scope="{ row }">{{ row.helpCount }} / 5</template></el-table-column>
        <el-table-column label="状态" width="100"><template slot-scope="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'" size="mini">{{ row.status === 1 ? '已完成' : '进行中' }}</el-tag></template></el-table-column>
        <el-table-column prop="rewardPoints" label="奖励积分" width="100" />
        <el-table-column label="创建时间"><template slot-scope="{ row }">{{ row.createdAt | formatTime }}</template></el-table-column>
      </el-table>
      <el-empty v-if="!loading && !records.length" description="暂无助力记录" />
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { records: [], currentHelp: null, creating: false, loading: false } },
  computed: { helpLink() { if (!this.currentHelp) return ''; return window.location.origin + '/help/assist/' + this.currentHelp.helpCode } },
  mounted() { this.load() },
  methods: {
    async load() { this.loading = true; try { const res = await api.getHelpList(); if (!res._error) { this.records = Array.isArray(res.data) ? res.data : []; this.currentHelp = this.records.find(r => r.status === 0) || (this.records.length > 0 ? this.records[0] : null) } } finally { this.loading = false } },
    async createHelp() { this.creating = true; try { const res = await api.createHelp(); this.$message.success('助力任务已创建，快分享给好友吧'); this.currentHelp = res.data.helpRecord; this.load() } finally { this.creating = false } },
    copyLink() { const input = document.createElement('textarea'); input.value = this.helpLink; document.body.appendChild(input); input.select(); document.execCommand('copy'); document.body.removeChild(input); this.$message.success('链接已复制到剪贴板') }
  }
}
</script>

<style lang="scss" scoped>
.page-title { margin-bottom: 10px; font-size: 20px; font-weight: 700; }
.help-desc { color: $text-secondary; font-size: 14px; margin-bottom: 18px; line-height: 1.7; }
.help-warn { color: $primary-color; font-weight: 500; }
.current-help { background: #FAFAFA; border-radius: $radius; padding: 22px; h3 { margin-bottom: 14px; font-size: 15px; font-weight: 600; } }
.help-progress-area { display: flex; align-items: center; margin-bottom: 16px; }
.help-link-area { display: flex; gap: 10px; align-items: center; }
.help-done { color: $accent-green; font-size: 14px; font-weight: 600; }
.points-highlight { color: $primary-color; font-size: 22px; font-weight: 700; }
</style>
