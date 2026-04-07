<template>
  <div class="page-card">
    <el-tabs v-model="status" @tab-click="load">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待发货" name="0" />
      <el-tab-pane label="已发货" name="1" />
      <el-tab-pane label="已完成" name="2" />
    </el-tabs>
    <el-table :data="orders" v-loading="loading">
      <el-table-column prop="order.orderNo" label="订单号" width="200" />
      <el-table-column label="商品">
        <template slot-scope="{ row }">
          <span v-for="i in row.items" :key="i.id">{{ i.productName }} ×{{ i.quantity }}; </span>
        </template>
      </el-table-column>
      <el-table-column prop="order.totalPoints" label="积分" width="100" />
      <el-table-column label="状态" width="90">
        <template slot-scope="{ row }">{{ ['待发货','已发货','已完成','已取消','售后中'][row.order.status] }}</template>
      </el-table-column>
      <el-table-column label="时间" width="160">
        <template slot-scope="{ row }">{{ row.order.createdAt | formatTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template slot-scope="{ row }">
          <el-button v-if="row.order.status===0" size="mini" type="primary" @click="showShip(row.order)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="page" :page-size="10" :total="total" layout="prev, pager, next" @current-change="load" />
    <el-dialog title="发货" :visible.sync="shipVisible" width="420px">
      <el-form label-width="80px">
        <el-form-item label="物流公司" required><el-input v-model="shipForm.logisticsCompany" /></el-form-item>
        <el-form-item label="物流单号" required><el-input v-model="shipForm.logisticsNo" placeholder="请输入物流单号" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button @click="shipVisible=false">取消</el-button><el-button type="primary" @click="doShip">确认发货</el-button></span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { orders: [], status: 'all', page: 1, total: 0, loading: false, shipVisible: false, shipForm: {} } },
  mounted() { this.load() },
  methods: {
    async load() { this.loading = true; try { const res = await api.getOrders({ status: this.status === 'all' ? undefined : this.status, page: this.page, size: 10 }); this.orders = res.data.records || []; this.total = res.data.total || 0 } finally { this.loading = false } },
    showShip(order) { this.shipForm = { orderId: order.id, logisticsCompany: '顺丰速运', logisticsNo: '' }; this.shipVisible = true },
    async doShip() { await api.shipOrder(this.shipForm); this.$message.success('发货成功'); this.shipVisible = false; this.load() }
  }
}
</script>

<style lang="scss" scoped>
.page-card { background: $admin-card; border-radius: $admin-radius; padding: 24px; box-shadow: $admin-shadow-sm; animation: fadeInUp .4s $admin-ease; }

</style>
