import Vue from "vue";
import VueRouter from "vue-router";
import store from "../store";

Vue.use(VueRouter);

const routes = [
  {
    path: "/",
    name: "Home",
    component: () => import("../views/Home.vue"),
    meta: { requiresAuth: true, title: "首页", affix: true },
    children: [
      {
        path: "profile",
        name: "Profile",
        component: () => import("../views/Profile.vue"),
        meta: { requiresAuth: true, title: "个人中心" },
      },
    ],
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
    meta: { requiresAuth: false },
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("../views/Register.vue"),
    meta: { requiresAuth: false },
  },
  // 系统管理模块
  {
    path: "/system",
    name: "System",
    component: () => import("../views/Home.vue"),
    meta: { requiresAuth: true },
    children: [
      {
        path: "user",
        name: "UserManagement",
        component: () => import("../views/system/user/index.vue"),
        meta: { requiresAuth: true, title: "用户管理" },
      },
      {
        path: "department",
        name: "DepartmentManagement",
        component: () => import("../views/system/department/index.vue"),
        meta: { requiresAuth: true, title: "部门管理" },
      },
      {
        path: "role",
        name: "RoleManagement",
        component: () => import("../views/system/role/index.vue"),
        meta: { requiresAuth: true, title: "角色管理" },
      },
      {
        path: "menu",
        name: "MenuManagement",
        component: () => import("../views/system/menu/index.vue"),
        meta: { requiresAuth: true, title: "菜单管理" },
      },
    ],
  },
  // 日志管理模块
  {
    path: "/log",
    name: "Log",
    component: () => import("../views/Home.vue"),
    meta: { requiresAuth: true },
    children: [
      {
        path: "syslog",
        name: "LogManagement",
        component: () => import("../views/log/index.vue"),
        meta: { requiresAuth: true, title: "系统日志" },
      },
    ],
  },
];

const router = new VueRouter({
  mode: "history",
  base: process.env.BASE_URL,
  routes,
});

// Route guard
router.beforeEach(async (to, from, next) => {
  const requiresAuth = to.matched.some((record) => record.meta.requiresAuth);

  // 如果需要认证，先检查认证状态
  if (requiresAuth) {
    // 如果 token 存在但 isLoggedIn 为 false，先执行认证检查
    if (localStorage.getItem('token') && !store.state.auth.isLoggedIn) {
      try {
        await store.dispatch('auth/checkAuth');
      } catch (error) {
        console.error('认证检查失败:', error);
      }
    }

    const isLoggedIn = store.state.auth.isLoggedIn;
    if (!isLoggedIn) {
      // 跳转到登录页，并传递 redirect 参数
      next({
        path: "/login",
        query: { redirect: to.fullPath },
      });
    } else {
      next();
    }
  } else if (
      !requiresAuth &&
      store.state.auth.isLoggedIn &&
      (to.path === "/login" || to.path === "/register")
  ) {
    // 已登录用户访问登录/注册页，重定向到首页
    next("/");
  } else {
    next();
  }
});

// 处理重定向错误
const originalPush = router.push;
router.push = function push(location) {
  return originalPush.call(this, location).catch((err) => {
    if (err.name !== "NavigationDuplicated") {
      throw err;
    }
  });
};

export default router;
