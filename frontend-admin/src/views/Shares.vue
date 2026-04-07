<template>
  <div class="page-card">
    <el-tabs v-model="status" @tab-click="load">
      <el-tab-pane label="待审核" name="0" />
      <el-tab-pane label="已通过" name="1" />
      <el-tab-pane label="已拒绝" name="2" />
    </el-tabs>
    <el-table :data="shares" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column label="图片" width="200">
        <template slot-scope="{ row }">
          <div class="img-row">
            <img v-for="(img, i) in (row.images || '').split(',')" :key="i" :src="img" class="share-thumb" />
          </div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template slot-scope="{ row }">{{ ['待审核','已通过','已拒绝'][row.status] }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" v-if="status === '0'">
        <template slot-scope="{ row }">
          <el-button size="mini" type="success" @click="audit(row.id, 1)">通过</el-button>
          <el-button size="mini" type="danger" @click="audit(row.id, 2)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="page" :page-size="10" :total="total" layout="prev, pager, next" @current-change="load" />
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { shares: [], status: '0', page: 1, total: 0, loading: false } },
  mounted() { this.load() },
  methods: {
    async load() { this.loading = true; try { const res = await api.getShares({ page: this.page, size: 10, status: this.status }); this.shares = res.data.records || []; this.total = res.data.total || 0 } finally { this.loading = false } },
    async audit(id, status) { await api.auditShare({ id, status }); this.$message.success('操作成功'); this.load() }
  }
}
</script>

<style lang="scss" scoped>
.page-card { background: $admin-card; border-radius: $admin-radius; padding: 24px; box-shadow: $admin-shadow-sm; animation: fadeInUp .4s $admin-ease; }
.img-row { display: flex; gap: 4px; flex-wrap: wrap; }
.share-thumb { width: 44px; height: 44px; object-fit: cover; border-radius: $admin-radius-sm; border: 1px solid $admin-border-light; }
</style>
