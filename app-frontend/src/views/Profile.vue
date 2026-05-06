<template>
  <div class="profile-container">
    <div class="profile-header">
      <div class="header-banner"></div>
      <div class="header-content">
        <div class="avatar-wrapper">
          <div class="avatar">
            <img
              src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"
              alt="用户头像"
            />
            <div class="avatar-overlay">
              <i class="el-icon-camera"></i>
            </div>
          </div>
          <el-button type="primary" size="small" class="avatar-btn">
            <i class="el-icon-upload"></i>
            更换头像
          </el-button>
        </div>
        <div class="user-info">
          <h2 class="username">
            {{ user.username || "管理员" }}
            <el-tag type="primary" size="small" effect="dark">
              {{
                user.roles && user.roles.length > 0
                  ? user.roles[0].name
                  : "普通用户"
              }}
            </el-tag>
          </h2>
          <p class="email">
            <i class="el-icon-message"></i>
            {{ user.email || "未设置邮箱" }}
          </p>
          <div class="action-buttons">
            <el-button type="text" @click="handleEditInfo">
              <i class="el-icon-edit"></i>
              编辑资料
            </el-button>
            <el-button type="text" @click="handleEditPassword">
              <i class="el-icon-lock"></i>
              修改密码
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="500px"
      :close-on-click-modal="false"
    >
      <div v-if="editInfoDialog">
        <el-form
          ref="editInfoForm"
          :model="editInfoForm"
          :rules="editInfoRules"
          label-width="100px"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="editInfoForm.username"></el-input>
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="editInfoForm.email"></el-input>
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="editInfoForm.phone"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <div v-else>
        <el-form
          ref="editPasswordForm"
          :model="editPasswordForm"
          :rules="editPasswordRules"
          label-width="120px"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input
              v-model="editPasswordForm.oldPassword"
              type="password"
              placeholder="请输入原密码"
            ></el-input>
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="editPasswordForm.newPassword"
              type="password"
              placeholder="请输入新密码"
            ></el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="editPasswordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
            ></el-input>
          </el-form-item>
        </el-form>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading"
          >提交</el-button
        >
      </div>
    </el-dialog>

    <div class="profile-content">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <i class="el-icon-user"></i>
            <span>基本信息</span>
          </div>
        </template>

        <div class="info-list">
          <div class="info-item">
            <div class="info-label">
              <i class="el-icon-user"></i>
              <span>用户名</span>
            </div>
            <div class="info-value">{{ user.username || "管理员" }}</div>
          </div>

          <div class="info-item">
            <div class="info-label">
              <i class="el-icon-message"></i>
              <span>邮箱</span>
            </div>
            <div class="info-value">{{ user.email || "未设置邮箱" }}</div>
          </div>

          <div class="info-item">
            <div class="info-label">
              <i class="el-icon-phone"></i>
              <span>手机号</span>
            </div>
            <div class="info-value">{{ user.phone || "未设置手机号" }}</div>
          </div>

          <div class="info-item">
            <div class="info-label">
              <i class="el-icon-coordinate"></i>
              <span>部门</span>
            </div>
            <div class="info-value">{{ user.department || "未分配部门" }}</div>
          </div>

          <div class="info-item">
            <div class="info-label">
              <i class="el-icon-certificate"></i>
              <span>角色</span>
            </div>
            <div class="info-value">
              <el-tag v-if="user.roles && user.roles.length > 0" size="small">
                {{ user.roles[0].name }}
              </el-tag>
              <el-tag v-else size="small" type="info">普通用户</el-tag>
            </div>
          </div>

          <div class="info-item">
            <div class="info-label">
              <i class="el-icon-circle-check"></i>
              <span>状态</span>
            </div>
            <div class="info-value">
              <el-tag :type="user.enabled ? 'success' : 'danger'" size="small">
                {{ user.enabled ? "正常" : "禁用" }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <template #header>
          <div class="card-header">
            <i class="el-icon-data-analysis"></i>
            <span>统计信息</span>
          </div>
        </template>

        <div class="stats-grid">
          <div class="stat-item">
            <div
              class="stat-icon"
              style="
                background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
              "
            >
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">0</span>
              <span class="stat-label">待办事项</span>
            </div>
          </div>

          <div class="stat-item">
            <div
              class="stat-icon"
              style="
                background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);
              "
            >
              <i class="el-icon-bell"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">0</span>
              <span class="stat-label">系统通知</span>
            </div>
          </div>

          <div class="stat-item">
            <div
              class="stat-icon"
              style="
                background: linear-gradient(135deg, #06b6d4 0%, #10b981 100%);
              "
            >
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">0</span>
              <span class="stat-label">我的文档</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { mapState } from "vuex";
import axios from "@/api/axios";

export default {
  name: "Profile",
  data() {
    return {
      editInfoDialog: false,
      editPasswordDialog: false,
      submitLoading: false,
      editInfoForm: {
        username: "",
        email: "",
        phone: "",
      },
      editInfoRules: {
        username: [
          { required: true, message: "请输入用户名", trigger: "blur" },
          {
            min: 3,
            max: 50,
            message: "用户名长度必须在3到50个字符之间",
            trigger: "blur",
          },
        ],
        email: [
          { required: true, message: "请输入邮箱", trigger: "blur" },
          { type: "email", message: "邮箱格式不正确", trigger: "blur" },
        ],
        phone: [
          {
            pattern: "^1[3-9]\\d{9}$",
            message: "手机号格式不正确",
            trigger: "blur",
          },
        ],
      },
      editPasswordForm: {
        oldPassword: "",
        newPassword: "",
        confirmPassword: "",
      },
      editPasswordRules: {
        oldPassword: [
          { required: true, message: "请输入原密码", trigger: "blur" },
          {
            min: 6,
            max: 20,
            message: "密码长度必须在6到20个字符之间",
            trigger: "blur",
          },
        ],
        newPassword: [
          { required: true, message: "请输入新密码", trigger: "blur" },
          {
            min: 6,
            max: 20,
            message: "密码长度必须在6到20个字符之间",
            trigger: "blur",
          },
        ],
        confirmPassword: [
          { required: true, message: "请再次输入新密码", trigger: "blur" },
          { validator: this.validateConfirmPassword, trigger: "blur" },
        ],
      },
    };
  },
  computed: {
    ...mapState("auth", {
      user: (state) => state.user,
    }),
    dialogTitle() {
      return this.editInfoDialog ? "编辑资料" : "修改密码";
    },
    dialogVisible() {
      return this.editInfoDialog || this.editPasswordDialog;
    },
  },
  methods: {
    handleEditInfo() {
      this.editInfoForm = {
        username: this.user.username || "",
        email: this.user.email || "",
        phone: this.user.phone || "",
      };
      this.editInfoDialog = true;
    },
    handleEditPassword() {
      this.editPasswordForm = {
        oldPassword: "",
        newPassword: "",
        confirmPassword: "",
      };
      this.editPasswordDialog = true;
    },
    validateConfirmPassword(rule, value, callback) {
      if (value !== this.editPasswordForm.newPassword) {
        callback(new Error("两次输入的密码不一致"));
      } else {
        callback();
      }
    },
    closeDialog() {
      this.editInfoDialog = false;
      this.editPasswordDialog = false;
    },
    submitForm() {
      if (this.editInfoDialog) {
        this.submitEditInfo();
      } else if (this.editPasswordDialog) {
        this.submitEditPassword();
      }
    },
    submitEditInfo() {
      this.$refs.editInfoForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true;
          axios
            .put("/user/profile", this.editInfoForm)
            .then((response) => {
              this.submitLoading = false;
              if (response.data && response.data.code === 200) {
                this.editInfoDialog = false;
                this.$message.success("资料更新成功");
                this.$store.dispatch("auth/checkAuth");
              } else {
                this.$message.error(
                  (response.data && response.data.message) || "资料更新失败"
                );
              }
            })
            .catch((error) => {
              this.submitLoading = false;
              this.$message.error(
                (error.response &&
                  error.response.data &&
                  error.response.data.message) ||
                  "资料更新失败"
              );
            });
        }
      });
    },
    submitEditPassword() {
      this.$refs.editPasswordForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true;
          axios
            .put("/user/changePassword", {
              oldPassword: this.editPasswordForm.oldPassword,
              newPassword: this.editPasswordForm.newPassword,
            })
            .then((response) => {
              this.submitLoading = false;
              if (response.data && response.data.code === 200) {
                this.editPasswordDialog = false;
                this.$message.success("密码修改成功");
              } else {
                this.$message.error(
                  (response.data && response.data.message) || "密码修改失败"
                );
              }
            })
            .catch((error) => {
              this.submitLoading = false;
              this.$message.error(
                (error.response &&
                  error.response.data &&
                  error.response.data.message) ||
                  "密码修改失败"
              );
            });
        }
      });
    },
  },
};
</script>

