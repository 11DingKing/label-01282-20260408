<template>
  <div class="container">
    <div class="game-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <h2>🎰 积分乐园</h2>
        <p>每日免费玩，赢取丰厚积分奖励</p>
      </div>
    </div>
    <div class="game-grid">
      <!-- 大转盘 -->
      <div class="card game-card">
        <h3>🎡 大转盘</h3>
        <p class="game-desc">每日免费1次，分享好友额外+2次</p>
        <div class="wheel-container">
          <canvas ref="wheelCanvas" width="600" height="600" class="wheel-canvas"
            :style="{ transform: `rotate(${wheelAngle}deg)`, transition: spinning ? 'transform 4s cubic-bezier(.17,.67,.12,.99)' : 'none' }" />
          <div class="wheel-pointer" @click="spinWheel"><span>GO</span></div>
        </div>
        <p class="remain">今日剩余: <span>{{ remainTimes }}</span> 次</p>
        <div class="share-row">
          <el-button type="warning" size="small" round @click="shareForExtra" :disabled="shareExtraUsed >= 2" :loading="shareLoading">
            {{ shareExtraUsed >= 2 ? '今日分享已达上限' : '分享好友 +1次机会' }}
          </el-button>
          <span class="share-tip">已分享 {{ shareExtraUsed }}/2 次</span>
        </div>
        <div class="monthly-free-row" v-if="monthlyFreeAvailable">
          <el-button type="danger" size="small" round @click="playMonthlyFree" :loading="monthlyFreeLoading">
            🎁 LV6月度免费抽奖（本月1次）
          </el-button>
        </div>
      </div>
      <!-- 刮刮乐 -->
      <div class="card game-card">
        <h3>🎫 刮刮乐</h3>
        <p class="game-desc">消耗100积分参与，100%中奖</p>
        <div class="scratch-area" @click="playScratch">
          <div v-if="!scratchResult" class="scratch-cover">
            <div class="scratch-shine"></div>
            <span>点击刮开</span>
          </div>
          <div v-else class="scratch-result">
            <span class="prize-text">🎉 {{ scratchResult }}</span>
          </div>
        </div>
        <el-button type="warning" @click="playScratch" :loading="scratchLoading" style="margin-top:16px;width:100%" round>
          花费100积分刮一次
        </el-button>
      </div>
    </div>
    <!-- 中奖记录 -->
    <div class="card">
      <h3>🎯 中奖记录</h3>
      <el-table :data="records" style="margin-top:12px" v-loading="recordLoading">
        <el-table-column label="游戏">
          <template slot-scope="{ row }">{{ row.gameType === 1 ? '🎡 大转盘' : '🎫 刮刮乐' }}</template>
        </el-table-column>
        <el-table-column prop="prizeName" label="奖品" />
        <el-table-column label="积分">
          <template slot-scope="{ row }"><span class="points-text">+{{ row.prizePoints }}</span></template>
        </el-table-column>
        <el-table-column label="时间">
          <template slot-scope="{ row }">{{ row.createdAt | formatTime }}</template>
        </el-table-column>
      </el-table>
    </div>
    <!-- 中奖弹窗 -->
    <el-dialog :visible.sync="showPrize" width="380px" center :show-close="false">
      <div class="prize-dialog">
        <div class="prize-firework">🎉</div>
        <h2>恭喜中奖</h2>
        <p class="prize-name">{{ currentPrize }}</p>
        <el-button type="primary" @click="showPrize = false" round style="width:160px">太棒了</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      prizes: [], remainTimes: 0, wheelAngle: 0, spinning: false,
      showPrize: false, currentPrize: '',
      scratchResult: null, scratchLoading: false,
      records: [], recordLoading: false,
      shareExtraUsed: 0, shareLoading: false,
      monthlyFreeAvailable: false, monthlyFreeLoading: false,
      colors: ['#FF9900', '#FFD700', '#00C48C', '#3B82F6', '#8B5CF6', '#FF4757', '#E6A23C', '#06B6D4']
    }
  },
  async mounted() {
    try {
      const res = await api.getWheelInfo()
      if (!res._error && res.data) {
        this.prizes = res.data.prizes || []
        this.remainTimes = (res.data.maxTimes || 3) - (res.data.todayCount || 0)
        this.shareExtraUsed = res.data.shareExtraUsed || 0
        this.monthlyFreeAvailable = res.data.monthlyFreeAvailable || false
      }
    } catch (e) {}
    this.$nextTick(() => this.drawWheel())
    this.loadRecords()
  },
  watch: {
    prizes() { this.$nextTick(() => this.drawWheel()) }
  },
  methods: {
    drawWheel() {
      const canvas = this.$refs.wheelCanvas
      if (!canvas || !this.prizes.length) return
      const ctx = canvas.getContext('2d')
      const size = 600
      const cx = size / 2, cy = size / 2, r = 280
      const count = this.prizes.length
      const sliceAngle = (2 * Math.PI) / count

      ctx.clearRect(0, 0, size, size)

      // Outer ring
      ctx.beginPath()
      ctx.arc(cx, cy, 298, 0, 2 * Math.PI)
      ctx.fillStyle = '#FFD700'
      ctx.fill()
      ctx.beginPath()
      ctx.arc(cx, cy, 290, 0, 2 * Math.PI)
      ctx.fillStyle = '#FF9900'
      ctx.fill()

      // Draw all sectors first
      for (let i = 0; i < count; i++) {
        const startAngle = sliceAngle * i - Math.PI / 2
        const endAngle = startAngle + sliceAngle
        ctx.beginPath()
        ctx.moveTo(cx, cy)
        ctx.arc(cx, cy, r, startAngle, endAngle)
        ctx.closePath()
        ctx.fillStyle = this.colors[i % this.colors.length]
        ctx.fill()
        ctx.strokeStyle = 'rgba(255,255,255,0.4)'
        ctx.lineWidth = 2
        ctx.stroke()
      }

      // Draw ALL text on top of sectors (so no sector covers text)
      for (let i = 0; i < count; i++) {
        const startAngle = sliceAngle * i - Math.PI / 2
        const midAngle = startAngle + sliceAngle / 2
        const textR = r * 0.6

        ctx.save()
        ctx.translate(cx, cy)
        ctx.rotate(midAngle)
        ctx.fillStyle = '#fff'
        ctx.textAlign = 'center'
        ctx.textBaseline = 'middle'
        ctx.shadowColor = 'rgba(0,0,0,0.3)'
        ctx.shadowBlur = 2

        const text = this.prizes[i].name || ''
        // Auto-fit: measure and shrink
        let fs = 20
        ctx.font = 'bold ' + fs + 'px "PingFang SC","Microsoft YaHei",sans-serif'
        const maxW = r * 0.42
        while (ctx.measureText(text).width > maxW && fs > 10) {
          fs--
          ctx.font = 'bold ' + fs + 'px "PingFang SC","Microsoft YaHei",sans-serif'
        }
        ctx.fillText(text, textR, 0)
        ctx.shadowBlur = 0
        ctx.restore()
      }

      // Center circle
      ctx.beginPath()
      ctx.arc(cx, cy, 44, 0, 2 * Math.PI)
      ctx.fillStyle = '#fff'
      ctx.fill()
    },
    async spinWheel() {
      if (this.spinning) return
      if (this.remainTimes <= 0) return this.$message.warning('今日次数已用完')
      this.spinning = true
      try {
        const res = await api.playWheel()
        const prize = res.data.prize
        this.remainTimes = res.data.remainTimes
        const idx = this.prizes.findIndex(p => p.id === prize.id)
        const angle = 360 / this.prizes.length
        this.wheelAngle = this.wheelAngle + 1440 + (360 - angle * idx - angle / 2)
        setTimeout(() => {
          this.currentPrize = prize.name + (prize.points > 0 ? ` (+${prize.points}积分)` : '')
          this.showPrize = true
          this.spinning = false
          this.loadRecords()
          const u = this.$store.state.user
          if (u) { u.points += prize.points; this.$store.commit('SET_USER', { ...u }) }
        }, 4200)
      } catch (e) { this.spinning = false }
    },
    async playScratch() {
      this.scratchResult = null
      this.scratchLoading = true
      try {
        const res = await api.playScratch()
        this.scratchResult = res.data.prize.name + (res.data.prize.points > 0 ? ` (+${res.data.prize.points}积分)` : '')
        this.currentPrize = this.scratchResult
        this.showPrize = true
        this.loadRecords()
      } finally { this.scratchLoading = false }
    },
    async loadRecords() {
      this.recordLoading = true
      try { const res = await api.getGameRecords({ page: 1, size: 20 }); this.records = res.data.records || [] }
      finally { this.recordLoading = false }
    },
    async shareForExtra() {
      this.shareLoading = true
      try {
        const res = await api.shareForExtraTimes()
        this.shareExtraUsed = res.data.extraTimes
        this.remainTimes = res.data.remainTimes
        this.$message.success(res.data.message)
      } finally { this.shareLoading = false }
    },
    async playMonthlyFree() {
      this.monthlyFreeLoading = true
      try {
        const res = await api.playWheelMonthlyFree()
        const prize = res.data.prize
        this.monthlyFreeAvailable = false
        this.currentPrize = '[月度免费] ' + prize.name + (prize.points > 0 ? ` (+${prize.points}积分)` : '')
        this.showPrize = true
        this.loadRecords()
      } finally { this.monthlyFreeLoading = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.game-banner {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
  padding: 32px 24px;
  .banner-bg {
    position: absolute; inset: 0;
    background: linear-gradient(135deg, #FF9900, #FF5000);
    z-index: 0;
  }
  .banner-content {
    position: relative; z-index: 1; color: #fff; text-align: center;
    h2 { font-size: 24px; margin-bottom: 6px; }
    p { opacity: 0.9; font-size: 14px; }
  }
}
.game-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}
.game-card {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  h3 { font-size: 18px; margin-bottom: 4px; }
  .game-desc { color: #999; font-size: 13px; margin-bottom: 16px; }
}
.wheel-container {
  position: relative;
  width: 380px;
  height: 380px;
  margin: 0 auto 12px;
}
.wheel-canvas {
  width: 380px;
  height: 380px;
}
.wheel-pointer {
  position: absolute;
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  width: 60px; height: 60px;
  background: linear-gradient(135deg, #FF9900, #FF5000);
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 12px rgba(255,80,0,0.4);
  z-index: 2;
  transition: transform 0.2s;
  &:hover { transform: translate(-50%, -50%) scale(1.08); }
  span { color: #fff; font-size: 18px; font-weight: 700; }
}
.remain {
  color: #666; font-size: 14px; margin: 8px 0;
  span { color: #FF9900; font-weight: 700; font-size: 18px; }
}
.share-row {
  margin-top: 8px;
  display: flex; align-items: center; justify-content: center; gap: 8px;
  .share-tip { color: #999; font-size: 12px; }
}
.monthly-free-row { margin-top: 10px; }
.scratch-area {
  width: 240px; height: 160px;
  margin: 0 auto;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}
.scratch-cover {
  width: 100%; height: 100%;
  background: linear-gradient(135deg, #C0C0C0, #A0A0A0);
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 18px; font-weight: 600;
  position: relative; overflow: hidden;
  .scratch-shine {
    position: absolute; inset: 0;
    background: linear-gradient(120deg, transparent 30%, rgba(255,255,255,0.3) 50%, transparent 70%);
    background-size: 200% 100%;
    animation: shimmer 2s infinite;
  }
  span { position: relative; z-index: 1; }
}
.scratch-result {
  width: 100%; height: 100%;
  background: linear-gradient(135deg, #FFF8F0, #FFF0E0);
  display: flex; align-items: center; justify-content: center;
  .prize-text { font-size: 20px; font-weight: 700; color: #FF9900; }
}
.prize-dialog {
  text-align: center; padding: 12px 0;
  .prize-firework { font-size: 48px; margin-bottom: 8px; }
  h2 { font-size: 22px; color: #333; margin-bottom: 12px; }
  .prize-name { font-size: 18px; color: #FF9900; font-weight: 700; margin-bottom: 20px; }
}
@media (max-width: 768px) {
  .game-grid { grid-template-columns: 1fr; }
  .wheel-container { width: 280px; height: 280px; }
  .wheel-canvas { width: 280px; height: 280px; }
}
</style>
