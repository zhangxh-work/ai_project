<template>
  <div class="home-container">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ 'is-collapse': isCollapse }">
      <div class="sidebar-header">
        <div class="sidebar-logo">
          <i class="el-icon-s-platform"></i>
          <span v-show="!isCollapse">AI管理系统</span>
        </div>
      </div>
      <div class="sidebar-menu-wrapper">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          router
          :collapse="isCollapse"
          :collapse-transition="false"
        >
          <el-menu-item index="/">
            <i class="el-icon-s-home"></i>
            <span slot="title">首页</span>
          </el-menu-item>

          <template v-for="menu in sidebarMenus">
            <el-submenu
              v-if="menu.menuType === '0'"
              :index="menu.path || String(menu.id)"
              :key="menu.id"
            >
              <template slot="title">
                <i :class="menu.icon || 'el-icon-menu'"></i>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
              >
                <span slot="title">{{ child.menuName }}</span>
              </el-menu-item>
            </el-submenu>

            <el-menu-item
              v-else-if="menu.menuType === '1'"
              :index="menu.path"
              :key="'menu-' + menu.id"
            >
              <i :class="menu.icon || 'el-icon-menu'"></i>
              <span slot="title">{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-wrapper" :class="{ 'is-collapse': isCollapse }">
      <!-- 顶部导航栏 -->
      <div class="header">
        <div class="header-left">
          <div class="collapse-btn" @click="toggleSidebar">
            <i :class="isCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
          </div>
        </div>
      </div>

      <!-- 标签栏 -->
      <div class="tags-view">
        <div class="tags-scroll">
          <div class="tags-list">
            <div
              v-for="tag in visitedViews"
              :key="tag.path"
              class="tag-item"
              :class="{ 'is-active': isActive(tag) }"
              @click="handleTagClick(tag)"
            >
              <span>{{ tag.title }}</span>
              <i
                v-if="!isAffix(tag)"
                class="el-icon-close"
                @click.stop="closeTag(tag)"
              ></i>
            </div>
          </div>
        </div>
        <div class="tags-actions">
          <el-dropdown @command="handleTagsCommand">
            <span class="tags-btn">
              <i class="el-icon-more"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="closeAll">关闭所有</el-dropdown-item>
              <el-dropdown-item command="closeOthers"
                >关闭其他</el-dropdown-item
              >
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>

      <!-- 主内容 -->
      <div class="content">
        <router-view></router-view>
      </div>
    </div>
  </div>
</template>

<script>
import axios from "@/api/axios";

export default {
  name: "Home",
  data() {
    return {
      isCollapse: false,
      activeMenu: "/",
      visitedViews: [],
      affixTags: [],
      sidebarMenus: [],
    };
  },
  methods: {
    toggleSidebar() {
      this.isCollapse = !this.isCollapse;
    },
    handleMenuSelect(key) {
      this.activeMenu = key;
    },
    isActive(tag) {
      return tag.path === this.$route.path;
    },
    isAffix(tag) {
      return tag.meta && tag.meta.affix;
    },
    handleTagClick(tag) {
      this.$router.push(tag.path);
    },
    closeTag(tag) {
      const index = this.visitedViews.indexOf(tag);
      if (index !== -1) {
        this.visitedViews.splice(index, 1);
        if (this.isActive(tag)) {
          if (this.visitedViews.length > 0) {
            this.$router.push(
              this.visitedViews[this.visitedViews.length - 1].path,
            );
          } else {
            this.$router.push("/");
          }
        }
      }
    },
    handleTagsCommand(command) {
      if (command === "closeAll") {
        this.visitedViews = this.visitedViews.filter((tag) =>
          this.isAffix(tag),
        );
        if (this.visitedViews.length > 0) {
          this.$router.push(this.visitedViews[0].path);
        } else {
          this.$router.push("/");
        }
      } else if (command === "closeOthers") {
        this.visitedViews = this.visitedViews.filter(
          (tag) => this.isAffix(tag) || this.isActive(tag),
        );
      }
    },
    addVisitedView(route) {
      if (route.name) {
        const tag = {
          title: route.meta.title || route.name,
          path: route.path,
          meta: route.meta,
        };
        if (!this.visitedViews.some((v) => v.path === tag.path)) {
          this.visitedViews.push(tag);
        }
      }
    },
    async loadMenus() {
      try {
        const response = await axios.get("/menu/tree");
        if (response.data && response.data.code === 200) {
          this.sidebarMenus = response.data.data;
        } else {
          this.$message.error(response.data.message || "获取菜单列表失败");
        }
      } catch (error) {
        console.error("获取菜单列表失败:", error);
        this.$message.error("获取菜单列表失败");
      }
    },
  },
  created() {
    this.activeMenu = this.$route.path;
    this.addVisitedView(this.$route);
    this.loadMenus();
  },
  watch: {
    $route: {
      handler(to) {
        this.activeMenu = to.path;
        this.addVisitedView(to);
      },
      immediate: true,
    },
  },
};
</script>

<style scoped>
.home-container {
  display: flex;
  height: 100vh;
  background: #f6f8fa;
}

/* ========== 侧边栏 ========== */
.sidebar {
  width: 240px;
  height: 100vh;
  background: linear-gradient(180deg, #faf5ff 0%, #f3e8ff 50%, #ede9fe 100%);
  position: fixed;
  top: 0;
  left: 0;
  z-index: 1000;
  transition: width 0.3s cubic-bezier(0.2, 0, 0, 1);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 12px rgba(139, 92, 246, 0.08);
  border-right: 1px solid #e9d5ff;
}

.sidebar.is-collapse {
  width: 64px;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  border-bottom: 1px solid #e9d5ff;
  flex-shrink: 0;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #6b21a8;
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
}

.sidebar-logo i {
  font-size: 24px;
  color: #7c3aed;
  flex-shrink: 0;
}

.sidebar-menu-wrapper {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 12px 12px 0;
}

.sidebar-menu-wrapper::-webkit-scrollbar {
  width: 4px;
}

.sidebar-menu-wrapper::-webkit-scrollbar-thumb {
  background: rgba(139, 92, 246, 0.15);
  border-radius: 2px;
}

.sidebar-menu {
  border-right: none;
  background: transparent;
}

/* 覆盖 Element UI 菜单样式 */
.sidebar-menu .el-menu-item,
.sidebar-menu .el-submenu__title {
  height: 44px;
  line-height: 44px;
  margin: 3px 0;
  border-radius: 22px;
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  padding: 0 16px;
}

.sidebar-menu .el-menu-item:hover,
.sidebar-menu .el-submenu__title:hover {
  background: rgba(139, 92, 246, 0.08);
  color: #7c3aed;
}

.sidebar-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #a855f7 0%, #6366f1 50%, #06b6d4 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(139, 92, 246, 0.3);
  font-weight: 600;
}

.sidebar-menu .el-menu-item i,
.sidebar-menu .el-submenu__title i {
  font-size: 18px;
  color: inherit;
  margin-right: 10px;
}

/* 子菜单项 */
.sidebar-menu .el-submenu .el-menu-item {
  min-width: 0;
  height: 38px;
  line-height: 38px;
  margin: 2px 0;
  border-radius: 19px;
  font-size: 13px;
  padding-left: 44px !important;
  color: #545a64;
  font-weight: 400;
}

.sidebar-menu .el-submenu .el-menu-item:hover {
  background: rgba(139, 92, 246, 0.06);
  color: #7c3aed;
}

.sidebar-menu .el-submenu .el-menu-item.is-active {
  background: linear-gradient(135deg, #a855f7 0%, #6366f1 50%, #06b6d4 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(139, 92, 246, 0.25);
  font-weight: 500;
}

.sidebar-menu .el-submenu__icon-arrow {
  color: #a78bfa;
  font-size: 12px;
}

.sidebar-menu .el-submenu__title:hover .el-submenu__icon-arrow {
  color: #7c3aed;
}

.sidebar-menu .el-menu {
  background: transparent;
}

/* 展开的子菜单容器 */
.sidebar-menu .el-submenu .el-menu {
  padding: 0;
  background: transparent !important;
}

.sidebar-menu .el-submenu .el-menu--inline {
  background: transparent !important;
}

.sidebar-menu :deep(.el-menu.el-menu--inline) {
  background-color: transparent !important;
}

/* 子菜单弹出容器（popup）和下拉容器 */
.sidebar-menu :deep(.el-submenu__menu),
.sidebar-menu :deep(.el-menu--popup) {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  padding: 0 !important;
}

.sidebar-menu :deep(.el-menu--popup .el-menu-item) {
  background: transparent !important;
}

/* 子菜单整体包裹区域 */
.sidebar-menu :deep(.el-submenu) {
  background: transparent !important;
}

.sidebar-menu :deep(.el-submenu .el-submenu__title) {
  background: transparent !important;
}

/* ========== 主内容区 ========== */
.main-wrapper {
  flex: 1;
  margin-left: 240px;
  transition: margin-left 0.3s cubic-bezier(0.2, 0, 0, 1);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.main-wrapper.is-collapse {
  margin-left: 64px;
}

/* ========== 顶部导航栏 ========== */
.header {
  height: 64px;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  border-bottom: 1px solid #e8ecf0;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
  font-size: 20px;
  color: #6b7280;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.collapse-btn:hover {
  background: #f3f4f6;
  color: #374151;
}

/* ========== 标签栏 ========== */
.tags-view {
  display: flex;
  align-items: center;
  padding: 8px 24px;
  background: #fff;
  border-bottom: 1px solid #e8ecf0;
  gap: 8px;
}

.tags-scroll {
  flex: 1;
  overflow: hidden;
}

.tags-list {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  background: #f3f4f6;
  border: 1px solid transparent;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  font-size: 13px;
  color: #6b7280;
}

.tag-item:hover {
  background: #e5e7eb;
  color: #374151;
}

.tag-item.is-active {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 2px 6px rgba(99, 102, 241, 0.25);
}

.tag-item .el-icon-close {
  font-size: 12px;
  opacity: 0.6;
}

.tag-item .el-icon-close:hover {
  opacity: 1;
}

.tag-item.is-active .el-icon-close:hover {
  opacity: 1;
}

.tags-actions {
  flex-shrink: 0;
}

.tags-btn {
  cursor: pointer;
  font-size: 16px;
  color: #6b7280;
  padding: 6px;
  border-radius: 6px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
}

.tags-btn:hover {
  background: #f3f4f6;
  color: #374151;
}

/* ========== 主内容 ========== */
.content {
  flex: 1;
  padding: 24px;
  background: #f6f8fa;
  overflow-y: auto;
}

/* ========== 滚动条美化 ========== */
.content::-webkit-scrollbar {
  width: 6px;
}

.content::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

.content::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}
</style>

<style>
/* 全局样式：覆盖 Element UI 子菜单白色背景 */
.sidebar .el-menu,
.sidebar .el-menu--inline,
.sidebar .el-submenu .el-menu,
.sidebar .el-submenu .el-menu--inline,
.sidebar .el-submenu__menu,
.sidebar > .el-submenu,
.sidebar .el-submenu,
.sidebar .el-menu-item-group__title {
  background-color: transparent !important;
  border-color: transparent !important;
  box-shadow: none !important;
}
</style>
