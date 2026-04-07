<template>
  <div class="container"><div class="card">
    <div class="addr-header">
      <h2 class="page-title">📍 收货地址</h2>
      <el-button type="primary" size="small" @click="showForm=true;form={}" icon="el-icon-plus" round>新增地址</el-button>
    </div>
    <div v-for="a in addresses" :key="a.id" class="addr-item">
      <div class="addr-main">
        <div class="addr-name"><strong>{{ a.receiverName }}</strong> <span>{{ a.receiverPhone }}</span> <el-tag v-if="a.isDefault" size="mini" type="warning">默认</el-tag></div>
        <div class="addr-detail">{{ a.province }}{{ a.city }}{{ a.district }}{{ a.detail }}</div>
      </div>
      <div class="addr-actions">
        <el-button size="mini" @click="edit(a)" round>编辑</el-button>
        <el-button size="mini" type="danger" @click="del(a.id)" round>删除</el-button>
      </div>
    </div>
    <el-empty v-if="!addresses.length" description="暂无地址" />
    <el-dialog :title="form.id ? '编辑地址' : '新增地址'" :visible.sync="showForm" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="姓名"><el-input v-model="form.receiverName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.receiverPhone" /></el-form-item>
        <el-form-item label="省"><el-input v-model="form.province" /></el-form-item>
        <el-form-item label="市"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="区"><el-input v-model="form.district" /></el-form-item>
        <el-form-item label="详细地址"><el-input v-model="form.detail" /></el-form-item>
        <el-form-item label="默认"><el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button @click="showForm=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></span>
    </el-dialog>
  </div></div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { addresses: [], showForm: false, form: {} } },
  mounted() { this.load() },
  methods: {
    async load() { const res = await api.getAddresses(); this.addresses = Array.isArray(res.data) ? res.data : [] },
    edit(a) { this.form = { ...a }; this.showForm = true },
    async save() { await api.saveAddress(this.form); this.$message.success('保存成功'); this.showForm = false; this.load() },
    async del(id) { await this.$confirm('确定删除？'); await api.deleteAddress(id); this.$message.success('已删除'); this.load() }
  }
}
</script>

<style lang="scss" scoped>
.page-title { font-size: 20px; font-weight: 700; }
.addr-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.addr-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 18px; border: 1px solid $border-light; border-radius: $radius; margin-bottom: 12px;
  transition: all .2s $ease-out;
  &:hover { border-color: $border-color; box-shadow: $shadow; }
}
.addr-name { font-size: 14px; margin-bottom: 6px; span { color: $text-secondary; margin-left: 8px; } }
.addr-detail { font-size: 13px; color: $text-secondary; }
</style>
