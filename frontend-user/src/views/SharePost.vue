<template>
  <div class="container">
    <div class="card">
      <h2 class="page-title">📝 发表晒单</h2>
      <div class="share-tips">
        <i class="el-icon-info"></i>
        晒单要求：至少 <b>3张图片</b> + <b>10字以上文字描述</b>，审核通过可获得 <b>200积分</b> 奖励
      </div>
      <el-form :model="form" :rules="rules" ref="form" label-width="80px" style="max-width:600px;margin-top:20px">
        <el-form-item label="关联订单" prop="orderId">
          <el-select v-model="form.orderId" placeholder="选择已完成的订单" filterable @change="onOrderChange" style="width:100%">
            <el-option v-for="o in completedOrders" :key="o.order.id" :label="'订单 ' + o.order.orderNo + ' (' + o.order.totalPoints + '积分)'" :value="o.order.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="晒单内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="分享你的使用体验（至少10个字）" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="晒单图片" prop="images" :error="imageError">
          <el-upload action="/api/file/upload" :headers="uploadHeaders" :on-success="onUploadSuccess" :on-remove="onUploadRemove" :file-list="fileList" list-type="picture-card" :limit="6" accept="image/*">
            <i class="el-icon-plus"></i>
          </el-upload>
          <div class="upload-tip">
            已上传 <b :class="{ 'count-ok': imageUrls.length >= 3, 'count-warn': imageUrls.length < 3 }">{{ imageUrls.length }}</b>/6 张
            <span v-if="imageUrls.length < 3" class="count-warn">（还需上传 {{ 3 - imageUrls.length }} 张）</span>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="submitting" round>提交晒单</el-button>
          <el-button @click="$router.back()" round>取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import api from '@/api'
export default {
  data() {
    return {
      form: { orderId: null, productId: null, content: '', images: '' },
      rules: {
        orderId: [{ required: true, message: '请选择关联订单', trigger: 'change' }],
        content: [
          { required: true, message: '请输入晒单内容', trigger: 'blur' },
          { min: 10, message: '晒单内容至少10个字', trigger: 'blur' }
        ]
      },
      completedOrders: [], fileList: [], imageUrls: [], submitting: false,
      imageError: ''
    }
  },
  computed: {
    uploadHeaders() { return { Authorization: `Bearer ${this.$store.state.token}` } }
  },
  async mounted() {
    const res = await api.getOrders({ status: 2, page: 1, size: 100 })
    this.completedOrders = res.data.records || []
    if (this.$route.query.orderId) {
      this.form.orderId = Number(this.$route.query.orderId)
      this.onOrderChange(this.form.orderId)
    }
  },
  methods: {
    onOrderChange(orderId) {
      const order = this.completedOrders.find(o => o.order.id === orderId)
      if (order && order.items && order.items.length > 0) this.form.productId = order.items[0].productId
    },
    onUploadSuccess(res) {
      if (res.code === 200) this.imageUrls.push(res.data)
      this.imageError = ''
    },
    onUploadRemove(file) {
      const url = file.response ? file.response.data : file.url
      this.imageUrls = this.imageUrls.filter(u => u !== url)
    },
    async submit() {
      try { await this.$refs.form.validate() } catch (e) { return }
      // 前端硬性校验：至少3张图片
      if (this.imageUrls.length < 3) {
        this.imageError = '请至少上传3张晒单图片（当前' + this.imageUrls.length + '张）'
        return
      }
      this.imageError = ''
      this.submitting = true
      try {
        this.form.images = this.imageUrls.join(',')
        await api.submitShare(this.form)
        this.$message.success('晒单提交成功，审核通过后将获得200积分奖励')
        this.$router.push('/shares')
      } finally { this.submitting = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-title { font-size: 20px; font-weight: 700; }
.share-tips {
  margin-top: 12px; padding: 12px 16px; background: #FFF7ED; border-radius: 8px;
  font-size: 13px; color: #92400E; line-height: 1.6;
  i { margin-right: 6px; color: #F59E0B; }
  b { color: #D97706; }
}
.upload-tip { font-size: 12px; color: $text-light; margin-top: 6px; }
.count-ok { color: #10B981; }
.count-warn { color: #EF4444; }
</style>
