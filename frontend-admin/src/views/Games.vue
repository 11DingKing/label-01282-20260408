<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-tabs v-model="gameType" @tab-click="load" style="margin-bottom:0">
        <el-tab-pane label="🎡 大转盘" name="1" />
        <el-tab-pane label="🎰 刮刮乐" name="2" />
      </el-tabs>
      <el-button type="primary" icon="el-icon-plus" @click="showForm({})">新增奖品</el-button>
    </div>
    <el-table :data="prizes">
      <el-table-column prop="name" label="奖品名称" />
      <el-table-column prop="points" label="积分" width="100" />
      <el-table-column label="概率" width="100">
        <template slot-scope="{ row }">{{ row.probability }}%</template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="80">
        <template slot-scope="{ row }">{{ row.status ? '启用' : '禁用' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template slot-scope="{ row }">
          <el-button size="mini" @click="showForm(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog :title="form.id ? '编辑奖品' : '新增奖品'" :visible.sync="formVisible" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="积分" required><el-input-number v-model="form.points" :min="0" /></el-form-item>
        <el-form-item label="概率%" required><el-input-number v-model="form.probability" :min="0" :max="100" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button @click="formVisible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { prizes: [], gameType: '1', formVisible: false, form: {} } },
  mounted() { this.load() },
  methods: {
    async load() { const res = await api.getPrizes({ gameType: this.gameType }); this.prizes = res.data || [] },
    showForm(p) { this.form = { ...p, gameType: parseInt(this.gameType) }; this.formVisible = true },
    async save() { await api.savePrize(this.form); this.$message.success('保存成功'); this.formVisible = false; this.load() }
  }
}
</script>

<style lang="scss" scoped>
.page-card { background: $admin-card; border-radius: $admin-radius; padding: 24px; box-shadow: $admin-shadow-sm; animation: fadeInUp .4s $admin-ease; }
.page-toolbar { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 8px; }

</style>
