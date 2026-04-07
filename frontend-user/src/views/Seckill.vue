<template>
  <div class="container">
    <div class="seckill-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <h2>⚡ 限时秒杀</h2>
        <p>每天 10:00 / 16:00 / 20:00 开抢，超低积分兑换</p>
      </div>
    </div>
    <div class="time-slots">
      <div v-for="t in timeSlots" :key="t.time" :class="['slot', { active: t.time === currentSlot }]" @click="currentSlot = t.time">
        <span class="slot-time">{{ t.time }}</span>
        <span class="slot-label">{{ t.label }}</span>
      </div>
    </div>
    <div class="seckill-grid" v-if="seckills.length">
      <div v-for="s in seckills" :key="s.seckill.id" class="card seckill-card">
        <div class="sk-img-wrap">
          <img :src="s.product.mainImage" />
          <div class="sk-discount">{{ Math.round(s.seckill.seckillPoints / s.product.pointsPrice * 10) }}折</div>
        </div>
        <div class="sk-info">
          <h4>{{ s.product.name }}</h4>
          <div class="price-row">
            <span class="sk-price">{{ s.seckill.seckillPoints }} <small>积分</small></span>
            <span class="origin-price">{{ s.product.pointsPrice }}</span>
          </div>
          <el-progress :percentage="Math.round(s.seckill.soldCount / s.seckill.seckillStock * 100)" :stroke-width="10" color="#ff9900" :show-text="false" style="margin:8px 0 4px" />
          <p class="stock-info">已抢{{ s.seckill.soldCount }}/{{ s.seckill.seckillStock }}</p>
          <el-button type="danger" size="small" :disabled="s.seckill.soldCount >= s.seckill.seckillStock" @click="$router.push(`/product/${s.product.id}`)" style="width:100%" round>
            {{ s.seckill.soldCount >= s.seckill.seckillStock ? '已抢完' : '立即抢购' }}
          </el-button>
        </div>
      </div>
    </div>
    <el-empty v-if="!seckills.length" description="暂无秒杀活动" />
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      seckills: [], currentSlot: '',
      timeSlots: [
        { time: '10:00', label: '上午场' },
        { time: '16:00', label: '下午场' },
        { time: '20:00', label: '晚间场' }
      ]
    }
  },
  async mounted() {
    const h = new Date().getHours()
    this.currentSlot = h >= 20 ? '20:00' : h >= 16 ? '16:00' : '10:00'
    const res = await api.getSeckills()
    if (!res._error) this.seckills = Array.isArray(res.data) ? res.data : []
  }
}
</script>

<style lang="scss" scoped>
.seckill-banner {
  position: relative; border-radius: $radius-lg; overflow: hidden; padding: 40px 32px;
  margin-bottom: 20px; color: #fff; text-align: center;
}
.seckill-banner .banner-bg {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, #FF4757 0%, #FF6B81 30%, #FF9900 100%);
  background-size: 200% 200%;
  animation: gradientShift 6s ease infinite;
}
@keyframes gradientShift { 0%,100% { background-position: 0% 50%; } 50% { background-position: 100% 50%; } }
.seckill-banner .banner-content { position: relative; z-index: 1; }
.seckill-banner h2 { font-size: 28px; font-weight: 700; margin-bottom: 6px; text-shadow: 0 2px 8px rgba(0,0,0,.15); }
.seckill-banner p { opacity: .9; }

.time-slots { display: flex; gap: 16px; justify-content: center; margin: 0 0 24px; }
.slot {
  padding: 12px 32px; border-radius: $radius-xl; background: $card-bg; cursor: pointer;
  font-weight: 500; box-shadow: $shadow; transition: all .25s $ease-out; text-align: center;
  &.active { background: linear-gradient(135deg, $primary-color, $primary-light); color: #fff; box-shadow: $shadow-glow; }
  &:hover:not(.active) { transform: translateY(-2px); box-shadow: $shadow-md; }
}
.slot-time { display: block; font-size: 18px; font-weight: 700; }
.slot-label { display: block; font-size: 12px; opacity: .8; margin-top: 2px; }

.seckill-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.seckill-card {
  text-align: center; transition: all .3s $ease-out;
  &:hover { transform: translateY(-4px); box-shadow: $shadow-md; }
}
.sk-img-wrap { position: relative; overflow: hidden; border-radius: $radius-sm; margin: -20px -20px 0; }
.sk-img-wrap img { width: 100%; aspect-ratio: 1; object-fit: cover; transition: transform .4s $ease-out; }
.seckill-card:hover .sk-img-wrap img { transform: scale(1.05); }
.sk-discount {
  position: absolute; top: 10px; right: 10px;
  background: linear-gradient(135deg, #FF4757, #FF6B81);
  color: #fff; font-size: 12px; padding: 4px 10px; border-radius: $radius-sm; font-weight: 700;
}
.sk-info { padding-top: 14px; }
.seckill-card h4 { margin: 0 0 8px; font-size: 14px; font-weight: 500; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.price-row { display: flex; align-items: baseline; justify-content: center; gap: 8px; }
.sk-price { color: $primary-color; font-size: 22px; font-weight: 700; letter-spacing: -0.03em; small { font-size: 12px; font-weight: 400; } }
.origin-price { color: $text-light; text-decoration: line-through; font-size: 13px; }
.stock-info { color: $text-light; font-size: 12px; margin-bottom: 10px; }
</style>
