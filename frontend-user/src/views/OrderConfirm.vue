<template>
  <div class="container">
    <div class="card">
      <h2 class="page-title">确认兑换</h2>
      <div class="section-title">📍 收货地址</div>
      <div class="address-list">
        <div v-for="a in addresses" :key="a.id" :class="['address-item', { active: selectedAddress === a.id }]" @click="selectedAddress = a.id">
          <div class="addr-name"><strong>{{ a.receiverName }}</strong> {{ a.receiverPhone }}</div>
          <div class="addr-detail">{{ a.province }}{{ a.city }}{{ a.district }}{{ a.detail }}</div>
          <el-tag v-if="a.isDefault" size="mini" type="warning">默认</el-tag>
          <div class="addr-check" v-if="selectedAddress === a.id"><i class="el-icon-check"></i></div>
        </div>
        <div class="address-item add-btn" @click="$router.push('/address')"><i class="el-icon-plus"></i> 新增地址</div>
      </div>
      <div class="section-title">📝 备注</div>
      <el-input v-model="remark" placeholder="选填，如有特殊要求请备注" />
      <div class="confirm-footer">
        <div class="footer-left">
          <span>总计: <strong class="total-pts">{{ totalPoints | points }} 积分</strong></span>
          <span class="free-ship-tag" v-if="userLevel >= 4">🚚 LV{{ userLevel }}免运费</span>
          <span class="level-discount" v-if="userLevel >= 2">已享9.5折等级优惠</span>
        </div>
        <el-button type="primary" size="large" :loading="submitting" @click="submit" round>确认兑换</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { addresses: [], selectedAddress: null, remark: '', submitting: false, totalPoints: 0 } },
  computed: { userLevel() { return this.$store.state.user ? this.$store.state.user.level : 0 } },
  async mounted() {
    const res = await api.getAddresses(); this.addresses = Array.isArray(res.data) ? res.data : []
    const def = this.addresses.find(a => a.isDefault); if (def) this.selectedAddress = def.id
    if (this.$route.query.productId) {
      const pRes = await api.getProductDetail(this.$route.query.productId)
      if (!pRes._error) this.totalPoints = pRes.data.product.pointsPrice * (parseInt(this.$route.query.quantity) || 1)
    } else {
      const cart = await api.getCart()
      const cartItems = Array.isArray(cart.data) ? cart.data : []
      this.totalPoints = cartItems.filter(i => i.cart.checked).reduce((s, i) => s + i.product.pointsPrice * i.cart.quantity, 0)
    }
  },
  methods: {
    async submit() {
      if (!this.selectedAddress) return this.$message.warning('请选择收货地址')
      this.submitting = true
      try {
        const data = { addressId: this.selectedAddress, remark: this.remark }
        if (this.$route.query.productId) { data.productId = this.$route.query.productId; data.quantity = parseInt(this.$route.query.quantity) || 1 }
        await api.createOrder(data); this.$message.success('兑换成功'); this.$router.push('/orders')
      } finally { this.submitting = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-title { font-size: 20px; font-weight: 700; margin-bottom: 8px; }
.section-title { font-size: 16px; font-weight: 600; margin: 22px 0 14px; padding-bottom: 10px; border-bottom: 1px solid $border-light; color: $text-primary; }
.address-list { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.address-item {
  padding: 18px; border: 2px solid $border-light; border-radius: $radius; cursor: pointer;
  transition: all .25s $ease-out; position: relative;
  &.active { border-color: $primary-color; background: $bg-warm; }
  &:hover { border-color: $primary-color; }
}
.addr-name { font-size: 14px; margin-bottom: 6px; }
.addr-detail { font-size: 13px; color: $text-secondary; }
.addr-check {
  position: absolute; top: 8px; right: 8px; width: 22px; height: 22px; border-radius: 50%;
  background: $primary-color; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 12px;
}
.add-btn { display: flex; align-items: center; justify-content: center; gap: 4px; color: $text-light; border-style: dashed; font-size: 14px; }
.confirm-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 36px; padding-top: 22px; border-top: 2px solid $border-light; }
.footer-left { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; }
.total-pts { font-size: 26px; color: $primary-color; letter-spacing: -0.03em; }
.free-ship-tag { background: linear-gradient(135deg, $primary-color, $secondary-color); color: #fff; padding: 4px 14px; border-radius: 14px; font-size: 12px; font-weight: 600; }
.level-discount { color: $accent-green; font-size: 12px; font-weight: 500; }
</style>
