<template>
  <div class="page-card">
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderId" label="订单ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column label="类型" width="80">
        <template slot-scope="{ row }">{{ row.type === 1 ? '退货' : '换货' }}</template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" show-overflow-tooltip />
      <el-table-column prop="refundPoints" label="退还积分" width="100" />
      <el-table-column label="状态" width="90">
        <template slot-scope="{ row }">{{ ['待审核','已通过','已拒绝'][row.status] }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template slot-scope="{ row }">
          <template v-if="row.status === 0">
            <el-button size="mini" type="success" @click="handle(row.id, 1)">通过</el-button>
            <el-button size="mini" type="danger" @click="handle(row.id, 2)">拒绝</el-button>
          </template>
          <span v-else class="done-text">已处理</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="page" :page-size="10" :total="total" layout="prev, pager, next" @current-change="load" />
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { list: [], page: 1, total: 0, loading: false } },
  mounted() { this.load() },
  methods: {
    async load() { this.loading = true; try { const res = await api.getAfterSales({ page: this.page, size: 10 }); this.list = res.data.records || []; this.total = res.data.total || 0 } finally { this.loading = false } },
    async handle(id, status) { await api.handleAfterSale({ id, status }); this.$message.success('操作成功'); this.load() }
  }
}
</script>

<style lang="scss" scoped>
.page-card { background: $admin-card; border-radius: $admin-radius; padding: 24px; box-shadow: $admin-shadow-sm; animation: fadeInUp .4s $admin-ease; }
.done-text { color: $admin-text-muted; font-size: 13px; }
</style>
