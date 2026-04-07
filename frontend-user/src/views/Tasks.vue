<template>
  <div class="container">
    <div class="page-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <h2>📋 任务中心</h2>
        <p>完成任务赚取积分，周六积分翻倍</p>
      </div>
    </div>
    <el-tabs v-model="tab" @tab-click="load" class="task-tabs">
      <el-tab-pane label="每日任务" name="1" />
      <el-tab-pane label="每周任务" name="2" />
    </el-tabs>
    <div v-for="t in tasks" :key="t.task.id" class="card task-item">
      <div class="task-left">
        <div class="task-icon">{{ getIcon(t.task.name) }}</div>
        <div class="task-info">
          <h4>{{ t.task.name }}</h4>
          <p>{{ t.task.description }}</p>
          <div class="progress-row">
            <el-progress
              :percentage="Math.min(100, Math.round(t.userTask.progress / t.task.targetCount * 100))"
              :stroke-width="8"
              :color="t.userTask.status === 2 ? '#67c23a' : '#ff9900'"
              style="flex:1"
            />
            <span class="progress-text">{{ t.userTask.progress }}/{{ t.task.targetCount }}</span>
          </div>
        </div>
      </div>
      <div class="task-right">
        <div class="reward-points">+{{ t.task.rewardPoints }}</div>
        <div class="reward-label">积分</div>
        <el-button v-if="t.userTask.status === 1" type="primary" size="small" @click="claim(t.task.id)" round>领取奖励</el-button>
        <el-tag v-else-if="t.userTask.status === 2" type="success" size="small" effect="plain">已领取</el-tag>
        <el-tag v-else type="info" size="small" effect="plain">进行中</el-tag>
      </div>
    </div>
    <el-empty v-if="!tasks.length" description="暂无任务" />
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { tab: '1', tasks: [] } },
  mounted() { this.load() },
  methods: {
    async load() { const res = await api.getTasks({ type: this.tab }); if (res._error) return; this.tasks = Array.isArray(res.data) ? res.data : (res.data.records || []) },
    async claim(taskId) { await api.claimTask(taskId); this.$message.success('奖励已领取'); this.load(); const u = await api.getUserInfo(); this.$store.commit('SET_USER', u.data) },
    getIcon(name) {
      if (name.includes('签到')) return '📅'
      if (name.includes('浏览') || name.includes('商品')) return '👀'
      if (name.includes('分享') || name.includes('晒单')) return '📸'
      if (name.includes('邀请')) return '👥'
      if (name.includes('评价') || name.includes('评论')) return '💬'
      if (name.includes('兑换') || name.includes('购买')) return '🛍️'
      if (name.includes('游戏') || name.includes('转盘')) return '🎮'
      return '📋'
    }
  }
}
</script>

<style lang="scss" scoped>
.page-banner {
  position: relative; border-radius: $radius-lg; overflow: hidden; padding: 36px 32px;
  margin-bottom: 20px; color: #fff; text-align: center;
}
.page-banner .banner-bg {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, #3B82F6 0%, #6366F1 50%, #8B5CF6 100%);
}
.page-banner .banner-content { position: relative; z-index: 1; }
.page-banner h2 { font-size: 26px; font-weight: 700; margin-bottom: 6px; text-shadow: 0 2px 8px rgba(0,0,0,.15); }
.page-banner p { opacity: .9; font-size: 14px; }

.task-tabs {
  background: $card-bg; border-radius: $radius; padding: 12px 20px 0;
  margin-bottom: 12px; box-shadow: $shadow;
}

.task-item {
  display: flex; justify-content: space-between; align-items: center;
  transition: all .25s $ease-out;
  &:hover { box-shadow: $shadow-md; transform: translateY(-1px); }
}
.task-left { display: flex; align-items: center; gap: 16px; flex: 1; }
.task-icon { font-size: 36px; flex-shrink: 0; }
.task-info { flex: 1; }
.task-info h4 { font-size: 15px; font-weight: 600; margin-bottom: 4px; color: $text-primary; }
.task-info p { color: $text-light; font-size: 13px; margin-bottom: 8px; }
.progress-row { display: flex; align-items: center; gap: 10px; max-width: 300px; }
.progress-text { font-size: 12px; color: $text-light; white-space: nowrap; }

.task-right { text-align: center; min-width: 100px; flex-shrink: 0; }
.reward-points { font-size: 26px; font-weight: 700; color: $primary-color; line-height: 1.2; }
.reward-label { font-size: 12px; color: $text-light; margin-bottom: 10px; }
</style>
