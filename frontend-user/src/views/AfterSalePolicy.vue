<template>
  <div class="container">
    <div class="policy-page">
      <div class="policy-banner">
        <div class="banner-content">
          <h1>🛡️ 售后政策</h1>
          <p>了解退换货流程、售后保障和服务承诺，让您兑换无忧</p>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">📋</span> 一、售后服务范围</h2>
        <div class="scope-cards">
          <div class="scope-card yes">
            <h4>✅ 支持售后</h4>
            <ul>
              <li>商品存在质量问题</li>
              <li>收到商品与描述严重不符</li>
              <li>商品在运输中损坏</li>
              <li>收到错误商品</li>
              <li>商品缺少配件或附件</li>
            </ul>
          </div>
          <div class="scope-card no">
            <h4>❌ 不支持售后</h4>
            <ul>
              <li>因个人喜好原因退换</li>
              <li>商品已使用或人为损坏</li>
              <li>超过售后申请期限</li>
              <li>虚拟商品（优惠券等）</li>
              <li>定制类商品</li>
            </ul>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">🔄</span> 二、售后流程</h2>
        <div class="flow-steps">
          <div class="flow-step" v-for="(s, i) in flowSteps" :key="i">
            <div class="step-num">{{ i + 1 }}</div>
            <div class="step-body">
              <h4>{{ s.title }}</h4>
              <p>{{ s.desc }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">⏰</span> 三、时间规则</h2>
        <div class="time-rules">
          <div class="time-item" v-for="t in timeRules" :key="t.title">
            <span class="time-icon">{{ t.icon }}</span>
            <div>
              <h4>{{ t.title }}</h4>
              <p>{{ t.desc }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">💰</span> 四、积分退还规则</h2>
        <div class="refund-table">
          <div class="r-row header"><span>场景</span><span>退还比例</span><span>到账时间</span></div>
          <div class="r-row" v-for="r in refundRules" :key="r.scene">
            <span>{{ r.scene }}</span>
            <span class="r-val">{{ r.ratio }}</span>
            <span>{{ r.time }}</span>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">🏅</span> 五、等级专属售后特权</h2>
        <div class="priv-list">
          <div class="priv-item" v-for="p in privileges" :key="p.level">
            <span class="priv-badge" :class="p.cls">{{ p.level }}</span>
            <span class="priv-desc">{{ p.desc }}</span>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">❓</span> 六、常见问题</h2>
        <el-collapse>
          <el-collapse-item v-for="(q, i) in faqs" :key="i" :title="q.q" :name="i">
            <p>{{ q.a }}</p>
          </el-collapse-item>
        </el-collapse>
      </div>

      <div class="card section contact-card">
        <h2><span class="icon">📞</span> 联系客服</h2>
        <p>如有任何售后问题，请通过以下方式联系我们：</p>
        <div class="contact-info">
          <div><span>📞</span> 客服热线：400-000-0000（工作日 9:00-18:00）</div>
          <div><span>💬</span> 在线客服：登录后点击页面右下角「在线客服」</div>
          <div><span>📧</span> 邮箱：service@pointmall.com</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      flowSteps: [
        { title: '提交申请', desc: '在「我的订单」中找到对应订单，点击「申请售后」填写原因' },
        { title: '商家审核', desc: '商家在1-3个工作日内审核您的售后申请' },
        { title: '寄回商品', desc: '审核通过后，按照提示将商品寄回指定地址' },
        { title: '积分退还', desc: '商家确认收到退回商品后，积分将退还至您的账户' }
      ],
      timeRules: [
        { icon: '📅', title: '申请期限', desc: '收到商品后7天内可申请售后，超过期限将无法申请' },
        { icon: '⏳', title: '审核时间', desc: '商家将在1-3个工作日内完成审核，节假日可能顺延' },
        { icon: '📦', title: '退回期限', desc: '审核通过后请在5天内寄回商品，逾期视为放弃售后' },
        { icon: '💰', title: '退还时间', desc: '商家确认收货后1-2个工作日内积分退还到账' }
      ],
      refundRules: [
        { scene: '未发货取消订单', ratio: '100%退还', time: '即时到账' },
        { scene: '已发货取消订单', ratio: '100%退还', time: '商家确认后1-2个工作日' },
        { scene: '质量问题退货', ratio: '100%退还', time: '确认收货后1-2个工作日' },
        { scene: '商品与描述不符', ratio: '100%退还', time: '确认收货后1-2个工作日' },
        { scene: '使用优惠券兑换', ratio: '积分退还，优惠券不退', time: '确认收货后1-2个工作日' }
      ],
      privileges: [
        { level: 'LV1-LV3', cls: 'normal', desc: '标准售后流程，1-3个工作日审核' },
        { level: 'LV4 金牌', cls: 'gold', desc: '售后免审核，提交申请后自动通过' },
        { level: 'LV5 钻石', cls: 'diamond', desc: '售后免审核 + 优先处理，1个工作日内完成' },
        { level: 'LV6 至尊', cls: 'vip', desc: '售后免审核 + 专属客服一对一处理 + 极速退还积分' }
      ],
      faqs: [
        { q: '售后申请被拒绝了怎么办？', a: '如果您对审核结果有异议，可以联系客服进行申诉，客服会重新评估您的售后请求。' },
        { q: '退回商品的运费谁承担？', a: '如果是商品质量问题，运费由商家承担；如果是其他原因，运费由用户自行承担。' },
        { q: '积分退还后等级会受影响吗？', a: '不会。等级是根据累计获取积分计算的，退还积分不影响等级。' },
        { q: '可以只退部分商品吗？', a: '如果订单包含多件商品，可以选择部分商品申请售后，对应积分会按比例退还。' },
        { q: '虚拟商品可以退吗？', a: '很抱歉，优惠券、积分卡等虚拟商品一经兑换不支持退还。' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.policy-page { padding-bottom: 40px; }
.policy-banner {
  background: linear-gradient(135deg, #FF9900 0%, #FF7A33 50%, #FF9900 100%);
  border-radius: $radius-lg; padding: 40px; margin-bottom: 20px; text-align: center; color: #fff;
  h1 { font-size: 28px; font-weight: 700; margin-bottom: 10px; }
  p { opacity: .9; font-size: 15px; }
}
.section { margin-bottom: 16px; }
.section h2 {
  font-size: 20px; font-weight: 700; margin-bottom: 20px; display: flex; align-items: center; gap: 8px;
  padding-bottom: 12px; border-bottom: 2px solid #f0f0f0;
}
.icon { font-size: 24px; }

.scope-cards { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.scope-card {
  padding: 24px; border-radius: $radius; h4 { font-size: 16px; margin-bottom: 14px; }
  ul { list-style: none; padding: 0; }
  li { font-size: 14px; line-height: 2.2; padding-left: 16px; position: relative;
    &::before { content: '•'; position: absolute; left: 0; }
  }
  &.yes { background: #F0FFF4; border: 1px solid #C6F6D5; li::before { color: #38A169; } }
  &.no { background: #FFF5F5; border: 1px solid #FED7D7; li::before { color: #E53E3E; } }
}

.flow-steps { display: flex; gap: 16px; flex-wrap: wrap; }
.flow-step {
  flex: 1; min-width: 200px; display: flex; gap: 12px; padding: 16px; background: #fafafa;
  border-radius: $radius; transition: all .2s; &:hover { background: #fff5f0; }
}
.step-num {
  width: 32px; height: 32px; border-radius: 50%; background: $primary-color; color: #fff;
  display: flex; align-items: center; justify-content: center; font-weight: 700; flex-shrink: 0;
}
.step-body h4 { font-size: 14px; margin-bottom: 4px; }
.step-body p { font-size: 12px; color: #666; }

.time-rules { display: flex; flex-direction: column; gap: 12px; }
.time-item {
  display: flex; align-items: flex-start; gap: 16px; padding: 16px; background: #FFFDF5;
  border: 1px solid #FFE8B0; border-radius: $radius;
}
.time-icon { font-size: 28px; flex-shrink: 0; }
.time-item h4 { font-size: 15px; margin-bottom: 4px; }
.time-item p { font-size: 13px; color: #666; }

.refund-table { border: 1px solid #f0f0f0; border-radius: $radius; overflow: hidden; }
.r-row {
  display: grid; grid-template-columns: 1fr 140px 200px; padding: 14px 20px;
  border-bottom: 1px solid #f5f5f5; align-items: center; font-size: 14px;
  &:last-child { border-bottom: none; }
  &.header { background: #fafafa; font-weight: 600; color: #333; }
  &:not(.header):hover { background: #fff8f5; }
}
.r-val { color: #38A169; font-weight: 700; }

.priv-list { display: flex; flex-direction: column; gap: 12px; }
.priv-item { display: flex; align-items: center; gap: 16px; padding: 14px 20px; background: #fafafa; border-radius: $radius; }
.priv-badge {
  padding: 4px 14px; border-radius: 20px; font-size: 13px; font-weight: 600; white-space: nowrap;
  &.normal { background: #f0f0f0; color: #666; }
  &.gold { background: #FFF8E1; color: #F59E0B; border: 1px solid #FDE68A; }
  &.diamond { background: #E0F7FA; color: #0097A7; border: 1px solid #B2EBF2; }
  &.vip { background: #FCE4EC; color: #E91E63; border: 1px solid #F8BBD0; }
}
.priv-desc { font-size: 14px; color: #555; }

.contact-card { background: linear-gradient(135deg, #FFF8F5, #FFF0E6) !important; border: 1px solid #FFD6B0 !important; }
.contact-card p { font-size: 14px; color: #666; margin-bottom: 16px; }
.contact-info { display: flex; flex-direction: column; gap: 10px; }
.contact-info div { font-size: 14px; span { margin-right: 8px; } }

::v-deep .el-collapse-item__header { font-size: 14px; font-weight: 500; }
::v-deep .el-collapse-item__content p { font-size: 13px; color: #666; line-height: 1.8; }
</style>
