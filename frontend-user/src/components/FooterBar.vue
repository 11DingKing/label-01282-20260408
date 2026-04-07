<template>
  <footer class="footer">
    <div class="container footer-content">
      <div class="footer-links">
        <div class="link-group brand-group">
          <div class="footer-logo"><span>🎁</span> 积分福利商城</div>
          <p>纯积分兑换，无现金交易</p>
          <p>赚积分 · 玩游戏 · 享特权 · 兑好物</p>
        </div>
        <div class="link-group">
          <h4>帮助中心</h4>
          <router-link to="/points/rules">积分规则</router-link>
          <router-link to="/exchange/guide">兑换说明</router-link>
          <router-link to="/after-sale/policy">售后政策</router-link>
        </div>
        <div class="link-group">
          <h4>联系我们</h4>
          <p>客服热线: 400-000-0000</p>
          <p>工作时间: 9:00-18:00</p>
        </div>
      </div>
      <div class="footer-bottom">© 2026 积分福利商城 All Rights Reserved</div>
    </div>
  </footer>
</template>

<style lang="scss" scoped>
.footer {
  background: linear-gradient(180deg, #1A1A2E, #16162A);
  color: rgba(255,255,255,.5);
  padding: 48px 0 24px;
  margin-top: 48px;
}
.footer-links { display: flex; gap: 80px; padding-bottom: 28px; border-bottom: 1px solid rgba(255,255,255,.08); }
.brand-group { flex: 1; }
.footer-logo {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 12px;
  span { font-size: 24px; margin-right: 4px; }
}
.link-group h4 { color: rgba(255,255,255,.85); margin-bottom: 14px; font-size: 15px; font-weight: 600; }
.link-group a, .link-group p {
  display: block;
  margin-bottom: 10px;
  font-size: 13px;
  color: rgba(255,255,255,.45);
  transition: color .2s;
}
.link-group a:hover { color: $primary-color; }
.footer-bottom { text-align: center; padding-top: 24px; font-size: 12px; color: rgba(255,255,255,.3); }
</style>
