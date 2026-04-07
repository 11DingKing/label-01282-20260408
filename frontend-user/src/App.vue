<template>
  <div id="app">
    <header-nav v-if="!isAuthPage" />
    <main class="main-content" :class="{ 'no-pad': isAuthPage }">
      <router-view />
    </main>
    <footer-bar v-if="!isAuthPage" />
  </div>
</template>

<script>
import HeaderNav from '@/components/HeaderNav.vue'
import FooterBar from '@/components/FooterBar.vue'
export default {
  components: { HeaderNav, FooterBar },
  computed: {
    isAuthPage() {
      const name = this.$route && this.$route.name
      return name === 'Login' || name === 'Register'
    }
  }
}
</script>

<style lang="scss">
#app { min-height: 100vh; display: flex; flex-direction: column; }
.main-content { flex: 1; padding-top: 20px; padding-bottom: 40px; display: flex; flex-direction: column; }
.main-content.no-pad { padding: 0; }
.main-content > .login-page { flex: 1; }

/* 分页组件样式优化 */
.el-pagination {
  text-align: center;
  display: flex;
  justify-content: center;
  .btn-prev, .btn-next {
    background: #fff !important;
    border: 1px solid #dcdfe6 !important;
    border-radius: 4px !important;
    color: #333 !important;
    min-width: 34px !important;
    height: 34px !important;
    line-height: 34px !important;
    padding: 0 !important;
    &:hover { color: #ff9900 !important; border-color: #ff9900 !important; }
    &.disabled { color: #c0c4cc !important; border-color: #e4e7ed !important; cursor: not-allowed; }
  }
  .el-pager li {
    background: #fff !important;
    border: 1px solid #dcdfe6 !important;
    border-radius: 4px !important;
    color: #333 !important;
    font-weight: 500 !important;
    min-width: 34px !important;
    height: 34px !important;
    line-height: 34px !important;
    margin: 0 3px !important;
    padding: 0 !important;
    &:hover { color: #ff9900 !important; border-color: #ff9900 !important; }
    &.active {
      background: #ff9900 !important;
      border-color: #ff9900 !important;
      color: #fff !important;
    }
  }
}
/* 下拉菜单样式优化 — dropdown 挂载在 body 上，需要用全局选择器 */
body .el-dropdown-menu {
  padding: 4px 0 !important;
  min-width: 120px !important;
}
body .el-dropdown-menu__item {
  font-size: 12px !important;
  line-height: 28px !important;
  padding: 0 16px !important;
  color: #333 !important;
  &:focus, &:not(.is-disabled):hover {
    background: #fff7f0 !important;
    color: #ff9900 !important;
  }
}
</style>
