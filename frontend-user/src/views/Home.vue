<template>
  <div class="home">
    <div class="container">
      <!-- Banner + Side Category (淘宝风格) -->
      <div class="hero-section">
        <div class="side-category">
          <div class="cat-item" v-for="c in sideCategories" :key="c.id" @click="$router.push('/category?id=' + c.id)" @mouseenter="activeCat = c.id" @mouseleave="activeCat = null">
            <span>{{ c.name }}</span>
            <i class="el-icon-arrow-right"></i>
            <!-- 淘宝风格二级分类飞出菜单 -->
            <transition name="flyout">
              <div class="cat-flyout" v-show="activeCat === c.id && getSubCats(c.id).length" @mouseenter="activeCat = c.id" @mouseleave="activeCat = null">
                <div class="flyout-inner">
                  <span class="flyout-tag" v-for="sub in getSubCats(c.id)" :key="sub.id" @click.stop="$router.push('/category?id=' + sub.id)">{{ sub.name }}</span>
                </div>
              </div>
            </transition>
          </div>
        </div>
        <el-carousel height="400px" class="banner" indicator-position="outside">
          <el-carousel-item v-for="(b, i) in banners" :key="i">
            <div class="banner-item" :style="{ background: b.bg }">
              <div class="banner-text"><h2>{{ b.title }}</h2><p>{{ b.desc }}</p></div>
            </div>
          </el-carousel-item>
        </el-carousel>
        <div class="side-panel">
          <div class="user-mini-card" v-if="isLoggedIn">
            <img :src="user.avatar || '/uploads/default-avatar.png'" class="mini-avatar" />
            <p class="mini-name">{{ user.nickname }}</p>
            <div class="mini-level">LV{{ user.level }}</div>
            <p class="mini-points">{{ user.points | points }} 积分</p>
          </div>
          <div class="user-mini-card" v-else>
            <p style="margin-bottom:12px">Hi，欢迎来到积分商城</p>
            <div style="display:flex;gap:8px;flex-wrap:nowrap;justify-content:center">
              <el-button type="primary" size="mini" @click="$router.push('/login')">登录</el-button>
              <el-button size="mini" @click="$router.push('/register')">注册</el-button>
            </div>
          </div>
          <div class="side-notice">
            <h4>📢 公告</h4>
            <p>周六积分翻倍日</p>
            <p>LV5+每月领500补贴</p>
          </div>
        </div>
      </div>

      <!-- Quick Entry -->
      <div class="quick-entry">
        <div class="entry-item" v-for="e in entries" :key="e.path" @click="$router.push(e.path)">
          <span class="entry-icon">{{ e.icon }}</span>
          <span class="entry-label">{{ e.name }}</span>
        </div>
      </div>
      <div class="section">
        <div class="section-header">
          <div class="section-title">⚡ 限时秒杀</div>
          <div class="countdown" v-if="countdown">距结束 <span class="cd-num">{{ countdown.h }}</span>:<span class="cd-num">{{ countdown.m }}</span>:<span class="cd-num">{{ countdown.s }}</span></div>
          <router-link to="/seckill" class="more">更多 &gt;</router-link>
        </div>
        <div class="seckill-list">
          <div v-for="s in seckills" :key="s.seckill.id" class="seckill-item" @click="$router.push(`/product/${s.product.id}`)">
            <img :src="s.product.mainImage" @error="$event.target.src='/api/placeholder/400x400?text=商品图片&cid=0&seed=0'" />
            <div class="seckill-info">
              <span class="seckill-price"><b>{{ s.seckill.seckillPoints }}</b> 积分</span>
              <span class="seckill-origin">原{{ s.product.pointsPrice }}积分</span>
              <el-progress :percentage="Math.round(s.seckill.soldCount / s.seckill.seckillStock * 100)" :stroke-width="12" color="#ff9900" :show-text="false" />
              <span class="seckill-pct">已抢{{ Math.round(s.seckill.soldCount / s.seckill.seckillStock * 100) }}%</span>
            </div>
          </div>
        </div>
      </div>
      <div class="section">
        <div class="section-header"><div class="section-title">🔥 热门兑换</div></div>
        <div class="product-grid">
          <product-card v-for="p in hotProducts" :key="p.id" :product="p" />
        </div>
      </div>
      <div class="section">
        <div class="section-header"><div class="section-title">✨ 新品兑换</div></div>
        <div class="product-grid">
          <product-card v-for="p in newProducts" :key="p.id" :product="p" />
        </div>
      </div>
      <div class="section">
        <div class="section-header"><div class="section-title">🏅 等级特权</div></div>
        <div class="level-cards">
          <div v-for="l in levels" :key="l.level" class="level-card" :class="['lv' + l.level, { current: isLoggedIn && user && user.level === l.level }]">
            <div class="level-badge">LV{{ l.level }}</div>
            <div class="level-name">{{ l.name }}</div>
            <ul class="level-perks"><li v-for="(p, i) in l.perks" :key="i">{{ p }}</li></ul>
          </div>
        </div>
      </div>
      <transition name="fade">
        <div class="back-top" v-show="showBackTop" @click="scrollTop"><i class="el-icon-arrow-up"></i></div>
      </transition>
    </div>
  </div>
