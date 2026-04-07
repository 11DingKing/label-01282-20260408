<template>
  <div class="container">
    <div class="rank-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <h2>🏆 排行榜</h2>
        <p>每月更新，上榜用户领专属勋章</p>
      </div>
    </div>
    <el-tabs v-model="tab" class="rank-tabs">
      <el-tab-pane label="💰 积分富豪榜" name="points">
        <div class="rank-list">
          <div v-for="(r, i) in pointsRank" :key="i" class="rank-item" :style="{ animationDelay: i * 0.06 + 's' }">
            <div :class="['rank-medal', i < 3 ? 'medal-' + (i+1) : '']">
              <span v-if="i >= 3">{{ i + 1 }}</span>
              <span v-else class="medal-icon">{{ ['🥇','🥈','🥉'][i] }}</span>
            </div>
            <div class="rank-avatar" :style="{ background: avatarColors[i % avatarColors.length] }">{{ r.nickname ? r.nickname.charAt(0) : '?' }}</div>
            <div class="rank-info">
              <span class="rank-name">{{ r.nickname }}</span>
              <span class="rank-level">LV{{ r.level }}</span>
            </div>
            <div class="rank-score">
              <span class="score-num">{{ r.monthlyPoints }}</span>
              <span class="score-label">本月积分</span>
            </div>
          </div>
          <el-empty v-if="!pointsRank.length" description="暂无排行数据" />
        </div>
      </el-tab-pane>
      <el-tab-pane label="🛍️ 兑换达人榜" name="exchange">
        <div class="rank-list">
          <div v-for="(r, i) in exchangeRank" :key="i" class="rank-item" :style="{ animationDelay: i * 0.06 + 's' }">
            <div :class="['rank-medal', i < 3 ? 'medal-' + (i+1) : '']">
              <span v-if="i >= 3">{{ i + 1 }}</span>
              <span v-else class="medal-icon">{{ ['🥇','🥈','🥉'][i] }}</span>
            </div>
            <div class="rank-avatar" :style="{ background: avatarColors[i % avatarColors.length] }">{{ r.nickname ? r.nickname.charAt(0) : '?' }}</div>
            <div class="rank-info">
              <span class="rank-name">{{ r.nickname }}</span>
              <span class="rank-level">LV{{ r.level }}</span>
            </div>
            <div class="rank-score">
              <span class="score-num">{{ r.exchangeCount }}</span>
              <span class="score-label">次兑换</span>
            </div>
          </div>
          <el-empty v-if="!exchangeRank.length" description="暂无排行数据" />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return {
      tab: 'points', pointsRank: [], exchangeRank: [],
      avatarColors: ['#FF9900', '#3B82F6', '#10B981', '#F59E0B', '#8B5CF6', '#EC4899', '#06B6D4', '#EF4444', '#14B8A6', '#6366F1']
    } },
  async mounted() {
    const [p, e] = await Promise.all([api.getPointsRank(), api.getExchangeRank()])
    this.pointsRank = Array.isArray(p.data) ? p.data : []; this.exchangeRank = Array.isArray(e.data) ? e.data : []
  }
}
</script>

<style lang="scss" scoped>
.rank-banner {
  position: relative; border-radius: $radius-lg; overflow: hidden; padding: 40px 32px; margin-bottom: 20px;
  color: #fff; text-align: center;
}
.banner-bg {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, #FF8C00, #FFD700, #FF6347);
  background-size: 200% 200%;
  animation: gradientShift 6s ease infinite;
}
@keyframes gradientShift { 0%,100% { background-position: 0% 50%; } 50% { background-position: 100% 50%; } }
.banner-content { position: relative; z-index: 1; }
.banner-content h2 { font-size: 28px; font-weight: 700; margin-bottom: 6px; text-shadow: 0 2px 8px rgba(0,0,0,.15); }
.banner-content p { opacity: .9; font-size: 14px; }

.rank-tabs { background: $card-bg; border-radius: $radius; box-shadow: $shadow; padding: 20px 24px; }

.rank-list { margin-top: 8px; }
.rank-item {
  display: flex; align-items: center; gap: 16px; padding: 16px 12px;
  border-bottom: 1px solid $border-light; transition: background .2s;
  animation: fadeInUp .4s ease both;
  &:hover { background: #FAFAFA; }
  &:last-child { border-bottom: none; }
}
.rank-medal {
  width: 36px; height: 36px; border-radius: 50%; background: #F0F0F5; display: flex;
  align-items: center; justify-content: center; font-weight: 700; color: $text-light; font-size: 14px; flex-shrink: 0;
}
.medal-1 { background: linear-gradient(135deg, #FFD700, #FFA500); }
.medal-2 { background: linear-gradient(135deg, #E8E8E8, #C0C0C0); }
.medal-3 { background: linear-gradient(135deg, #DEB887, #CD853F); }
.medal-icon { font-size: 20px; }
.rank-avatar { width: 42px; height: 42px; border-radius: 50%; flex-shrink: 0; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 16px; font-weight: 700; }
.rank-info { flex: 1; display: flex; align-items: center; gap: 8px; }
.rank-name { font-weight: 600; font-size: 14px; color: $text-primary; }
.rank-level { background: $bg-warm; color: $primary-color; padding: 2px 10px; border-radius: 10px; font-size: 11px; font-weight: 600; }
.rank-score { text-align: right; }
.score-num { display: block; font-size: 20px; font-weight: 700; color: $primary-color; letter-spacing: -0.03em; }
.score-label { font-size: 11px; color: $text-light; }
</style>
