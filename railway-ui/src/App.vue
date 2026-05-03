<template>
  <router-view />
</template>

<style>
* {
  box-sizing: border-box;
}
body {
  margin: 0;
  font-family: "Microsoft YaHei", "PingFang SC", Arial, sans-serif;
  background: #f3f6fb;
  color: #1f2d3d;
}
#app {
  min-height: 100vh;
}
.page-section {
  margin-top: 16px;
}
.grid-gap {
  row-gap: 16px;
}
.page-card {
  border-radius: 14px;
  box-shadow: 0 8px 24px rgba(17, 65, 142, 0.06);
  border: 1px solid #e8eef8;
  overflow: hidden;
}
.page-card :is(.el-card__header) {
  padding: 14px 16px;
  border-bottom: 1px solid #edf2fb;
  background: #f9fbff;
}
.page-card :is(.el-card__body) {
  padding: 14px 16px;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 4px 2px;
}
.page-title {
  font-size: 20px;
  font-weight: 700;
  color: #1d3f7a;
}
.table-wrap :is(.el-table th.el-table__cell) {
  background: #f6f8fc;
  color: #2f466d;
  font-weight: 600;
}
.table-wrap :is(.el-table td.el-table__cell, .el-table th.el-table__cell) {
  padding: 10px 0;
}
</style>
