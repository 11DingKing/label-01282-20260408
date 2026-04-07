<template>
  <div class="page-card">
    <div class="page-toolbar">
      <div></div>
      <el-button type="primary" icon="el-icon-plus" @click="showForm({})">新增任务</el-button>
    </div>
    <el-table :data="tasks">
      <el-table-column prop="name" label="任务名" />
      <el-table-column label="类型" width="80">
        <template slot-scope="{ row }">{{ row.type === 1 ? '每日' : '每周' }}</template>
      </el-table-column>
      <el-table-column prop="rewardPoints" label="奖励积分" width="100" />
      <el-table-column prop="targetCount" label="目标次数" width="100" />
      <el-table-column prop="action" label="动作" width="120" />
      <el-table-column label="状态" width="80">
        <template slot-scope="{ row }">{{ row.status ? '启用' : '禁用' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template slot-scope="{ row }">
          <el-button size="mini" @click="showForm(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog :title="form.id ? '编辑任务' : '新增任务'" :visible.sync="formVisible" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述" required><el-input v-model="form.description" /></el-form-item>
        <el-form-item label="类型" required>
          <el-radio-group v-model="form.type">
            <el-radio :label="1">每日</el-radio>
            <el-radio :label="2">每周</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="奖励积分" required><el-input-number v-model="form.rewardPoints" :min="1" /></el-form-item>
        <el-form-item label="目标次数" required><el-input-number v-model="form.targetCount" :min="1" /></el-form-item>
        <el-form-item label="动作" required><el-input v-model="form.action" placeholder="sign / browse / share / game / invite / exchange" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button @click="formVisible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { tasks: [], formVisible: false, form: {} } },
  async mounted() { const res = await api.getTasks({ page: 1, size: 50 }); this.tasks = res.data.records || [] },
  methods: {
    showForm(t) { this.form = { ...t }; this.formVisible = true },
    async save() { await api.saveTask(this.form); this.$message.success('保存成功'); this.formVisible = false; const res = await api.getTasks({ page: 1, size: 50 }); this.tasks = res.data.records || [] }
  }
}
</script>

<style lang="scss" scoped>
.page-card { background: $admin-card; border-radius: $admin-radius; padding: 24px; box-shadow: $admin-shadow-sm; animation: fadeInUp .4s $admin-ease; }
.page-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }

</style>
