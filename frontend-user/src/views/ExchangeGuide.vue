<template>
  <div class="container">
    <div class="guide-page">
      <div class="guide-banner">
        <div class="banner-content">
          <h1>🛒 兑换说明</h1>
          <p>了解积分兑换流程、规则和注意事项，轻松兑换心仪好物</p>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">📋</span> 一、兑换流程</h2>
        <div class="flow-steps">
          <div class="flow-step" v-for="(s, i) in steps" :key="i">
            <div class="step-num">{{ i + 1 }}</div>
            <div class="step-body">
              <h4>{{ s.title }}</h4>
              <p>{{ s.desc }}</p>
            </div>
            <div class="step-arrow" v-if="i < steps.length - 1">→</div>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">📦</span> 二、兑换规则</h2>
        <div class="rule-list">
          <div class="rule-item" v-for="r in rules" :key="r.title">
            <span class="rule-icon">{{ r.icon }}</span>
            <div>
              <h4>{{ r.title }}</h4>
              <p>{{ r.desc }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">⚡</span> 三、限时秒杀说明</h2>
        <div class="rule-list">
          <div class="rule-item" v-for="r in seckillRules" :key="r.title">
            <span class="rule-icon">{{ r.icon }}</span>
            <div>
              <h4>{{ r.title }}</h4>
              <p>{{ r.desc }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">🏷️</span> 四、等级折扣</h2>
        <div class="discount-table">
          <div class="d-row header"><span>等级</span><span>折扣</span><span>说明</span></div>
          <div class="d-row" v-for="d in discounts" :key="d.level">
            <span class="d-level">{{ d.level }}</span>
            <span class="d-val">{{ d.discount }}</span>
            <span class="d-desc">{{ d.desc }}</span>
          </div>
        </div>
      </div>

      <div class="card section">
        <h2><span class="icon">❓</span> 五、常见问题</h2>
        <el-collapse>
          <el-collapse-item v-for="(q, i) in faqs" :key="i" :title="q.q" :name="i">
            <p>{{ q.a }}</p>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      steps: [
        { title: '浏览商品', desc: '在首页、分类页或搜索页找到心仪商品' },
        { title: '确认兑换', desc: '查看商品详情，确认所需积分和库存' },
        { title: '填写地址', desc: '选择或新增收货地址，确认配送信息' },
        { title: '提交订单', desc: '确认订单信息无误后提交，积分即时扣除' },
        { title: '等待发货', desc: '商家3个工作日内发货，可在订单中查看物流' }
      ],
      rules: [
        { icon: '💰', title: '纯积分兑换', desc: '所有商品均使用积分兑换，无需支付任何现金' },
        { icon: '📊', title: '积分不足', desc: '账户积分不足时无法兑换，请先通过签到、任务等方式赚取积分' },
        { icon: '📦', title: '库存限制', desc: '商品库存有限，兑换成功以提交订单为准，库存不足时无法兑换' },
        { icon: '🔢', title: '兑换数量', desc: '单次兑换数量不超过商品限购数量，部分热门商品每人限兑1件' },
        { icon: '⏱️', title: '订单有效期', desc: '订单提交后24小时内未确认将自动取消，积分原路退回' },
        { icon: '🚚', title: '配送说明', desc: '全国包邮（偏远地区除外），一般3-7个工作日送达' }
      ],
      seckillRules: [
        { icon: '⏰', title: '活动时间', desc: '秒杀活动不定期开放，关注首页秒杀专区获取最新活动信息' },
        { icon: '🎯', title: '参与条件', desc: '需登录账号才能参与秒杀，部分活动要求等级达到LV2以上' },
        { icon: '⚡', title: '秒杀规则', desc: '秒杀商品积分大幅优惠，数量极其有限，先到先得' },
        { icon: '🚫', title: '限购说明', desc: '每个秒杀商品每人限购1件，不可重复参与同一商品秒杀' }
      ],
      discounts: [
        { level: 'LV1 新手', discount: '无折扣', desc: '按原价积分兑换' },
        { level: 'LV2 铜牌', discount: '9.5折', desc: '兑换商品享95折优惠' },
        { level: 'LV3 银牌', discount: '9.5折', desc: '兑换商品享95折优惠' },
        { level: 'LV4 金牌', discount: '9折', desc: '兑换商品享9折优惠' },
        { level: 'LV5 钻石', discount: '8.5折', desc: '兑换商品享85折优惠' },
        { level: 'LV6 至尊', discount: '8折', desc: '兑换商品享8折优惠' }
      ],
      faqs: [
        { q: '兑换后积分什么时候扣除？', a: '提交订单成功后积分立即扣除。如果订单取消或退货，积分会在审核通过后退回。' },
        { q: '可以用积分+现金混合支付吗？', a: '不可以。本商城为纯积分兑换平台，所有商品仅支持积分兑换。' },
        { q: '兑换的商品可以退换吗？', a: '可以。收到商品后7天内可申请售后，详情请查看售后政策页面。' },
        { q: '为什么兑换失败？', a: '可能原因：积分不足、商品库存不足、超过限购数量、账号异常等。' },
        { q: '兑换商品多久发货？', a: '一般3个工作日内发货，节假日可能顺延。发货后可在订单详情查看物流信息。' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.guide-page { padding-bottom: 40px; }
.guide-banner {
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

.flow-steps { display: flex; gap: 8px; flex-wrap: wrap; }
.flow-step {
  flex: 1; min-width: 160px; display: flex; align-items: center; gap: 12px; padding: 16px;
  background: #fafafa; border-radius: $radius; transition: all .2s;
  &:hover { background: #fff5f0; }
}
.step-num {
  width: 32px; height: 32px; border-radius: 50%; background: $primary-color; color: #fff;
  display: flex; align-items: center; justify-content: center; font-weight: 700; flex-shrink: 0;
}
.step-body h4 { font-size: 14px; margin-bottom: 4px; }
.step-body p { font-size: 12px; color: #666; }
.step-arrow { font-size: 20px; color: #ccc; flex-shrink: 0; }

.rule-list { display: flex; flex-direction: column; gap: 12px; }
.rule-item {
  display: flex; align-items: flex-start; gap: 16px; padding: 16px; background: #fafafa;
  border-radius: $radius; transition: all .2s;
  &:hover { background: #fff5f0; }
}
.rule-icon { font-size: 28px; flex-shrink: 0; }
.rule-item h4 { font-size: 15px; margin-bottom: 4px; }
.rule-item p { font-size: 13px; color: #666; }

.discount-table { border: 1px solid #f0f0f0; border-radius: $radius; overflow: hidden; }
.d-row {
  display: grid; grid-template-columns: 140px 100px 1fr; padding: 14px 20px;
  border-bottom: 1px solid #f5f5f5; align-items: center; font-size: 14px;
  &:last-child { border-bottom: none; }
  &.header { background: #fafafa; font-weight: 600; color: #333; }
  &:not(.header):hover { background: #fff8f5; }
}
.d-level { font-weight: 600; }
.d-val { color: $primary-color; font-weight: 700; }
.d-desc { color: #666; }

::v-deep .el-collapse-item__header { font-size: 14px; font-weight: 500; }
::v-deep .el-collapse-item__content p { font-size: 13px; color: #666; line-height: 1.8; }
</style>