</template>


<script>
import api from '@/api'
import { mapState, mapGetters } from 'vuex'
import ProductCard from '@/components/ProductCard.vue'
export default {
  components: { ProductCard },
  data() {
    return {
      activeCat: null, showBackTop: false, countdown: null, countdownTimer: null,
      banners: [
        { title: '积分乐园开放', desc: '大转盘、刮刮乐，每日免费玩', bg: 'linear-gradient(135deg, #B91C1C, #7F1D1D)' },
        { title: '签到赢积分', desc: '连续签到7天额外+200积分', bg: 'linear-gradient(135deg, #1E3A5F, #0F172A)' },
        { title: '周六积分翻倍日', desc: '所有积分获取翻倍，不要错过', bg: 'linear-gradient(135deg, #6B21A8, #3B0764)' }
      ],
      entries: [
        { icon: '📅', name: '每日签到', path: '/points' },
        { icon: '🎰', name: '积分乐园', path: '/game' },
        { icon: '📋', name: '任务中心', path: '/tasks' },
        { icon: '⚡', name: '限时秒杀', path: '/seckill' },
        { icon: '🏆', name: '排行榜', path: '/rank' },
        { icon: '🏅', name: '等级特权', path: '/user' }
      ],
      levels: [
        { level: 1, name: '新手', perks: ['签到+50积分', '基础权益'] },
        { level: 2, name: '铜牌', perks: ['兑换9.5折', '基础权益'] },
        { level: 3, name: '银牌', perks: ['签到翻倍', '转盘+1次'] },
        { level: 4, name: '金牌', perks: ['新品优先', '售后免审', '免运费'] },
        { level: 5, name: '钻石', perks: ['月领500补贴', '60天过期预警', '免运费'] },
        { level: 6, name: '至尊', perks: ['专属客服', '幸运专属券', '抽奖保底', '免运费'] }
      ],
      sideCategories: [], allCategories: [], hotProducts: [], newProducts: [], seckills: []
    }
  },
  computed: { ...mapState(['user']), ...mapGetters(['isLoggedIn']) },
  mounted() { this.loadData(); window.addEventListener('scroll', this.onScroll); this.startCountdown() },
  beforeDestroy() { window.removeEventListener('scroll', this.onScroll); if (this.countdownTimer) clearInterval(this.countdownTimer) },
  methods: {
    async loadData() {
      try {
        const [hot, fresh, sk, cats] = await Promise.all([
          api.getProducts({ page: 1, size: 10, sort: 'sales' }),
          api.getProducts({ page: 1, size: 10 }),
          api.getSeckills(),
          api.getCategories()
        ])
        this.hotProducts = hot.data.records || []
        this.newProducts = fresh.data.records || []
        this.seckills = (Array.isArray(sk.data) ? sk.data : []).slice(0, 4)
        this.allCategories = Array.isArray(cats.data) ? cats.data : []
        this.sideCategories = this.allCategories.filter(c => c.parentId === 0).slice(0, 10)
      } catch (e) {}
    },
    onScroll() { this.showBackTop = window.scrollY > 400 },
    getSubCats(pid) { return this.allCategories.filter(c => c.parentId === pid) },
    scrollTop() { window.scrollTo({ top: 0, behavior: 'smooth' }) },
    startCountdown() {
      const update = () => {
        const now = new Date(), end = new Date(now); end.setHours(23,59,59,999)
        const d = Math.max(0, Math.floor((end - now) / 1000))
        this.countdown = { h: String(Math.floor(d/3600)).padStart(2,'0'), m: String(Math.floor((d%3600)/60)).padStart(2,'0'), s: String(d%60).padStart(2,'0') }
      }
      update(); this.countdownTimer = setInterval(update, 1000)
    }
  }
}
</script>


