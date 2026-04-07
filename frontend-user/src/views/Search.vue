<template>
  <div class="container">
    <div v-if="keyword">
      <div class="card"><h3>搜索结果: "{{ keyword }}" <span style="color:#999;font-size:14px;font-weight:normal">共{{ total }}件</span></h3></div>
      <div class="product-grid" v-loading="loading">
        <product-card v-for="p in products" :key="p.id" :product="p" />
      </div>
      <el-empty v-if="!loading && !products.length" description="未找到相关商品" />
      <el-pagination v-if="total > 0" :current-page.sync="page" :page-size="20" :total="total" layout="prev, pager, next" @current-change="load" style="text-align:center;margin-top:24px" />
    </div>
  </div>
</template>

<script>
import api from '@/api'
import ProductCard from '@/components/ProductCard.vue'
export default {
  components: { ProductCard },
  data() { return { searchInput: '', products: [], loading: false, page: 1, total: 0, history: [] } },
  computed: { keyword() { return this.$route.query.q || '' } },
  watch: { keyword(val) { this.searchInput = val; this.page = 1; if (val) this.load(); else this.loadHistory() } },
  mounted() { this.searchInput = this.keyword; if (this.keyword) this.load(); this.loadHistory() },
  methods: {
    async load() {
      this.loading = true
      try { const res = await api.searchProducts({ keyword: this.keyword, page: this.page, size: 20 }); this.products = res.data.records || []; this.total = res.data.total || 0 } finally { this.loading = false }
    },
    async loadHistory() {
      if (this.$store.getters.isLoggedIn) {
        try { const res = await api.getSearchHistory(); if (!res._error) this.history = Array.isArray(res.data) ? res.data : [] } catch (e) {}
      }
    },
    doSearch() {
      if (this.searchInput.trim()) {
        this.$router.push({ path: '/search', query: { q: this.searchInput.trim() } })
      }
    },
    searchByHistory(kw) { this.searchInput = kw; this.$router.push({ path: '/search', query: { q: kw } }) },
    async clearHistory() { await api.clearSearchHistory(); this.history = []; this.$message.success('已清空') },
    async fetchSuggestions(queryString, cb) {
      if (!queryString || queryString.length < 1) return cb([])
      try {
        const res = await api.getSearchSuggestions(queryString)
        cb((res.data || []).map(s => ({ value: s })))
      } catch (e) { cb([]) }
    },
    onSuggestSelect(item) { this.$router.push({ path: '/search', query: { q: item.value } }) }
  }
}
</script>

<style lang="scss" scoped>
.search-bar-card { padding: 20px; }
.search-input-wrap { max-width: 600px; margin: 0 auto; }
.search-history { margin-top: 16px; }
.history-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; color: #666; font-size: 14px; }
.history-tags { display: flex; flex-wrap: wrap; }
.product-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 16px; margin-top: 16px; }
</style>
