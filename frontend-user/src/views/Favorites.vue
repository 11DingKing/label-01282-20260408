<template>
  <div class="container">
    <div class="card page-header-card">
      <h2 class="page-title">❤️ 我的收藏</h2>
      <span class="fav-count" v-if="total">共 {{ total }} 件商品</span>
    </div>
    <div class="product-grid" v-loading="loading">
      <product-card v-for="p in products" :key="p.id" :product="p" />
    </div>
    <el-empty v-if="!loading && !products.length" description="暂无收藏" />
    <el-pagination v-if="total > 0" :current-page.sync="page" :page-size="20" :total="total" layout="prev, pager, next" @current-change="load" style="text-align:center;margin-top:20px" />
  </div>
</template>

<script>
import api from '@/api'
import ProductCard from '@/components/ProductCard.vue'
export default {
  components: { ProductCard },
  data() { return { products: [], page: 1, total: 0, loading: false } },
  mounted() { this.load() },
  methods: {
    async load() {
      this.loading = true
      try {
        const res = await api.getFavorites({ page: this.page, size: 20 })
        if (!res._error) { this.products = res.data.records || []; this.total = res.data.total || 0 }
      } finally { this.loading = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-header-card { display: flex; justify-content: space-between; align-items: center; }
.page-title { font-size: 20px; font-weight: 700; }
.fav-count { font-size: 14px; color: $text-light; }
.product-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 16px; margin-top: 16px; }
</style>
