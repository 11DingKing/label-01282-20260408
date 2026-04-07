<template>
  <div id="app"><router-view /></div>
</template>

<style lang="scss">
#app { min-height: 100vh; }

/* 分页组件样式优化 */
.el-pagination {
  .btn-prev, .btn-next {
    background: #fff !important;
    border: 1px solid #dcdfe6 !important;
    border-radius: 4px !important;
    color: #333 !important;
    &:hover { color: #ff9900 !important; border-color: #ff9900 !important; }
    &.disabled { color: #c0c4cc !important; border-color: #e4e7ed !important; cursor: not-allowed; }
  }
  .el-pager li {
    background: #fff !important;
    border: 1px solid #dcdfe6 !important;
    border-radius: 4px !important;
    color: #333 !important;
    font-weight: 500 !important;
    min-width: 34px !important;
    height: 34px !important;
    line-height: 34px !important;
    margin: 0 3px !important;
    &:hover { color: #ff9900 !important; border-color: #ff9900 !important; }
    &.active {
      background: #ff9900 !important;
      border-color: #ff9900 !important;
      color: #fff !important;
    }
  }
}
</style>
