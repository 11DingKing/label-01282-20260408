<template>
  <div class="header-wrapper">
    <!-- 淘宝顶部条 -->
    <div class="header-top">
      <div class="container top-bar">
        <div class="top-left">
          <span v-if="isLoggedIn">Hi, <b>{{ user.nickname }}</b> <span class="top-level">LV{{ user.level }}</span></span>
          <template v-else>
            <router-link to="/login">亲，请登录</router-link>
            <span class="top-sep">|</span>
            <router-link to="/register">免费注册</router-link>
          </template>
        </div>
        <div class="top-right">
          <router-link to="/orders">我的订单</router-link>
          <span class="top-sep">|</span>
          <el-dropdown trigger="hover" @command="handleDrop">
            <span class="top-drop">我的积分商城 <i class="el-icon-arrow-down"></i></span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="/orders">已买到的宝贝</el-dropdown-item>
              <el-dropdown-item command="/favorites">我的收藏</el-dropdown-item>
              <el-dropdown-item command="/cart">购物车</el-dropdown-item>
              <el-dropdown-item command="/points">积分中心</el-dropdown-item>
              <el-dropdown-item command="/game">积分乐园</el-dropdown-item>
              <el-dropdown-item command="/tasks">任务中心</el-dropdown-item>
              <el-dropdown-item command="/shares">晒单广场</el-dropdown-item>
              <el-dropdown-item command="/user">个人中心</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
          <span class="top-sep">|</span>
          <router-link to="/messages"><i class="el-icon-bell"></i> 消息<el-badge :value="unreadCount" :hidden="!unreadCount" class="msg-badge" /></router-link>
          <span class="top-sep">|</span>
          <router-link to="/points/rules">积分规则</router-link>
          <span class="top-sep">|</span>
          <router-link to="/help">好友助力</router-link>
          <template v-if="isLoggedIn">
            <span class="top-sep">|</span>
            <a @click="logout" style="cursor:pointer">退出</a>
          </template>
        </div>
      </div>
    </div>
    <!-- 主栏：Logo + 搜索 + 购物车 -->
    <div class="header-main">
      <div class="container main-bar">
        <router-link to="/" class="logo">
          <span class="logo-icon">🎁</span>
          <div class="logo-text-group">
            <span class="logo-text">积分福利商城</span>
            <span class="logo-sub">POINTS MALL</span>
          </div>
        </router-link>
        <div class="search-area">
          <div class="search-box">
            <el-input v-model="keyword" placeholder="搜索商品、积分好物..." @keyup.enter.native="doSearch" clearable>
              <el-button slot="append" @click="doSearch">搜索</el-button>
            </el-input>
          </div>
          <div class="hot-words">
            <span @click="searchWord('手机壳')">手机壳</span>
            <span @click="searchWord('保温杯')">保温杯</span>
            <span @click="searchWord('零食大礼包')">零食大礼包</span>
            <span @click="searchWord('数据线')">数据线</span>
          </div>
        </div>
        <router-link to="/cart" class="cart-btn">
          <i class="el-icon-shopping-cart-2"></i>
          <span>购物车</span>
          <el-badge :value="cartCount" :hidden="!cartCount" />
        </router-link>
      </div>
    </div>

    <!-- 导航条 -->
    <div class="header-nav">
      <div class="container nav-bar">
        <router-link to="/" class="nav-item">首页</router-link>
        <router-link to="/category" class="nav-item">全部分类</router-link>
        <router-link to="/seckill" class="nav-item hot">⚡限时秒杀</router-link>
        <router-link to="/game" class="nav-item">积分乐园</router-link>
        <router-link to="/tasks" class="nav-item">任务中心</router-link>
        <router-link to="/points" class="nav-item">积分中心</router-link>
        <router-link to="/rank" class="nav-item">排行榜</router-link>
        <router-link to="/shares" class="nav-item">晒单广场</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState, mapGetters } from 'vuex'
