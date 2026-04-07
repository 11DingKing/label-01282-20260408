<template>
  <div class="container">
    <div class="card">
      <div class="page-header">
        <h2 class="page-title">🔔 消息中心</h2>
        <el-button size="small" @click="readAll" icon="el-icon-check" round>全部已读</el-button>
      </div>
      <div v-loading="loading">
        <div v-for="m in messages" :key="m.id" :class="['msg-item', { unread: !m.isRead }]" @click="markRead(m)">
          <div class="msg-icon-wrap" :class="'type-' + m.type">
            {{ ['📌', '💰', '📦', '📢', '🎉', '⬆️'][m.type] || '📌' }}
          </div>
          <div class="msg-body">
            <div class="msg-top">
              <h4>{{ m.title }}</h4>
              <span class="msg-time">{{ m.createdAt | formatTime }}</span>
            </div>
            <p class="msg-text">{{ m.content }}</p>
          </div>
          <div class="msg-dot" v-if="!m.isRead"></div>
        </div>
        <el-empty v-if="!loading && !messages.length" description="暂无消息" />
      </div>
      <el-pagination v-if="total > 0" :current-page.sync="page" :page-size="20" :total="total" layout="prev, pager, next" @current-change="load" style="text-align:center;margin-top:20px" />
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { messages: [], page: 1, total: 0, loading: false } },
  mounted() { this.load() },
  methods: {
    async load() {
      this.loading = true
      try {
        const res = await api.getMessages({ page: this.page, size: 20 })
        if (!res._error) { this.messages = res.data.records || []; this.total = res.data.total || 0 }
      } finally { this.loading = false }
    },
    async markRead(m) { if (!m.isRead) { await api.markRead(m.id); m.isRead = 1 } },
    async readAll() { await api.markAllRead(); this.messages.forEach(m => m.isRead = 1); this.$message.success('已全部标记为已读') }
  }
}
</script>

<style lang="scss" scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 700; }

.msg-item {
  display: flex; align-items: flex-start; gap: 14px; padding: 16px 18px;
  border-radius: $radius; margin-bottom: 8px; cursor: pointer;
  transition: all .2s $ease-out; position: relative;
  border: 1px solid $border-light;
  &:hover { background: #FAFAFA; box-shadow: $shadow; }
  &.unread { background: #FFF8F5; border-color: rgba(255,153,0,.15); }
}
.msg-icon-wrap {
  width: 44px; height: 44px; border-radius: 12px; display: flex;
  align-items: center; justify-content: center; font-size: 22px; flex-shrink: 0;
  background: #F5F5FA;
}
.msg-icon-wrap.type-1 { background: #FFF5E6; }
.msg-icon-wrap.type-2 { background: #E6F7FF; }
.msg-icon-wrap.type-3 { background: #FFF0F0; }
.msg-icon-wrap.type-4 { background: #F0FFF5; }
.msg-icon-wrap.type-5 { background: #F5F0FF; }

.msg-body { flex: 1; min-width: 0; }
.msg-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.msg-top h4 { font-size: 14px; font-weight: 600; color: $text-primary; }
.msg-time { font-size: 12px; color: $text-light; flex-shrink: 0; }
.msg-text { color: $text-secondary; font-size: 13px; line-height: 1.6; }

.msg-dot {
  width: 8px; height: 8px; border-radius: 50%; background: $primary-color;
  flex-shrink: 0; margin-top: 6px;
}
</style>
