<template>
  <div class="container">
    <div class="card cat-nav">
      <h3 class="cat-title">全部分类</h3>
      <div class="cat-tags">
        <span :class="['cat-tag', { active: !activeCat }]" @click="selectCat(null)">全部</span>
        <span v-for="c in categories" :key="c.id" :class="['cat-tag', { active: activeCat === c.id }]" @click="selectCat(c.id)">{{ c.name }}</span>
      </div>
    </div>
    <div class="card sort-bar">
      <span :class="{ active: sort === '' }" @click="setSort('')">综合</span>
      <span :class="{ active: sort === 'sales' }" @click="setSort('sales')">销量</span>
      <span :class="{ active: sort === 'points' }" @click="setSort('points', order === 'asc' ? 'desc' : 'asc')">
        积分 <i :class="order === 'asc' ? 'el-icon-top' : 'el-icon-bottom'" />
      </span>
      <span class="result-count" v-if="total">共 {{ total }} 件商品</span>
    </div>
    <div class="product-grid" v-loading="loading">
      <product-card v-for="p in products" :key="p.id" :product="p" />
    </div>
    <el-empty v-if="!loading && !products.length" description="暂无商品" />
    <el-pagination v-if="total > 0" :current-page.sync="page" :page-size="20" :total="total" layout="prev, pager, next" @current-change="load" style="text-align:center;margin-top:24px" />
  </div>
</template>

<script>
import api from '@/api'
import ProductCard from '@/components/ProductCard.vue'
export default {
  components: { ProductCard },
  data() { return { categories: [], products: [], activeCat: null, sort: '', order: 'desc', page: 1, total: 0, loading: false } },
  async mounted() {
    const res = await api.getCategories()
    if (!res._error) this.categories = (Array.isArray(res.data) ? res.data : []).filter(c => c.parentId === 0)
    this.load()
  },
  methods: {
    selectCat(id) { this.activeCat = id; this.page = 1; this.load() },
    setSort(s, o) { this.sort = s; this.order = o || 'desc'; this.page = 1; this.load() },
    async load() {
      this.loading = true
      try {
        const res = await api.getProducts({ page: this.page, size: 20, categoryId: this.activeCat, sort: this.sort, order: this.order })
        if (!res._error) { this.products = res.data.records || []; this.total = res.data.total || 0 }
      } finally { this.loading = false }
    }
  }
}
</script>

<style lang="scss" scoped>
.cat-nav { padding: 16px 20px; }
.cat-title { font-size: 16px; font-weight: 600; margin-bottom: 12px; }
.cat-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.cat-tag {
  padding: 8px 18px; border-radius: $radius-xl; cursor: pointer; font-size: 13px; font-weight: 500;
  background: #F5F5FA; transition: all .25s $ease-out;
  &:hover { background: $bg-warm; color: $primary-color; }
  &.active { background: linear-gradient(135deg, $primary-color, $primary-light); color: #fff; box-shadow: $shadow-glow; }
}
.sort-bar {
  display: flex; gap: 28px; align-items: center;
  span { cursor: pointer; padding: 4px 0; font-weight: 500; color: $text-secondary; transition: color .2s;
    &.active { color: $primary-color; font-weight: 700; }
  }
  .result-count { margin-left: auto; font-size: 13px; color: $text-light; cursor: default; }
}
.product-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 16px; margin-top: 16px; }
</style>
