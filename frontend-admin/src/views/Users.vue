<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-input v-model="keyword" placeholder="搜索用户名/昵称..." prefix-icon="el-icon-search" style="width:260px" @keyup.enter.native="load" clearable>
        <el-button slot="append" icon="el-icon-search" @click="load" />
      </el-input>
    </div>
    <el-table :data="users" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="points" label="当前积分" width="100" />
      <el-table-column prop="totalPoints" label="累计积分" width="100" />
      <el-table-column label="等级" width="70">
        <template slot-scope="{ row }">LV{{ row.level }}</template>
      </el-table-column>
      <el-table-column label="角色" width="80">
        <template slot-scope="{ row }">{{ row.role ? '管理员' : '用户' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template slot-scope="{ row }">
          <el-button size="mini" @click="showAdjust(row)">调整积分</el-button>
          <el-button size="mini" type="warning" @click="resetPwd(row.id)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="page" :page-size="10" :total="total" layout="prev, pager, next" @current-change="load" />
    <el-dialog title="调整积分" :visible.sync="adjustVisible" width="420px">
      <el-form label-width="80px">
        <el-form-item label="用户"><span class="dialog-user">{{ adjustUser.nickname }}</span></el-form-item>
        <el-form-item label="积分" required><el-input-number v-model="adjustPoints" /></el-form-item>
        <el-form-item label="备注" required><el-input v-model="adjustRemark" placeholder="调整原因" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button @click="adjustVisible=false">取消</el-button><el-button type="primary" @click="doAdjust">确定</el-button></span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { users: [], keyword: '', page: 1, total: 0, loading: false, adjustVisible: false, adjustUser: {}, adjustPoints: 0, adjustRemark: '' } },
  mounted() { this.load() },
  methods: {
    async load() { this.loading = true; try { const res = await api.getUsers({ page: this.page, size: 10, keyword: this.keyword }); this.users = res.data.records || []; this.total = res.data.total || 0 } finally { this.loading = false } },
    showAdjust(user) { this.adjustUser = user; this.adjustPoints = 0; this.adjustRemark = ''; this.adjustVisible = true },
    async doAdjust() { await api.adjustPoints({ userId: this.adjustUser.id, points: this.adjustPoints, remark: this.adjustRemark }); this.$message.success('调整成功'); this.adjustVisible = false; this.load() },
    async resetPwd(id) { await this.$confirm('确定重置密码为123456？'); await api.resetPassword({ userId: id }); this.$message.success('已重置') }
  }
}
</script>

<style lang="scss" scoped>
.page-card { background: $admin-card; border-radius: $admin-radius; padding: 24px; box-shadow: $admin-shadow-sm; animation: fadeInUp .4s $admin-ease; }
.page-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.dialog-user { font-weight: 600; color: $admin-text; }
</style>