import api from '@/api'
export default {
  data() { return { keyword: '', unreadCount: 0 } },
  computed: { ...mapState(['user', 'cartCount']), ...mapGetters(['isLoggedIn']) },
  watch: { isLoggedIn(val) { if (val) this.loadData() } },
  mounted() { if (this.isLoggedIn) this.loadData() },
  methods: {
    doSearch() { if (this.keyword.trim()) this.$router.push({ path: '/search', query: { q: this.keyword } }) },
    searchWord(w) { this.keyword = w; this.doSearch() },
    handleDrop(path) { if (this.$route.path !== path) this.$router.push(path) },
    async loadData() {
      try {
        const cart = await api.getCart()
        if (!cart._error) this.$store.commit('SET_CART_COUNT', Array.isArray(cart.data) ? cart.data.length : 0)
        const msg = await api.getUnreadCount()
        if (!msg._error) this.unreadCount = msg.data || 0
      } catch (e) {}
    },
    logout() { this.$store.commit('LOGOUT'); this.$router.push('/') }
  }
}
</script>

<style lang="scss" scoped>
.header-wrapper {
  background: $card-bg;
  box-shadow: 0 2px 4px rgba(0,0,0,.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

/* ===== 顶部条 - 淘宝风格 ===== */
.header-top { background: #f5f5f5; border-bottom: 1px solid #e8e8e8; font-size: 12px; line-height: 1; }
.top-bar { display: flex; justify-content: space-between; align-items: center; height: 30px; color: #666; }
.top-bar a { color: #666; transition: color .15s; &:hover { color: $primary-color; } }
.top-left { display: flex; align-items: center; gap: 0; b { color: $primary-color; } }
.top-level { background: $primary-color; color: #fff; padding: 1px 5px; border-radius: 2px; font-size: 10px; margin-left: 4px; font-weight: 600; }
.top-sep { color: #ddd; margin: 0 8px; }
.top-right { display: flex; align-items: center; }
.top-drop { color: #666; cursor: pointer; font-size: 12px; &:hover { color: $primary-color; } i { font-size: 10px; } }
.msg-badge { margin-left: 2px; }

/* ===== 主栏 ===== */
.main-bar { display: flex; align-items: center; height: 100px; gap: 40px; }
.logo { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }
.logo-icon { font-size: 36px; }
.logo-text-group { display: flex; flex-direction: column; }
.logo-text { font-size: 22px; font-weight: 700; color: $primary-color; letter-spacing: -0.02em; line-height: 1.2; }
.logo-sub { font-size: 10px; color: #999; letter-spacing: 0.15em; }

.search-area { flex: 1; }
.search-box ::v-deep .el-input__inner {
  height: 40px;
  border: 2px solid $primary-color;
  border-right: none;
  border-radius: 0;
  &:focus { box-shadow: none; }
}
.search-box ::v-deep .el-input-group__append {
  background: $primary-color;
  border: 2px solid $primary-color;
  border-radius: 0;
  color: #fff;
  padding: 0 20px;
  font-size: 14px;
  font-weight: 600;
  .el-button { color: #fff; font-weight: 600; }
}
.hot-words { margin-top: 6px; display: flex; gap: 12px; span { font-size: 12px; color: #999; cursor: pointer; &:hover { color: $primary-color; } } }

.cart-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 16px;
  height: 40px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  color: #333;
  font-weight: 500;
  font-size: 13px;
  flex-shrink: 0;
  transition: all .2s;
  background: #fff;
  position: relative;
  &:hover { border-color: $primary-color; color: $primary-color; background: #FFF8F0; }
  i { font-size: 18px; color: $primary-color; }
  .el-badge { margin-left: -2px; }
}

/* ===== 导航条 ===== */
.header-nav { background: $primary-color; }
.nav-bar { display: flex; height: 40px; align-items: center; }
.nav-item {
  padding: 0 18px;
  height: 40px;
  line-height: 40px;
  font-size: 14px;
  color: rgba(255,255,255,.9);
  font-weight: 500;
  transition: all .15s;
  &:hover, &.router-link-exact-active { color: #fff; background: rgba(0,0,0,.08); }
  &.router-link-exact-active { font-weight: 700; }
}
.nav-item.hot { color: #FFD700; font-weight: 700; }
</style>
