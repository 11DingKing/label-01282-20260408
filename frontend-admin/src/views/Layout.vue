<template>
  <div class="admin-layout">
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="sidebar-brand">
        <span class="brand-icon">🎁</span>
        <transition name="fade-text">
          <span class="brand-text" v-show="!isCollapsed">积分商城</span>
        </transition>
      </div>
      <nav class="sidebar-nav">
        <router-link v-for="item in navItems" :key="item.path" :to="item.path" class="nav-link" :class="{ active: $route.path === item.path }">
          <i :class="item.icon"></i>
          <transition name="fade-text">
            <span v-show="!isCollapsed">{{ item.label }}</span>
          </transition>
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <div class="collapse-btn" @click="isCollapsed = !isCollapsed">
          <i :class="isCollapsed ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
        </div>
      </div>
    </aside>
    <div class="main-area">
      <header class="top-header">
        <div class="header-left">
          <h2 class="page-title">{{ currentTitle }}</h2>
        </div>
        <div class="header-right">
          <div class="admin-badge">
            <div class="admin-avatar">{{ (user && user.nickname || 'A').charAt(0) }}</div>
            <span class="admin-name">{{ user && user.nickname }}</span>
          </div>
          <div class="logout-btn" @click="logout">
            <i class="el-icon-switch-button"></i>
          </div>
        </div>
      </header>
      <main class="content-area">
        <transition name="page-fade" mode="out-in">
          <router-view :key="$route.path" />
        </transition>
      </main>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      isCollapsed: false,
      navItems: [
        { path: '/dashboard', icon: 'el-icon-data-board', label: '数据概览' },
        { path: '/users', icon: 'el-icon-user', label: '用户管理' },
        { path: '/products', icon: 'el-icon-goods', label: '商品管理' },
        { path: '/orders', icon: 'el-icon-document', label: '订单管理' },
        { path: '/aftersales', icon: 'el-icon-service', label: '售后管理' },
        { path: '/games', icon: 'el-icon-trophy', label: '游戏管理' },
        { path: '/tasks', icon: 'el-icon-finished', label: '任务管理' },
        { path: '/shares', icon: 'el-icon-picture', label: '晒单审核' },
        { path: '/point-config', icon: 'el-icon-setting', label: '积分规则' }
      ]
    }
  },
  computed: {
    user() { return this.$store.state.user },
    currentTitle() {
      const item = this.navItems.find(n => n.path === this.$route.path)
      return item ? item.label : '管理后台'
    }
  },
  methods: {
    logout() { this.$store.commit('LOGOUT'); this.$router.push('/login') }
  }
}
</script>

<style lang="scss" scoped>
.admin-layout { display: flex; min-height: 100vh; }

/* Sidebar */
.sidebar {
  width: 240px;
  background: $admin-sidebar;
  display: flex;
  flex-direction: column;
  transition: width .3s $admin-ease;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  &.collapsed { width: 68px; }
}

.sidebar-brand {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid rgba(255,255,255,.06);
}
.brand-icon { font-size: 28px; flex-shrink: 0; }
.brand-text {
  font-size: 17px;
  font-weight: 700;
  color: #F1F5F9;
  white-space: nowrap;
  letter-spacing: -0.02em;
}

.sidebar-nav { flex: 1; padding: 12px 8px; overflow-y: auto; }
.nav-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 16px;
  margin-bottom: 2px;
  border-radius: $admin-radius-sm;
  color: $admin-text-sidebar;
  font-size: 14px;
  font-weight: 500;
  transition: all .2s $admin-ease;
  text-decoration: none;
  white-space: nowrap;
  i { font-size: 18px; flex-shrink: 0; width: 20px; text-align: center; }
  &:hover { background: $admin-sidebar-hover; color: $admin-text-sidebar-active; }
  &.active {
    background: $admin-sidebar-active;
    color: #A5B4FC;
    i { color: #818CF8; }
  }
}

.sidebar-footer {
  padding: 12px 8px;
  border-top: 1px solid rgba(255,255,255,.06);
}
.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
  border-radius: $admin-radius-sm;
  color: $admin-text-sidebar;
  cursor: pointer;
  transition: all .2s;
  &:hover { background: $admin-sidebar-hover; color: $admin-text-sidebar-active; }
  i { font-size: 18px; }
}

/* Main area */
.main-area {
  flex: 1;
  margin-left: 240px;
  transition: margin-left .3s $admin-ease;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  .collapsed ~ & , .sidebar.collapsed + & { margin-left: 68px; }
}
.sidebar.collapsed + .main-area { margin-left: 68px; }

.top-header {
  height: 64px;
  background: $admin-header;
  border-bottom: 1px solid $admin-border;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  position: sticky;
  top: 0;
  z-index: 50;
}
.page-title { font-size: 18px; font-weight: 700; color: $admin-text; letter-spacing: -0.02em; }
.header-right { display: flex; align-items: center; gap: 16px; }
.admin-badge { display: flex; align-items: center; gap: 10px; }
.admin-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, $admin-primary, $admin-primary-light);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
}
.admin-name { font-weight: 600; color: $admin-text; font-size: 14px; }
.logout-btn {
  width: 34px;
  height: 34px;
  border-radius: $admin-radius-sm;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: $admin-text-muted;
  transition: all .2s;
  &:hover { background: #FEF2F2; color: $admin-danger; }
  i { font-size: 18px; }
}

.content-area { flex: 1; padding: 24px 28px; }

/* Transitions */
.fade-text-enter-active, .fade-text-leave-active { transition: opacity .2s; }
.fade-text-enter, .fade-text-leave-to { opacity: 0; }
.page-fade-enter-active { animation: fadeInUp .3s $admin-ease; }
.page-fade-leave-active { animation: fadeIn .15s reverse; }
</style>