<style lang="scss" scoped>
.hero-section { display: flex; gap: 0; margin-bottom: 12px; height: 400px; position: relative; }
.side-category {
  width: 210px; background: rgba(0,0,0,.75); padding: 6px 0; flex-shrink: 0;
  border-radius: 4px 0 0 4px;
  overflow: visible !important;
  position: relative;
  z-index: 10;
}
.cat-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 11px 16px; color: rgba(255,255,255,.95); font-size: 13px;
  cursor: pointer; transition: all .15s; position: relative;
  &:hover { background: rgba(255,80,0,.85); padding-left: 20px; }
  i { font-size: 12px; opacity: .5; }
}
.cat-flyout {
  position: absolute; left: 210px; top: 0; width: 480px; min-height: 400px;
  background: #fff; border: 1px solid #e8e8e8;
  box-shadow: 4px 0 20px rgba(0,0,0,.15);
  z-index: 999; border-radius: 0 4px 4px 0; padding: 20px 24px;
}
.flyout-inner { display: flex; flex-wrap: wrap; gap: 10px; align-content: flex-start; }
.flyout-tag {
  display: inline-block; padding: 6px 14px; background: #f5f5f5;
  border-radius: 14px; font-size: 13px; color: #333; cursor: pointer; transition: all .15s;
  &:hover { background: #fff5f0; color: #FF9900; }
}
.flyout-enter-active, .flyout-leave-active { transition: opacity .15s, transform .15s; }
.flyout-enter, .flyout-leave-to { opacity: 0; transform: translateX(-6px); }
.banner { flex: 1; overflow: hidden; position: relative; z-index: 1; }
.banner-item {
  height: 400px; display: flex; align-items: center; justify-content: center; color: #fff; position: relative;
  &::after { content: ''; position: absolute; inset: 0; background: rgba(0,0,0,.3); pointer-events: none; }
}
.banner-text {
  text-align: center; position: relative; z-index: 2;
  h2 { font-size: 42px; font-weight: 800; margin-bottom: 14px; text-shadow: 0 3px 12px rgba(0,0,0,.6), 0 1px 3px rgba(0,0,0,.4); letter-spacing: 2px; }
  p { font-size: 18px; text-shadow: 0 2px 6px rgba(0,0,0,.5); background: rgba(0,0,0,.3); display: inline-block; padding: 6px 20px; border-radius: 20px; }
}
.side-panel { width: 200px; flex-shrink: 0; display: flex; flex-direction: column; position: relative; z-index: 1; }
.user-mini-card {
  background: #fff; border-radius: 0 4px 0 0; padding: 20px 14px; text-align: center;
  flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; border-left: 1px solid #f0f0f0;
  .el-button + .el-button { margin-left: 0; }
}
.mini-avatar { width: 48px; height: 48px; border-radius: 50%; object-fit: cover; border: 2px solid #FF9900; margin-bottom: 6px; }
.mini-name { font-weight: 600; font-size: 14px; margin-bottom: 4px; color: #333; }
.mini-level { background: #FF9900; color: #fff; padding: 1px 10px; border-radius: 10px; font-size: 11px; margin-bottom: 6px; display: inline-block; }
.mini-points { color: #FF9900; font-weight: 700; font-size: 16px; }
.side-notice {
  background: #FFFAF5; border-radius: 0 0 4px 0; padding: 14px; flex: 1;
  border-left: 1px solid #f0f0f0; border-top: 1px solid #f0f0f0;
  h4 { font-size: 13px; margin-bottom: 8px; color: #333; }
  p { font-size: 12px; color: #666; margin-bottom: 4px; line-height: 1.6; padding-left: 12px; position: relative;
    &::before { content: '•'; position: absolute; left: 0; color: #FF9900; font-weight: bold; }
  }
}
.quick-entry { display: flex; justify-content: space-around; padding: 16px 0; margin-bottom: 4px; background: #fff; border-radius: 4px; }
.entry-item { display: flex; flex-direction: column; align-items: center; gap: 6px; cursor: pointer; padding: 10px 16px; border-radius: 4px; transition: all .2s; &:hover { background: #fff5f0; } }
.entry-icon { font-size: 28px; }
.entry-label { font-size: 12px; color: #666; }
.section { margin-top: 16px; }
.section-header { display: flex; align-items: center; margin-bottom: 12px; gap: 16px; }
.section-title { font-size: 18px; font-weight: 700; color: #222; }
.more { color: #999; font-size: 13px; margin-left: auto; &:hover { color: #FF9900; } }
.countdown { display: flex; align-items: center; gap: 3px; font-size: 13px; color: #666; }
.cd-num { background: #222; color: #fff; padding: 2px 5px; border-radius: 2px; font-weight: 700; font-size: 13px; font-family: 'Menlo', monospace; min-width: 22px; text-align: center; }
.product-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 12px; }
.seckill-list { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.seckill-item { background: #fff; border-radius: 4px; overflow: hidden; cursor: pointer; transition: all .2s; &:hover { box-shadow: 0 4px 16px rgba(0,0,0,.1); transform: translateY(-2px); } }
.seckill-item img { width: 100%; aspect-ratio: 1; object-fit: cover; }
.seckill-info { padding: 10px; text-align: center; }
.seckill-price { color: #FF9900; font-size: 16px; display: block; b { font-size: 22px; } }
.seckill-origin { color: #999; font-size: 12px; text-decoration: line-through; display: block; margin: 2px 0 6px; }
.seckill-pct { font-size: 11px; color: #999; }
.level-cards { display: grid; grid-template-columns: repeat(6, 1fr); gap: 10px; }
.level-card { background: #fff; border-radius: 4px; padding: 16px 10px; text-align: center; transition: all .2s; border: 2px solid transparent; &:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,.08); } &.current { border-color: #FF9900; } }
.level-badge { width: 42px; height: 42px; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 6px; font-weight: 700; color: #fff; font-size: 13px; }
.lv1 .level-badge { background: #bbb; } .lv2 .level-badge { background: #cd7f32; } .lv3 .level-badge { background: #c0c0c0; }
.lv4 .level-badge { background: #ffd700; } .lv5 .level-badge { background: #00bcd4; } .lv6 .level-badge { background: #e91e63; }
.level-name { font-weight: 600; margin-bottom: 6px; font-size: 14px; color: #333; }
.level-perks { list-style: none; padding: 0; li { font-size: 11px; color: #999; line-height: 1.7; } }
.site-footer { background: #f5f5f5; border-top: 1px solid #e8e8e8; margin-top: 32px; padding: 24px 0; }
.footer-inner { text-align: center; }
.footer-links { margin-bottom: 10px; a { color: #666; font-size: 13px; &:hover { color: #FF9900; } } span { color: #ddd; margin: 0 10px; font-size: 12px; } }
.footer-copy { color: #999; font-size: 12px; }
.back-top { position: fixed; right: 20px; bottom: 80px; width: 40px; height: 40px; background: #fff; border: 1px solid #e8e8e8; border-radius: 4px; display: flex; align-items: center; justify-content: center; cursor: pointer; z-index: 99; transition: all .2s; i { font-size: 18px; color: #666; } &:hover { border-color: #FF9900; i { color: #FF9900; } } }
.fade-enter-active, .fade-leave-active { transition: opacity .2s; }
.fade-enter, .fade-leave-to { opacity: 0; }
</style>
