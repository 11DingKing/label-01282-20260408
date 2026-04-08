<template>
  <div class="container detail-page" v-loading="loading">
    <div class="detail-card" v-if="product">
      <el-breadcrumb separator=">" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-if="categoryName">{{
          categoryName
        }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div class="detail-main">
        <!-- 左侧图片区 -->
        <div class="detail-img-area">
          <div
            class="main-img-wrap"
            @mouseenter="zooming = true"
            @mouseleave="zooming = false"
            @mousemove="onZoom"
          >
            <img :src="product.mainImage" ref="mainImg" />
            <transition name="fade">
              <div class="zoom-lens" v-show="zooming" :style="lensStyle"></div>
            </transition>
            <div class="img-tag" v-if="product.isNew">新品</div>
          </div>
          <transition name="fade">
            <div class="zoom-preview" v-show="zooming">
              <img :src="product.mainImage" :style="zoomImgStyle" />
            </div>
          </transition>
        </div>

        <!-- 右侧信息区 -->
        <div class="detail-info">
          <h1 class="product-title">{{ product.name }}</h1>
          <!-- 淘宝风格价格区 -->
          <div class="price-area">
            <div class="price-row">
              <span class="price-label">积分价</span>
              <span class="big-points">{{ product.pointsPrice | points }}</span>
              <span class="price-unit">积分</span>
              <span class="free-ship" v-if="userLevel >= 4">包邮</span>
            </div>
            <div class="promo-row" v-if="userLevel >= 2">
              <span class="promo-tag">等级优惠</span>
              <span>LV{{ userLevel }}会员享受专属折扣</span>
            </div>
          </div>

          <div class="info-rows">
            <div class="info-row">
              <span class="row-label">库存</span>
              <span :class="{ 'stock-low': product.stock < 10 }"
                >{{ product.stock }}件</span
              >
              <span v-if="product.stock < 10" class="stock-warning"
                >库存紧张</span
              >
            </div>
            <div class="info-row">
              <span class="row-label">已兑</span
              ><span>{{ product.sales }}件</span>
            </div>
            <div class="info-row" v-if="product.exchangeLimit">
              <span class="row-label">限兑</span
              ><span>每人{{ product.exchangeLimit }}件</span>
            </div>
            <div class="info-row">
              <span class="row-label">分类</span><span>{{ categoryName }}</span>
            </div>
          </div>

          <div class="qty-row">
            <span class="row-label">数量</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="product.stock"
              size="small"
            />
          </div>

          <div class="action-row">
            <el-button
              type="primary"
              size="large"
              @click="exchange"
              :loading="submitting"
              class="btn-exchange"
              >立即兑换</el-button
            >
            <el-button
              size="large"
              @click="addCart"
              :loading="cartLoading"
              class="btn-cart"
            >
              <i class="el-icon-shopping-cart-2"></i> 加入购物车
            </el-button>
            <el-button
              :type="favorited ? 'danger' : 'default'"
              :icon="favorited ? 'el-icon-star-on' : 'el-icon-star-off'"
              circle
              @click="toggleFav"
            />
          </div>
          <transition name="cart-fly">
            <div class="cart-success" v-if="cartAdded">✓ 已加入购物车</div>
          </transition>
        </div>
      </div>

      <!-- Tabs -->
      <el-tabs v-model="tab" class="detail-tabs">
        <el-tab-pane label="商品详情" name="detail">
          <div class="desc-content">{{ product.description }}</div>
        </el-tab-pane>
        <el-tab-pane :label="'评价(' + comments.length + ')'" name="comments">
          <div v-for="c in comments" :key="c.comment.id" class="comment-item">
            <div class="comment-user">
              <span>{{ c.nickname || "用户" }}</span>
              <el-rate :value="c.comment.rating" disabled />
            </div>
            <p>{{ c.comment.content }}</p>
            <div class="comment-images" v-if="c.comment.images">
              <img
                v-for="(img, i) in c.comment.images.split(',')"
                :key="i"
                :src="img"
              />
            </div>
          </div>
          <el-empty v-if="!comments.length" description="暂无评价" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import api from "@/api";
export default {
  data() {
    return {
      product: null,
      favorited: false,
      quantity: 1,
      tab: "detail",
      comments: [],
      loading: true,
      submitting: false,
      cartLoading: false,
      cartAdded: false,
      categoryName: "",
      zooming: false,
      lensX: 0,
      lensY: 0,
    };
  },
  computed: {
    userLevel() {
      return this.$store.state.user ? this.$store.state.user.level : 0;
    },
    lensStyle() {
      return { left: this.lensX + "px", top: this.lensY + "px" };
    },
    zoomImgStyle() {
      return {
        transform: `translate(${-this.lensX * 2}px, ${-this.lensY * 2}px)`,
      };
    },
  },
  async mounted() {
    try {
      const res = await api.getProductDetail(this.$route.params.id);
      this.product = res.data.product;
      this.favorited = res.data.favorited || false;
      const cats = await api.getCategories();
      const catData = Array.isArray(cats.data) ? cats.data : [];
      const cat = catData.find((c) => c.id === this.product.categoryId);
      this.categoryName = cat ? cat.name : "";
      const cRes = await api.getComments(this.product.id, {
        page: 1,
        size: 20,
      });
      this.comments = cRes.data.records || [];
    } finally {
      this.loading = false;
    }
  },
  methods: {
    async addCart() {
      if (!this.$store.getters.isLoggedIn) return this.$router.push("/login");
      this.cartLoading = true;
      try {
        await api.addToCart({
          productId: this.product.id,
          quantity: this.quantity,
        });
        this.$store.commit("SET_CART_COUNT", this.$store.state.cartCount + 1);
        this.cartAdded = true;
        setTimeout(() => {
          this.cartAdded = false;
        }, 2000);
      } finally {
        this.cartLoading = false;
      }
    },
    exchange() {
      if (!this.$store.getters.isLoggedIn) return this.$router.push("/login");
      this.$router.push({
        path: "/order/confirm",
        query: { productId: this.product.id, quantity: this.quantity },
      });
    },
    async toggleFav() {
      if (!this.$store.getters.isLoggedIn) return this.$router.push("/login");
      await api.toggleFavorite(this.product.id);
      this.favorited = !this.favorited;
      this.$message.success(this.favorited ? "已收藏" : "已取消收藏");
    },
    onZoom(e) {
      const rect = this.$refs.mainImg.getBoundingClientRect();
      this.lensX = Math.max(
        0,
        Math.min(e.clientX - rect.left - 50, rect.width - 100),
      );
      this.lensY = Math.max(
        0,
        Math.min(e.clientY - rect.top - 50, rect.height - 100),
      );
    },
  },
};
</script>

<style lang="scss" scoped>
.detail-card {
  padding: 0;
}
.breadcrumb {
  padding: 12px 0;
  font-size: 12px;
}

.detail-main {
  display: flex;
  gap: 24px;
  background: #fff;
  padding: 20px;
  border-radius: $radius-sm;
}

/* 图片区 */
.detail-img-area {
  width: 400px;
  flex-shrink: 0;
  position: relative;
}
.main-img-wrap {
  position: relative;
  overflow: hidden;
  border: 1px solid #e8e8e8;
  border-radius: $radius-sm;
  img {
    width: 100%;
    display: block;
  }
}
.img-tag {
  position: absolute;
  top: 0;
  left: 0;
  background: $primary-color;
  color: #fff;
  padding: 4px 12px;
  font-size: 11px;
  font-weight: 600;
}
.zoom-lens {
  position: absolute;
  width: 100px;
  height: 100px;
  border: 2px solid $primary-color;
  background: rgba(255, 80, 0, 0.08);
  pointer-events: none;
  z-index: 5;
}
.zoom-preview {
  position: absolute;
  left: 420px;
  top: 0;
  width: 400px;
  height: 400px;
  overflow: hidden;
  border: 1px solid #e8e8e8;
  background: #fff;
  z-index: 10;
  border-radius: $radius-sm;
  box-shadow: $shadow-lg;
  img {
    width: 800px;
    height: 800px;
    max-width: none;
  }
}

/* 信息区 */
.detail-info {
  flex: 1;
}
.product-title {
  font-size: 18px;
  font-weight: 700;
  line-height: 1.5;
  margin-bottom: 12px;
  color: #222;
}

/* 淘宝风格价格区 */
.price-area {
  background: #fff4f0;
  padding: 14px 16px;
  margin-bottom: 16px;
  border-radius: $radius-sm;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 2px;
}
.price-label {
  font-size: 12px;
  color: #999;
  margin-right: 8px;
}
.big-points {
  font-size: 32px;
  color: $primary-color;
  font-weight: 700;
  line-height: 1;
}
.price-unit {
  color: $primary-color;
  font-size: 14px;
  margin-left: 2px;
}
.free-ship {
  margin-left: 12px;
  background: $primary-color;
  color: #fff;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;
}
.promo-row {
  margin-top: 8px;
  font-size: 12px;
  color: #666;
}
.promo-tag {
  background: #ff9900;
  color: #fff;
  padding: 1px 6px;
  border-radius: 2px;
  font-size: 11px;
  margin-right: 6px;
}

.info-rows {
  margin-bottom: 16px;
}
.info-row {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
  font-size: 13px;
  color: #666;
}
.row-label {
  width: 50px;
  color: #999;
  flex-shrink: 0;
}
.stock-low {
  color: $secondary-color;
  font-weight: 600;
}
.stock-warning {
  margin-left: 8px;
  background: $secondary-color;
  color: #fff;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;
}

.qty-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  margin-bottom: 16px;
}

