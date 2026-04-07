<template>
  <div class="page-card">
    <div class="page-toolbar">
      <el-input v-model="keyword" placeholder="搜索商品名称..." prefix-icon="el-icon-search" style="width:260px" @keyup.enter.native="load" clearable />
      <el-button type="primary" icon="el-icon-plus" @click="showForm({})">新增商品</el-button>
    </div>
    <el-table :data="products" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="图片" width="72">
        <template slot-scope="{ row }">
          <img :src="row.mainImage" class="thumb" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" show-overflow-tooltip />
      <el-table-column prop="pointsPrice" label="积分" width="100" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column prop="sales" label="销量" width="80" />
      <el-table-column label="状态" width="80">
        <template slot-scope="{ row }">{{ row.status ? '上架' : '下架' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template slot-scope="{ row }">
          <el-button size="mini" @click="showForm(row)">编辑</el-button>
          <el-button size="mini" :type="row.status ? 'warning' : 'success'" @click="toggle(row.id)">{{ row.status ? '下架' : '上架' }}</el-button>
          <el-button size="mini" type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="page" :page-size="10" :total="total" layout="prev, pager, next" @current-change="load" />
    <el-dialog :title="form.id ? '编辑商品' : '新增商品'" :visible.sync="formVisible" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类" required><el-select v-model="form.categoryId" placeholder="选择分类"><el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="积分" required><el-input-number v-model="form.pointsPrice" :min="1" /></el-form-item>
        <el-form-item label="库存" required><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="限兑"><el-input-number v-model="form.exchangeLimit" :min="0" /><span class="form-hint">0 = 不限制</span></el-form-item>
        <el-form-item label="图片" required>
          <div class="img-upload-area">
            <img v-if="form.mainImage" :src="form.mainImage" class="preview-img" />
            <div class="upload-actions">
              <el-button size="small" icon="el-icon-upload2" :loading="uploading" @click="$refs.imgInput.click()">本地上传</el-button>
              <el-input v-model="form.mainImage" placeholder="或输入图片URL" size="small" style="flex:1" />
            </div>
            <input ref="imgInput" type="file" accept="image/*" style="display:none" @change="handleUpload" />
          </div>
        </el-form-item>
        <el-form-item label="描述" required><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <span slot="footer"><el-button @click="formVisible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></span>
    </el-dialog>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() { return { products: [], categories: [], keyword: '', page: 1, total: 0, loading: false, formVisible: false, form: {}, uploading: false } },
  async mounted() { this.load(); const res = await api.getCategories(); this.categories = res.data || [] },
  methods: {
    async load() { this.loading = true; try { const res = await api.getProducts({ page: this.page, size: 10, keyword: this.keyword }); this.products = res.data.records || []; this.total = res.data.total || 0 } finally { this.loading = false } },
    showForm(p) { this.form = { ...p }; this.formVisible = true },
    async save() { await api.saveProduct(this.form); this.$message.success('保存成功'); this.formVisible = false; this.load() },
    async toggle(id) { await api.toggleProductStatus(id); this.$message.success('操作成功'); this.load() },
    async del(id) { await this.$confirm('确定删除？'); await api.deleteProduct(id); this.$message.success('已删除'); this.load() },
    async handleUpload(e) {
      const file = e.target.files[0]
      if (!file) return
      if (file.size > 5 * 1024 * 1024) return this.$message.warning('图片不能超过5MB')
      this.uploading = true
      try {
        const res = await api.uploadFile(file)
        if (res.data) { this.form.mainImage = res.data; this.$message.success('上传成功') }
      } catch (err) { this.$message.error('上传失败') }
      finally { this.uploading = false; e.target.value = '' }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-card {
  background: $admin-card;
  border-radius: $admin-radius;
  padding: 24px;
  box-shadow: $admin-shadow-sm;
  animation: fadeInUp .4s $admin-ease;
}
.page-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.thumb { width: 48px; height: 48px; object-fit: cover; border-radius: $admin-radius-sm; border: 1px solid $admin-border-light; }
.form-hint { margin-left: 8px; color: $admin-text-muted; font-size: 12px; }
.img-upload-area { display: flex; flex-direction: column; gap: 8px; }
.preview-img { width: 80px; height: 80px; object-fit: cover; border-radius: $admin-radius-sm; border: 1px solid $admin-border-light; }
.upload-actions { display: flex; gap: 8px; align-items: center; }
</style>
