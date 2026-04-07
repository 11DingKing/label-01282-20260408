<template>
  <div class="container">
    <div class="card">
      <h2 class="page-title">📦 我的订单</h2>
      <el-tabs v-model="status" @tab-click="onTabClick">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待发货" name="0" />
        <el-tab-pane label="已发货" name="1" />
        <el-tab-pane label="已完成" name="2" />
        <el-tab-pane label="已取消" name="3" />
      </el-tabs>
      <div v-loading="loading">
        <div v-for="o in orders" :key="o.order.id" class="order-card" @click="$router.push(`/order/${o.order.id}`)">
          <div class="order-header">
            <span class="order-no">订单号: {{ o.order.orderNo }}</span>
            <span class="order-time">{{ o.order.createdAt | formatTime }}</span>
            <span :class="'status status-' + o.order.status">{{ statusText(o.order.status) }}</span>
          </div>
          <div class="order-items">
            <div v-for="item in o.items" :key="item.id" class="order-item">
              <img :src="item.productImage" />
              <div class="item-info">
                <div class="item-name">{{ item.productName }}</div>
                <div class="item-spec">{{ item.pointsPrice }} 积分 × {{ item.quantity }}</div>
              </div>
              <div class="item-subtotal">{{ item.pointsPrice * item.quantity }} 积分</div>
            </div>
          </div>
          <div class="order-footer">
            <span class="order-total">
              共 {{ o.items.length }} 件商品，合计
              <span class="points-text">{{ o.order.totalPoints | points }} 积分</span>
            </span>
            <div class="order-actions">
              <el-button v-if="o.order.status === 0" size="mini" @click.stop="cancel(o.order.id)" round>取消订单</el-button>
              <el-button v-if="o.order.status === 1" size="mini" type="primary" @click.stop="confirm(o.order.id)" round>确认收货</el-button>
              <el-button v-if="o.order.status === 2" size="mini" type="warning" @click.stop="$router.push('/share/post?orderId=' + o.order.id)" round>发表晒单</el-button>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && !orders.length" description="暂无订单" />
      <el-pagination v-if="total > 0" :current-page.sync="page" :page-size="10" :total="total" layout="prev, pager, next" @current-change="load" style="text-align:center;margin-top:20px" />
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { orders: [], status: 'all', page: 1, total: 0, loading: false } },
  mounted() { this.load() },
  methods: {
    onTabClick() { this.page = 1; this.load() },
    async load() {
      this.loading = true
      try {
        const res = await api.getOrders({ status: this.status === 'all' ? undefined : this.status, page: this.page, size: 10 })
        if (!res._error) { this.orders = res.data.records || []; this.total = res.data.total || 0 }
      } finally { this.loading = false }
    },
    statusText(s) { return ['待发货', '已发货', '已完成', '已取消', '售后中'][s] },
    async cancel(id) {
      await this.$confirm('确定取消订单？积分将全额返还')
      await api.cancelOrder(id)
      this.$message.success('已取消')
      this.load()
    },
    async confirm(id) { await api.confirmOrder(id); this.$message.success('已确认收货'); this.load() }
  }
}
</script>

<style lang="scss" scoped>
.page-title { margin-bottom: 16px; font-size: 20px; font-weight: 700; }

.order-card {
  border: 1px solid $border-light; border-radius: $radius; margin-bottom: 14px;
  cursor: pointer; transition: all .25s $ease-out; overflow: hidden;
  &:hover { box-shadow: $shadow-md; border-color: $border-color; }
}
.order-header {
  display: flex; align-items: center; gap: 16px; padding: 14px 18px;
  background: #FAFAFA; border-bottom: 1px solid $border-light; font-size: 13px;
}
.order-no { color: $text-secondary; font-weight: 500; }
.order-time { color: $text-light; flex: 1; }
.status { font-weight: 600; font-size: 13px; }
.status-0 { color: $primary-color; }
.status-1 { color: $accent-blue; }
.status-2 { color: $accent-green; }
.status-3 { color: $text-light; }
.status-4 { color: #E6A23C; }

.order-items { padding: 14px 18px; }
.order-item {
  display: flex; align-items: center; gap: 14px; margin-bottom: 10px;
  &:last-child { margin-bottom: 0; }
  img { width: 72px; height: 72px; object-fit: cover; border-radius: $radius-sm; border: 1px solid $border-light; flex-shrink: 0; }
}
.item-info { flex: 1; }
.item-name { font-weight: 500; font-size: 14px; margin-bottom: 4px; color: $text-primary; }
.item-spec { color: $text-light; font-size: 13px; }
.item-subtotal { color: $primary-color; font-weight: 600; font-size: 14px; flex-shrink: 0; }

.order-footer {
  display: flex; justify-content: space-between; align-items: center; padding: 14px 18px;
  border-top: 1px solid $border-light; background: #FAFAFA;
}
.order-total { font-size: 14px; color: $text-secondary; .points-text { font-size: 16px; } }
</style>
