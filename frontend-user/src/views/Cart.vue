<template>
  <div class="container">
    <div class="card">
      <h2 class="page-title">🛒 购物车</h2>
      <el-table
        :data="items"
        v-loading="loading"
        @selection-change="onSelect"
        ref="table"
        empty-text="购物车是空的"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column label="商品" min-width="300">
          <template slot-scope="{ row }">
            <div
              class="cart-product"
              @click="$router.push(`/product/${row.product.id}`)"
            >
              <img :src="row.product.mainImage" />
              <span>{{ row.product.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="积分" width="120"
          ><template slot-scope="{ row }"
            ><span class="points-text">{{
              row.product.pointsPrice
            }}</span></template
          ></el-table-column
        >
        <el-table-column label="数量" width="150"
          ><template slot-scope="{ row }"
            ><el-input-number
              v-model="row.cart.quantity"
              :min="1"
              :max="row.product.stock"
              size="mini"
              @change="updateQty(row)" /></template
        ></el-table-column>
        <el-table-column label="小计" width="120"
          ><template slot-scope="{ row }"
            ><span class="points-text">{{
              row.product.pointsPrice * row.cart.quantity
            }}</span></template
          ></el-table-column
        >
        <el-table-column label="操作" width="80"
          ><template slot-scope="{ row }"
            ><el-button type="text" @click="remove(row)" style="color: #ff4757"
              >删除</el-button
            ></template
          ></el-table-column
        >
      </el-table>
      <div class="cart-footer">
        <div class="footer-left">
          <el-checkbox v-model="allChecked" @change="checkAll"
            >全选</el-checkbox
          >
          <span class="free-ship-tip" v-if="userLevel >= 4"
            >🚚 LV{{ userLevel }}免运费</span
          >
        </div>
        <div class="footer-right">
          <span class="selected-info"
            >已选 {{ selected.length }} 件，总需积分:
          </span>
          <span class="total-points" :class="{ insufficient: isInsufficient }"
            >{{ totalPoints | points }} 积分</span
          >
          <span v-if="isInsufficient" class="deficit-tip"
            >（还差 <span>{{ deficit }}</span> 积分）</span
          >
          <el-button
            type="primary"
            :disabled="!selected.length || isInsufficient"
            @click="goCheckout"
            round
            >去兑换</el-button
          >
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from "@/api";
export default {
  data() {
    return {
      items: [],
      selected: [],
      allChecked: false,
      loading: true,
      initializingSelection: false,
    };
  },
  computed: {
    totalPoints() {
      return this.selected.reduce(
        (sum, r) => sum + r.product.pointsPrice * r.cart.quantity,
        0,
      );
    },
    userPoints() {
      return this.$store.state.user ? this.$store.state.user.points : 0;
    },
    userLevel() {
      return this.$store.state.user ? this.$store.state.user.level : 0;
    },
    isInsufficient() {
      return this.selected.length > 0 && this.totalPoints > this.userPoints;
    },
    deficit() {
      return this.totalPoints - this.userPoints;
    },
  },
  async mounted() {
    await this.load();
  },
  methods: {
    async load() {
      this.loading = true;
      try {
        const res = await api.getCart();
        this.items = Array.isArray(res.data) ? res.data : [];
        this.initializingSelection = true;
        this.$nextTick(() => {
          this.items.forEach((r) => {
            this.$refs.table &&
              this.$refs.table.toggleRowSelection(r, r.cart.checked === 1);
          });
          this.selected = this.items.filter((r) => r.cart.checked === 1);
          this.allChecked =
            this.selected.length === this.items.length && this.items.length > 0;
          this.initializingSelection = false;
        });
      } finally {
        this.loading = false;
      }
    },
    async onSelect(sel) {
      this.selected = sel;
      this.allChecked =
        sel.length === this.items.length && this.items.length > 0;
      if (this.initializingSelection) return;
      const selectedSet = new Set(sel.map((r) => r.cart.id));
      const updates = [];
      this.items.forEach((r) => {
        const shouldChecked = selectedSet.has(r.cart.id) ? 1 : 0;
        if (r.cart.checked !== shouldChecked) {
          r.cart.checked = shouldChecked;
          updates.push(
            api.updateCart({ cartId: r.cart.id, checked: shouldChecked }),
          );
        }
      });
      if (updates.length) {
        try {
          await Promise.all(updates);
        } catch (e) {}
      }
    },
    async checkAll(val) {
      this.initializingSelection = true;
      this.items.forEach(
        (r) => this.$refs.table && this.$refs.table.toggleRowSelection(r, val),
      );
      try {
        await api.checkAllCart(!!val);
      } finally {
        this.initializingSelection = false;
      }
    },
    async updateQty(row) {
      await api.updateCart({
        cartId: row.cart.id,
        quantity: row.cart.quantity,
      });
    },
    async remove(row) {
      await api.deleteCart({ cartIds: [row.cart.id] });
      this.$message.success("已删除");
      this.load();
      this.$store.commit("SET_CART_COUNT", this.$store.state.cartCount - 1);
    },
    goCheckout() {
      if (this.isInsufficient) {
        this.$message.warning("积分不足");
        return;
      }
      this.$router.push("/order/confirm");
    },
  },
};
</script>

<style lang="scss" scoped>
.page-title {
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 700;
}
.cart-product {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
  img {
    width: 64px;
    height: 64px;
    object-fit: cover;
    border-radius: $radius-sm;
  }
  span {
    font-weight: 500;
  }
}
.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0 4px;
  border-top: 1px solid $border-light;
  margin-top: 20px;
}
.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.free-ship-tip {
  background: linear-gradient(135deg, $primary-color, $secondary-color);
  color: #fff;
  padding: 3px 12px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}
.footer-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.selected-info {
  color: $text-secondary;
  font-size: 14px;
}
.total-points {
  font-size: 26px;
  color: $primary-color;
  font-weight: 700;
  letter-spacing: -0.03em;
  &.insufficient {
    color: #ff4757;
  }
}
.deficit-tip {
  color: #ff4757;
  font-size: 13px;
  span {
    font-weight: 700;
    font-size: 16px;
  }
}
</style>
