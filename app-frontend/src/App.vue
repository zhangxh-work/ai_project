<template>
  <div id="app">
    <GlobalHeader v-if="isLoggedIn" />
    <router-view />
  </div>
</template>

<script>
import GlobalHeader from "@/components/GlobalHeader";

export default {
  name: "App",
  components: {
    GlobalHeader,
  },
  computed: {
    isLoggedIn() {
      return this.$store.state.auth.isLoggedIn;
    },
  },
};
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
    "Helvetica Neue", Arial, "Noto Sans SC", sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #374151;
  background: #f6f8fa;
}

#app {
  min-height: 100vh;
}

/* 全局滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}

::-webkit-scrollbar-track {
  background: transparent;
}

/* Element UI 全局样式覆盖 */
.el-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06), 0 1px 2px rgba(0, 0, 0, 0.04);
  transition: box-shadow 0.2s;
}

.el-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.el-card__header {
  border-bottom: 1px solid #f0f2f5;
  padding: 16px 20px;
}

.el-card__body {
  padding: 20px;
}

.el-button--primary {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: none;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(99, 102, 241, 0.25);
  transition: all 0.2s;
}

.el-button--primary:hover {
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.35);
  transform: translateY(-1px);
}

.el-button--success {
  border-radius: 8px;
}

.el-button--danger {
  border-radius: 8px;
}

.el-button--small {
  border-radius: 6px;
  padding: 7px 12px;
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-table th.el-table__cell {
  background: #f9fafb;
  color: #6b7280;
  font-weight: 600;
  font-size: 13px;
}

.el-table td.el-table__cell {
  font-size: 14px;
}

.el-table--enable-row-hover .el-table__body tr:hover > td {
  background: #f9fafb;
}

.el-table::before {
  display: none;
}

.el-pagination {
  padding: 16px 0;
}

.el-pagination button {
  border-radius: 6px;
}

.el-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.el-dialog__header {
  border-bottom: 1px solid #f0f2f5;
  padding: 16px 20px;
}

.el-dialog__body {
  padding: 20px;
}

.el-dialog__footer {
  border-top: 1px solid #f0f2f5;
  padding: 12px 20px;
}

.el-input__inner {
  border-radius: 8px;
  border-color: #e5e7eb;
}

.el-input__inner:focus {
  border-color: #6366f1;
  box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.1);
}

.el-form-item__label {
  color: #374151;
  font-weight: 500;
}

.el-select .el-input__inner {
  border-radius: 8px;
}

.el-message-box {
  border-radius: 12px;
}

.el-tag {
  border-radius: 6px;
  border: none;
  font-weight: 500;
}
</style>