.action-row {
  display: flex;
  gap: 12px;
  align-items: center;
}
.btn-exchange {
  padding: 12px 40px !important;
  font-size: 16px !important;
  font-weight: 600 !important;
  border-radius: $radius-sm !important;
}
.btn-cart {
  padding: 12px 28px !important;
  border-radius: $radius-sm !important;
}

.cart-success {
  margin-top: 12px;
  color: $accent-green;
  font-weight: 600;
  font-size: 14px;
}
.cart-fly-enter-active {
  animation: cartPop 0.4s ease;
}
.cart-fly-leave-active {
  transition: opacity 0.3s;
}
.cart-fly-leave-to {
  opacity: 0;
}
@keyframes cartPop {
  0% {
    transform: scale(0.5);
    opacity: 0;
  }
  60% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

/* Tabs */
.detail-tabs {
  margin-top: 16px;
  background: #fff;
  padding: 0 20px 20px;
  border-radius: $radius-sm;
}
.desc-content {
  line-height: 1.8;
  color: #666;
  padding: 16px 0;
  white-space: pre-wrap;
}
.comment-item {
  padding: 14px 0;
  border-bottom: 1px solid #f5f5f5;
}
.comment-user {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
  font-size: 13px;
  color: #999;
}
.comment-images img {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: $radius-sm;
  margin-right: 6px;
  margin-top: 6px;
  cursor: pointer;
  transition: transform 0.2s;
  &:hover {
    transform: scale(1.06);
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter,
.fade-leave-to {
  opacity: 0;
}
</style>
