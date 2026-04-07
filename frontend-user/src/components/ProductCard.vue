<template>
  <div class="product-card" @click="$router.push(`/product/${product.id}`)">
    <div class="card-img">
      <img :src="product.mainImage" :alt="product.name" />
      <div v-if="product.isNew" class="badge badge-new">新品</div>
      <div v-if="product.stock <= 5 && product.stock > 0" class="badge badge-stock">仅剩{{ product.stock }}件</div>
      <div v-if="product.stock === 0" class="badge badge-sold">已兑完</div>
    </div>
    <div class="card-info">
      <h3 class="card-title">{{ product.name }}</h3>
      <div class="card-price-row">
        <span class="price-num">{{ product.pointsPrice | points }}</span>
        <span class="price-unit">积分</span>
      </div>
      <div class="card-meta">
        <span class="card-sales">{{ product.sales }}人已兑</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  props: { product: { type: Object, required: true } }
}
</script>

<style lang="scss" scoped>
.product-card {
  background: $card-bg;
  border-radius: $radius-sm;
  overflow: hidden;
  cursor: pointer;
  transition: all .25s ease;
  &:hover {
    box-shadow: 0 4px 20px rgba(0,0,0,.1);
    transform: translateY(-2px);
  }
}
.card-img {
  position: relative;
  padding-top: 100%;
  overflow: hidden;
  background: #f8f8f8;
}
.card-img img {
  position: absolute;
  top: 0; left: 0;
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform .4s ease;
}
.product-card:hover .card-img img { transform: scale(1.04); }

.badge {
  position: absolute;
  font-size: 11px;
  padding: 2px 8px;
  font-weight: 600;
  z-index: 2;
}
.badge-new {
  top: 8px; left: 0;
  background: $primary-color;
  color: #fff;
  border-radius: 0 10px 10px 0;
}
.badge-stock {
  top: 8px; right: 8px;
  background: rgba(0,0,0,.6);
  color: #fff;
  border-radius: 2px;
}
.badge-sold {
  top: 8px; right: 8px;
  background: rgba(0,0,0,.45);
  color: rgba(255,255,255,.85);
  border-radius: 2px;
}

.card-info { padding: 10px 12px 12px; }
.card-title {
  font-size: 13px;
  color: $text-primary;
  line-height: 1.45;
  height: 38px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 8px;
  font-weight: 400;
}
.card-price-row {
  display: flex;
  align-items: baseline;
  margin-bottom: 4px;
}
.price-num {
  font-size: 22px;
  font-weight: 700;
  color: $primary-color;
  line-height: 1;
  &::before { content: ''; }
}
.price-unit {
  font-size: 12px;
  color: $primary-color;
  margin-left: 2px;
}
.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-sales { color: #999; font-size: 12px; }
</style>