<style scoped>
.profile-container {
  min-height: calc(100vh - 170px);
  background: transparent;
  padding: 0;
}

.profile-header {
  position: relative;
  margin-bottom: 24px;
  border-radius: 16px;
  overflow: hidden;
}

.header-banner {
  height: 200px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  position: relative;
}

.header-banner::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.08'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}

.header-content {
  position: relative;
  padding: 0 40px 20px;
  margin-top: -180px;
  display: flex;
  align-items: flex-end;
  gap: 30px;
  min-height: 120px;
}

.avatar-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.avatar {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  border: 5px solid #fff;
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.3);
  background: #fff;
  cursor: pointer;
  transition: transform 0.3s;
}

.avatar:hover {
  transform: scale(1.05);
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: #fff;
  font-size: 20px;
}

.avatar:hover .avatar-overlay {
  opacity: 1;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-btn {
  font-size: 12px;
}

.user-info {
  flex: 1;
  margin-bottom: 10px;
}

.username {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 26px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 8px 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.email {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin: 0 0 12px 0;
}

.avatar-overlay i,
.email i,
.action-buttons i {
  font-size: 16px;
}

.action-buttons {
  display: flex;
  gap: 16px;
}

.action-buttons .el-button {
  color: rgba(255, 255, 255, 0.95);
  font-size: 14px;
}

.action-buttons .el-button:hover {
  color: #fff;
}

.profile-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  max-width: 1200px;
}

.info-card,
.stats-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.card-header i {
  color: #6366f1;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: #f9fafb;
  border-radius: 10px;
  transition: all 0.2s;
}

.info-item:hover {
  background: #f3f4f6;
  transform: translateX(4px);
}

.info-label {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #6b7280;
  font-size: 14px;
}

.info-label i {
  color: #9ca3af;
  font-size: 16px;
}

.info-value {
  font-size: 14px;
  color: #374151;
  font-weight: 500;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px;
  background: #f9fafb;
  border-radius: 12px;
  transition: all 0.2s;
}

.stat-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  background: #fff;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon i {
  font-size: 22px;
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #374151;
}

.stat-label {
  font-size: 12px;
  color: #9ca3af;
}

@media (max-width: 768px) {
  .profile-content {
    grid-template-columns: 1fr;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .header-banner {
    height: 100px;
  }

  .header-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
    margin-top: -50px;
    padding: 0 20px;
  }

  .user-info {
    width: 100%;
  }

  .username {
    justify-content: center;
    font-size: 20px;
  }

  .action-buttons {
    justify-content: center;
  }
}
</style>
