<template>
  <div class="container"><div class="card" v-loading="loading" v-if="order">
    <h2 class="page-title">订单详情</h2>
    <el-descriptions :column="2" border style="margin:18px 0">
      <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="状态"><el-tag :type="['warning','','success','info','danger'][order.status]" size="small">{{ ['待发货','已发货','已完成','已取消','售后中'][order.status] }}</el-tag></el-descriptions-item>
      <el-descriptions-item label="总积分"><span class="points-text" style="font-size:18px">{{ order.totalPoints | points }}</span></el-descriptions-item>
      <el-descriptions-item label="下单时间">{{ order.createdAt | formatTime }}</el-descriptions-item>
      <el-descriptions-item label="收货人">{{ order.receiverName }} {{ order.receiverPhone }}</el-descriptions-item>
      <el-descriptions-item label="地址">{{ order.receiverAddress }}</el-descriptions-item>
    </el-descriptions>

    <div v-if="logistics && logistics.length" class="logistics-section">
      <h3>📦 物流轨迹 <span class="logistics-info">{{ order.logisticsCompany }} {{ order.logisticsNo }}</span></h3>
      <el-timeline>
        <el-timeline-item v-for="(node, i) in logistics" :key="node.id"
          :type="i === 0 ? 'primary' : ''" :size="i === 0 ? 'large' : 'normal'"
          :timestamp="node.nodeTime" placement="top">
          {{ node.content }}
        </el-timeline-item>
      </el-timeline>
    </div>
    <div v-else-if="order.logisticsCompany" class="logistics-section">
      <h3>📦 物流信息</h3>
      <p>{{ order.logisticsCompany }} {{ order.logisticsNo }}</p>
    </div>

    <h3 style="margin-top:20px">商品列表</h3>
    <div v-for="item in items" :key="item.id" class="order-item">
      <img :src="item.productImage" />
      <div><div class="item-name">{{ item.productName }}</div><div class="item-price">{{ item.pointsPrice }} 积分 × {{ item.quantity }}</div></div>
    </div>
    <div style="margin-top:20px;text-align:right">
      <el-button v-if="order.status===0" @click="cancel" round>取消订单</el-button>
      <el-button v-if="order.status===1" type="primary" @click="confirm" round>确认收货</el-button>
      <el-button v-if="order.status===2" @click="showAfterSale=true" round>申请售后</el-button>
    </div>
    <el-dialog title="申请售后" :visible.sync="showAfterSale" width="420px">
      <el-form>
        <el-form-item label="类型"><el-radio-group v-model="afterSaleType"><el-radio :label="1">退货</el-radio><el-radio :label="2">换货</el-radio></el-radio-group></el-form-item>
        <el-form-item label="原因"><el-input v-model="afterSaleReason" type="textarea" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button @click="showAfterSale=false">取消</el-button><el-button type="primary" @click="submitAfterSale">提交</el-button></span>
    </el-dialog>
  </div></div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { order: null, items: [], logistics: [], loading: true, showAfterSale: false, afterSaleType: 1, afterSaleReason: '' } },
  async mounted() {
    const res = await api.getOrderDetail(this.$route.params.id)
    this.order = res.data.order; this.items = res.data.items; this.logistics = res.data.logistics || []; this.loading = false
  },
  methods: {
    async cancel() { await api.cancelOrder(this.order.id); this.$message.success('已取消'); this.order.status = 3 },
    async confirm() { await api.confirmOrder(this.order.id); this.$message.success('已确认'); this.order.status = 2 },
    async submitAfterSale() { await api.applyAfterSale({ orderId: this.order.id, type: this.afterSaleType, reason: this.afterSaleReason }); this.$message.success('已提交'); this.showAfterSale = false; this.order.status = 4 }
  }
}
</script>

<style lang="scss" scoped>
.page-title { font-size: 20px; font-weight: 700; }
.order-item {
  display: flex; gap: 14px; padding: 14px 0; border-bottom: 1px solid $border-light;
  img { width: 64px; height: 64px; object-fit: cover; border-radius: $radius-sm; }
}
.item-name { font-weight: 500; margin-bottom: 4px; }
.item-price { color: $text-light; font-size: 13px; }
.logistics-section {
  margin: 22px 0; padding: 20px; background: #FAFAFA; border-radius: $radius;
  h3 { margin-bottom: 16px; font-size: 16px; }
}
.logistics-info { font-size: 13px; color: $text-light; font-weight: 400; margin-left: 8px; }
</style>
