<template>
  <div class="container">
    <div class="page-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <h2>📸 晒单广场</h2>
        <p>分享你的兑换体验，晒单赢积分</p>
      </div>
    </div>
    <div class="card">
      <div class="shares-header">
        <span class="share-count" v-if="total">共 {{ total }} 条晒单</span>
        <el-button type="primary" size="small" @click="$router.push('/share/post')" icon="el-icon-edit" round>发表晒单</el-button>
      </div>
      <div v-loading="loading">
        <div v-for="(item, index) in list" :key="item.shareOrder.id" class="share-item">
          <div class="share-user">
            <div class="share-avatar" :style="{ background: avatarColors[index % avatarColors.length] }">
              {{ item.nickname ? item.nickname.charAt(0) : '?' }}
            </div>
            <div class="share-user-info">
              <div class="share-nickname">{{ item.nickname || '匿名用户' }}</div>
              <div class="share-time">{{ item.shareOrder.createdAt | formatTime }}</div>
            </div>
          </div>
          <div class="share-content">{{ item.shareOrder.content }}</div>
          <div v-if="item.shareOrder.images" class="share-images">
            <img v-for="(img, idx) in item.shareOrder.images.split(',')" :key="idx" :src="img" class="share-img" @click="previewImage(img)" />
          </div>
        </div>
        <el-empty v-if="!loading && !list.length" description="暂无晒单，快来发表第一条吧" />
      </div>
      <el-pagination v-if="total > 0" :current-page.sync="page" :page-size="20" :total="total" layout="prev, pager, next" @current-change="load" style="text-align:center;margin-top:20px" />
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      list: [], page: 1, total: 0, loading: false,
      avatarColors: ['#FF9900', '#3B82F6', '#10B981', '#F59E0B', '#8B5CF6', '#EC4899', '#06B6D4', '#EF4444']
    }
  },
  mounted() { this.load() },
  methods: {
    async load() {
      this.loading = true
      try {
        const res = await api.getShares({ page: this.page, size: 20 })
        if (!res._error) { this.list = res.data.records || []; this.total = res.data.total || 0 }
      } finally { this.loading = false }
    },
    previewImage(url) {
      this.$alert(`<img src="${url}" style="max-width:100%;max-height:70vh" />`, '图片预览', {
        dangerouslyUseHTMLString: true, showConfirmButton: false, customClass: 'img-preview-dialog'
      })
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
  background: linear-gradient(135deg, #EC4899 0%, #F59E0B 100%);
}
.page-banner .banner-content { position: relative; z-index: 1; }
.page-banner h2 { font-size: 26px; font-weight: 700; margin-bottom: 6px; text-shadow: 0 2px 8px rgba(0,0,0,.15); }
.page-banner p { opacity: .9; font-size: 14px; }

.shares-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
}
.share-count { font-size: 14px; color: $text-light; }

.share-item {
  padding: 20px 0; border-bottom: 1px solid $border-light;
  &:last-child { border-bottom: none; }
}
.share-user { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.share-avatar {
  width: 42px; height: 42px; border-radius: 50%; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 16px; font-weight: 700;
}
.share-user-info { flex: 1; }
.share-nickname { font-weight: 600; font-size: 14px; color: $text-primary; }
.share-time { font-size: 12px; color: $text-light; margin-top: 2px; }
.share-content { font-size: 14px; line-height: 1.8; color: $text-primary; margin-bottom: 12px; }
.share-images { display: flex; flex-wrap: wrap; gap: 10px; }
.share-img {
  width: 140px; height: 140px; object-fit: cover; border-radius: $radius-sm; cursor: pointer;
  transition: all .25s $ease-out; border: 1px solid $border-light;
  &:hover { transform: scale(1.03); box-shadow: $shadow-md; }
}
</style>
