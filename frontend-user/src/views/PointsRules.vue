<template>
  <div class="container">
    <div class="rules-page">
      <div class="rules-banner">
        <div class="banner-content">
          <h1>📖 积分规则图文教程</h1>
          <p>全面了解积分获取、使用和管理规则，轻松玩转积分商城</p>
        </div>
      </div>

      <!-- 积分获取方式 -->
      <div class="rules-section card">
        <h2><span class="section-icon">💰</span> 一、积分获取方式</h2>
        <div class="rules-table">
          <div class="rule-row header"><span>获取方式</span><span>积分奖励</span><span>说明</span></div>
          <div class="rule-row" v-for="r in earnRules" :key="r.name">
            <span class="rule-label"><i :class="r.icon"></i> {{ r.name }}</span>
            <span class="rule-value">{{ r.points }}</span>
            <span class="rule-desc">{{ r.desc }}</span>
          </div>
        </div>
      </div>

      <!-- 签到规则详解 -->
      <div class="rules-section card">
        <h2><span class="section-icon">📅</span> 二、签到规则详解</h2>
        <div class="sign-flow">
          <div class="flow-step" v-for="(s, i) in signSteps" :key="i">
            <div class="step-num">{{ i + 1 }}</div>
            <div class="step-content">
              <h4>{{ s.title }}</h4>
              <p>{{ s.desc }}</p>
            </div>
          </div>
        </div>
        <div class="sign-calendar-demo">
          <h4>连续签到奖励示例</h4>
          <div class="calendar-row">
            <div class="cal-day" v-for="d in 7" :key="d" :class="{ bonus: d === 7 }">
              <span class="day-label">第{{ d }}天</span>
              <span class="day-pts">{{ d === 7 ? '+250' : '+50' }}</span>
            </div>
          </div>
          <p class="calendar-tip">连续签到第7天额外奖励200积分（基础50+额外200=250积分）</p>
        </div>
      </div>

      <!-- 积分使用规则 -->
      <div class="rules-section card">
        <h2><span class="section-icon">🛒</span> 三、积分使用规则</h2>
        <div class="use-cards">
          <div class="use-card" v-for="u in useRules" :key="u.title">
            <span class="use-icon">{{ u.icon }}</span>
            <h4>{{ u.title }}</h4>
            <p>{{ u.desc }}</p>
          </div>
        </div>
      </div>

      <!-- 积分有效期 -->
      <div class="rules-section card">
        <h2><span class="section-icon">⏰</span> 四、积分有效期规则</h2>
        <div class="expire-info">
          <div class="expire-item">
            <div class="expire-icon">📆</div>
            <div>
              <h4>有效期为6个月</h4>
              <p>积分自获取之日起6个月内有效，过期自动清零</p>
            </div>
          </div>
          <div class="expire-item">
            <div class="expire-icon">🔔</div>
            <div>
              <h4>过期预警提醒</h4>
              <p>普通用户提前7天提醒，钻石/至尊用户提前60天提醒</p>
            </div>
          </div>
          <div class="expire-item">
            <div class="expire-icon">🔄</div>
            <div>
              <h4>延长有效期</h4>
              <p>在积分中心完成「延长有效期」任务，可延长即将过期积分30天</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 等级特权体系 -->
      <div class="rules-section card">
        <h2><span class="section-icon">🏅</span> 五、等级特权体系</h2>
        <p class="section-intro">累计积分越多，等级越高，享受更多专属特权</p>
        <div class="level-table">
          <div class="level-row header">
            <span>等级</span><span>累计积分</span><span>签到倍率</span><span>转盘次数</span><span>专属特权</span>
          </div>
          <div class="level-row" v-for="l in levelRules" :key="l.level" :class="'lv' + l.level">
            <span class="lv-badge">LV{{ l.level }} {{ l.name }}</span>
            <span>≥{{ l.minPoints }}</span>
            <span>{{ l.signMulti }}倍</span>
            <span>{{ l.wheelTimes }}次/天</span>
            <span class="lv-perks">{{ l.perks }}</span>
          </div>
        </div>
      </div>

      <!-- 游戏玩法 -->
      <div class="rules-section card">
        <h2><span class="section-icon">🎮</span> 六、积分游戏玩法</h2>
        <div class="game-cards">
          <div class="game-card">
            <div class="game-icon">🎡</div>
            <h4>大转盘</h4>
            <ul>
              <li>每日免费1次，最多3次/天</li>
              <li>高等级用户享额外次数</li>
              <li>奖品：50~1000积分不等</li>
              <li>至尊用户享保底奖励</li>
            </ul>
          </div>
          <div class="game-card">
            <div class="game-icon">🎰</div>
            <h4>刮刮乐</h4>
            <ul>
              <li>每次消耗100积分</li>
              <li>最高可赢2000积分</li>
              <li>即刮即中，积分实时到账</li>
              <li>不限次数，随时畅玩</li>
            </ul>
          </div>
        </div>
      </div>

      <!-- 常见问题 -->
      <div class="rules-section card">
        <h2><span class="section-icon">❓</span> 七、常见问题</h2>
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
      earnRules: [
        { icon: 'el-icon-date', name: '每日签到', points: '+50积分/天', desc: '每日首次签到即可获得，连续7天额外+200' },
        { icon: 'el-icon-user', name: '邀请好友', points: '+300积分/人', desc: '邀请好友注册成功，双方各得300积分' },
        { icon: 'el-icon-edit', name: '完善资料', points: '+100积分', desc: '绑定手机号、上传头像、添加地址，一次性奖励' },
        { icon: 'el-icon-camera', name: '晒单奖励', points: '+200积分/篇', desc: '发布晒单并审核通过后获得' },
        { icon: 'el-icon-trophy', name: '游戏奖励', points: '+50~1000积分', desc: '大转盘、刮刮乐等游戏随机获得' },
        { icon: 'el-icon-document-checked', name: '完成任务', points: '+20~300积分', desc: '完成每日/每周任务获得对应积分' },
        { icon: 'el-icon-s-help', name: '好友助力', points: '+100积分', desc: '发起助力任务，好友帮忙完成后获得' },
        { icon: 'el-icon-present', name: '月度补贴', points: '+500积分/月', desc: '钻石及以上等级用户每月自动发放' }
      ],
      signSteps: [
        { title: '进入积分中心', desc: '点击导航栏「积分中心」或首页快捷入口进入签到页面' },
        { title: '点击签到按钮', desc: '每日首次点击「立即签到」按钮，即可获得50基础积分' },
        { title: '连续签到加成', desc: '连续签到满7天，第7天额外奖励200积分（共250积分）' },
        { title: '周六翻倍日', desc: '每周六为积分翻倍日，当天签到积分翻倍' }
      ],
      useRules: [
        { icon: '🎁', title: '兑换商品', desc: '使用积分在商城兑换心仪商品，积分直接抵扣' },
        { icon: '⚡', title: '限时秒杀', desc: '参与限时秒杀活动，以超低积分抢购热门商品' },
        { icon: '🎡', title: '游戏消耗', desc: '刮刮乐每次消耗100积分，有机会赢取更多积分' },
        { icon: '🏷️', title: '等级折扣', desc: '铜牌及以上等级兑换商品享9.5折优惠' }
      ],
      levelRules: [
        { level: 1, name: '新手', minPoints: 0, signMulti: 1, wheelTimes: 1, perks: '基础权益' },
        { level: 2, name: '铜牌', minPoints: 5000, signMulti: 1, wheelTimes: 1, perks: '兑换9.5折' },
        { level: 3, name: '银牌', minPoints: 10000, signMulti: 2, wheelTimes: 2, perks: '签到翻倍，转盘+1次' },
        { level: 4, name: '金牌', minPoints: 20000, signMulti: 2, wheelTimes: 2, perks: '新品优先，售后免审，免运费' },
        { level: 5, name: '钻石', minPoints: 35000, signMulti: 2, wheelTimes: 2, perks: '月领500补贴，60天过期预警，免运费' },
        { level: 6, name: '至尊', minPoints: 50000, signMulti: 2, wheelTimes: 3, perks: '专属客服，幸运专属券，抽奖保底，免运费' }
      ],
      faqs: [
        { q: '积分过期了还能恢复吗？', a: '很抱歉，已过期的积分无法恢复。建议您关注积分过期提醒，及时使用或延长有效期。' },
        { q: '邀请好友的积分什么时候到账？', a: '好友通过您的邀请码成功注册后，双方积分立即到账。' },
        { q: '签到中断了连续天数会清零吗？', a: '是的，签到中断后连续天数会重新计算。建议每天坚持签到。' },
        { q: '兑换商品后可以退还积分吗？', a: '申请售后退货审核通过后，积分会自动退还到您的账户。' },
        { q: '如何提升等级？', a: '累计获取积分达到对应等级门槛即可自动升级，消费积分不影响等级。' },
        { q: '每月幸运用户是怎么选的？', a: '系统每月从至尊用户中随机抽取10名幸运用户，赠送1000积分。' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.rules-page { padding-bottom: 40px; }

.rules-banner {
  background: linear-gradient(135deg, #FF9900 0%, #FF7A33 50%, #FF9900 100%);
  border-radius: $radius-lg; padding: 40px; margin-bottom: 20px; text-align: center; color: #fff;
  h1 { font-size: 28px; font-weight: 700; margin-bottom: 10px; }
  p { opacity: .9; font-size: 15px; }
}

.rules-section { margin-bottom: 16px; }
.rules-section h2 {
  font-size: 20px; font-weight: 700; margin-bottom: 20px; display: flex; align-items: center; gap: 8px;
  padding-bottom: 12px; border-bottom: 2px solid #f0f0f0;
}
.section-icon { font-size: 24px; }
.section-intro { color: #666; margin: -8px 0 16px; font-size: 14px; }

/* 获取方式表格 */
.rules-table { border: 1px solid #f0f0f0; border-radius: $radius; overflow: hidden; }
.rule-row {
  display: grid; grid-template-columns: 180px 140px 1fr; padding: 14px 20px; border-bottom: 1px solid #f5f5f5;
  align-items: center; font-size: 14px;
  &:last-child { border-bottom: none; }
  &.header { background: #fafafa; font-weight: 600; color: #333; }
  &:not(.header):hover { background: #fff8f5; }
}
.rule-label { display: flex; align-items: center; gap: 8px; i { color: $primary-color; font-size: 16px; } }
.rule-value { color: $primary-color; font-weight: 700; }
.rule-desc { color: #666; }

/* 签到流程 */
.sign-flow { display: flex; gap: 16px; margin-bottom: 24px; }
.flow-step {
  flex: 1; display: flex; gap: 12px; padding: 16px; background: #fafafa; border-radius: $radius;
  transition: all .2s; &:hover { background: #fff5f0; }
}
.step-num {
  width: 32px; height: 32px; border-radius: 50%; background: $primary-color; color: #fff;
  display: flex; align-items: center; justify-content: center; font-weight: 700; flex-shrink: 0;
}
.step-content h4 { font-size: 14px; margin-bottom: 4px; }
.step-content p { font-size: 12px; color: #666; }

.sign-calendar-demo { background: #fafafa; border-radius: $radius; padding: 20px; }
.sign-calendar-demo h4 { font-size: 14px; margin-bottom: 12px; }
.calendar-row { display: flex; gap: 12px; }
.cal-day {
  flex: 1; text-align: center; padding: 12px 8px; background: #fff; border-radius: $radius;
  border: 1px solid #e8e8e8; transition: all .2s;
  &.bonus { border-color: $primary-color; background: #fff5f0; }
}
.day-label { display: block; font-size: 12px; color: #999; margin-bottom: 4px; }
.day-pts { display: block; font-size: 16px; font-weight: 700; color: $primary-color; }
.calendar-tip { font-size: 12px; color: #999; margin-top: 12px; text-align: center; }

/* 使用规则卡片 */
.use-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.use-card {
  text-align: center; padding: 24px 16px; background: #fafafa; border-radius: $radius;
  transition: all .25s; &:hover { background: #fff5f0; transform: translateY(-2px); }
}
.use-icon { font-size: 36px; display: block; margin-bottom: 10px; }
.use-card h4 { font-size: 15px; margin-bottom: 6px; }
.use-card p { font-size: 12px; color: #666; }

/* 有效期 */
.expire-info { display: flex; flex-direction: column; gap: 16px; }
.expire-item {
  display: flex; align-items: flex-start; gap: 16px; padding: 16px; background: #FFFDF5;
  border: 1px solid #FFE8B0; border-radius: $radius;
}
.expire-icon { font-size: 28px; flex-shrink: 0; }
.expire-item h4 { font-size: 15px; margin-bottom: 4px; }
.expire-item p { font-size: 13px; color: #666; }

/* 等级表格 */
.level-table { border: 1px solid #f0f0f0; border-radius: $radius; overflow: hidden; }
.level-row {
  display: grid; grid-template-columns: 140px 100px 90px 100px 1fr; padding: 14px 20px;
  border-bottom: 1px solid #f5f5f5; align-items: center; font-size: 13px;
  &:last-child { border-bottom: none; }
  &.header { background: #fafafa; font-weight: 600; color: #333; }
}
.lv-badge { font-weight: 600; }
.lv1 .lv-badge { color: #999; } .lv2 .lv-badge { color: #cd7f32; } .lv3 .lv-badge { color: #a0a0a0; }
.lv4 .lv-badge { color: #daa520; } .lv5 .lv-badge { color: #00bcd4; } .lv6 .lv-badge { color: #e91e63; }
.lv-perks { color: #666; }

/* 游戏卡片 */
.game-cards { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.game-card {
  padding: 24px; background: #fafafa; border-radius: $radius; transition: all .25s;
  &:hover { background: #fff5f0; }
}
.game-icon { font-size: 40px; margin-bottom: 12px; }
.game-card h4 { font-size: 18px; margin-bottom: 12px; }
.game-card ul { list-style: none; padding: 0; }
.game-card li { font-size: 13px; color: #666; line-height: 2; padding-left: 16px; position: relative;
  &::before { content: '•'; position: absolute; left: 0; color: $primary-color; }
}

/* FAQ */
::v-deep .el-collapse-item__header { font-size: 14px; font-weight: 500; }
::v-deep .el-collapse-item__content p { font-size: 13px; color: #666; line-height: 1.8; }
</style>
