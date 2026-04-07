<template>
  <div class="page-card" v-loading="loading">
    <div class="config-header">
      <div class="config-icon">⚙️</div>
      <div>
        <h3>积分规则配置</h3>
        <p>管理签到、任务、兑换等积分获取和消耗规则</p>
      </div>
    </div>
    <el-table :data="configs" :show-header="true">
      <el-table-column prop="configKey" label="规则标识" width="180" />
      <el-table-column prop="configName" label="规则名称" width="200" />
      <el-table-column label="积分值" width="200">
        <template slot-scope="{ row }">
          <el-input-number v-model="row.configValue" :min="0" :max="99999" size="small" />
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明" />
      <el-table-column label="操作" width="100" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="primary" size="mini" @click="save(row)" :loading="row._saving">保存</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { configs: [], loading: true } },
  async mounted() {
    try {
      const res = await api.getPointConfigs()
      this.configs = (res.data || []).map(c => ({ ...c, _saving: false }))
    } finally { this.loading = false }
  },
  methods: {
    async save(row) {
      row._saving = true
      try { await api.updatePointConfig({ id: row.id, configValue: row.configValue }); this.$message.success('保存成功') } finally { row._saving = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-card { background: $admin-card; border-radius: $admin-radius; padding: 24px; box-shadow: $admin-shadow-sm; animation: fadeInUp .4s $admin-ease; }
.config-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid $admin-border;
  h3 { font-size: 16px; font-weight: 600; margin-bottom: 4px; }
  p { font-size: 13px; color: $admin-text-muted; }
}
.config-icon { font-size: 36px; }

</style>
