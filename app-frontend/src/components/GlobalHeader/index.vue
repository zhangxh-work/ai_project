<template>
  <div class="global-header">
    <div class="header-right">
      <div class="header-item" @click="openSwagger" title="接口文档">
        <i class="el-icon-document"></i>
      </div>
      <div class="header-item">
        <i class="el-icon-bell"></i>
      </div>
      <el-dropdown class="user-dropdown" @command="handleCommand">
        <div class="user-info">
          <img
            src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"
            alt="用户头像"
            class="user-avatar"
          />
          <span class="username">{{ user ? user.username : "管理员" }}</span>
          <i class="el-icon-arrow-down"></i>
        </div>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="profile">
            <i class="el-icon-user"></i> 个人中心
          </el-dropdown-item>
          <el-dropdown-item divided command="logout">
            <i class="el-icon-switch-button"></i> 退出登录
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from "vuex";

export default {
  name: "GlobalHeader",
  computed: {
    ...mapState("auth", {
      user: (state) => state.user,
    }),
  },
  methods: {
    ...mapActions("auth", ["logout"]),
    openSwagger() {
      const token = localStorage.getItem("token");
      const knife4jUrl = "http://localhost:8090/doc.html";
      if (token) {
        window.open(`${knife4jUrl}?token=${encodeURIComponent(token)}`, "_blank");
      } else {
        window.open(knife4jUrl, "_blank");
      }
    },
    handleCommand(command) {
      if (command === "profile") {
        this.$router.push("/profile");
      } else if (command === "logout") {
        this.$nextTick(async () => {
          await this.logout();
          this.$router.push("/login").catch((err) => {
            if (err.name !== "NavigationDuplicated") {
              console.error("Logout redirect error:", err);
            }
          });
        });
      }
    },
  },
};
</script>

<style scoped>
.global-header {
  position: fixed;
  top: 0;
  right: 0;
  height: 64px;
  z-index: 1001;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 24px;
  pointer-events: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
  pointer-events: auto;
}

.header-item {
  cursor: pointer;
  font-size: 20px;
  color: #6b7280;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.2s;
  position: relative;
}

.header-item:hover {
  background: #f3f4f6;
  color: #374151;
}

.header-item::after {
  content: "";
  position: absolute;
  top: 6px;
  right: 6px;
  width: 8px;
  height: 8px;
  background: #ef4444;
  border-radius: 50%;
  border: 2px solid #fff;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.2s;
}

.user-info:hover {
  background: #f3f4f6;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 2px solid #e8ecf0;
}

.username {
  font-size: 14px;
  color: #374151;
  font-weight: 500;
}
</style>
