<template>
  <div class="register-container">
    <div class="login-bg">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
      <div class="bg-shape bg-shape-3"></div>
    </div>
    <div class="register-card">
      <div class="register-header">
        <div class="register-logo">
          <i class="el-icon-user-solid"></i>
        </div>
        <h2>创建账号</h2>
        <p>填写以下信息完成注册</p>
      </div>
      <el-form
        :model="registerForm"
        :rules="registerRules"
        ref="registerForm"
        label-position="top"
      >
        <el-form-item label="账号" prop="account">
          <el-input
            v-model="registerForm.account"
            placeholder="请输入账号"
            prefix-icon="el-icon-user"
            size="large"
          ></el-input>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-s-custom"
            size="large"
          ></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱"
            prefix-icon="el-icon-message"
            size="large"
          ></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            type="password"
            v-model="registerForm.password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            size="large"
            @keyup.enter.native="handleRegister"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleRegister"
            :loading="loading"
            size="large"
            class="register-btn"
          >
            注 册
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-link">
        已经有账号？ <router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions } from "vuex";
import axios from "@/api/axios";

export default {
  name: "Register",
  data() {
    return {
      registerForm: {
        account: "",
        username: "",
        email: "",
        password: "",
      },
      registerRules: {
        account: [
          { required: true, message: "请输入账号", trigger: "blur" },
          {
            min: 3,
            max: 50,
            message: "账号长度必须在3到50个字符之间",
            trigger: "blur",
          },
          { validator: this.validateAccount, trigger: "blur" },
        ],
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
          { type: "email", message: "请输入有效的邮箱地址", trigger: "blur" },
        ],
        password: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 6, message: "密码长度至少为6个字符", trigger: "blur" },
        ],
      },
      loading: false,
    };
  },
  methods: {
    ...mapActions("auth", ["register"]),
    validateAccount(rule, value, callback) {
      if (!value) {
        callback();
        return;
      }
      if (value.length < 3 || value.length > 50) {
        callback(new Error("账号长度必须在3到50个字符之间"));
        return;
      }
      axios
        .get(`/user/exist/account?account=${encodeURIComponent(value)}`)
        .then((response) => {
          if (response.data && response.data.code === 200) {
            const exists = response.data.data;
            if (exists) {
              callback(new Error("账号已存在"));
            } else {
              callback();
            }
          } else {
            callback();
          }
        })
        .catch(() => {
          callback();
        });
    },
    handleRegister() {
      this.$refs.registerForm.validate(async (valid) => {
        if (valid) {
          this.loading = true;
          try {
            await this.register(this.registerForm);
            this.$message.success("注册成功");
            this.$router.push("/login");
          } catch (error) {
            let errorMessage = error.message;
            if (error.response && error.response.data) {
              if (
                typeof error.response.data === "object" &&
                error.response.data.message
              ) {
                errorMessage = error.response.data.message;
              } else if (typeof error.response.data === "string") {
                errorMessage = error.response.data;
              }
            }
            this.$message.error("注册失败: " + errorMessage);
          } finally {
            this.loading = false;
          }
        }
      });
    },
  },
};
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1f36 0%, #2d1b69 100%);
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
}

.bg-shape-1 {
  width: 600px;
  height: 600px;
  background: #6366f1;
  top: -200px;
  right: -100px;
}

.bg-shape-2 {
  width: 400px;
  height: 400px;
  background: #8b5cf6;
  bottom: -100px;
  left: -100px;
}

.bg-shape-3 {
  width: 300px;
  height: 300px;
  background: #06b6d4;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.register-card {
  width: 460px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  animation: slideUp 0.5s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.register-header {
  text-align: center;
  margin-bottom: 28px;
}

.register-logo {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.3);
}

.register-logo i {
  font-size: 32px;
  color: #fff;
}

.register-header h2 {
  font-size: 24px;
  color: #1a1f36;
  margin-bottom: 8px;
  font-weight: 600;
}

.register-header p {
  color: #6b7280;
  font-size: 14px;
}

.register-card .el-form-item__label {
  font-weight: 500;
  color: #374151;
  font-size: 14px;
  padding-bottom: 4px;
}

.register-card .el-input__inner {
  height: 48px;
  border-radius: 10px;
  border-color: #e5e7eb;
  font-size: 14px;
  padding-left: 40px;
}

.register-card .el-input__inner:focus {
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.register-card .el-input__prefix {
  left: 12px;
  color: #9ca3af;
  font-size: 18px;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: 10px;
}

.login-link {
  text-align: center;
  margin-top: 16px;
  color: #6b7280;
  font-size: 14px;
}

.login-link a {
  color: #6366f1;
  text-decoration: none;
  font-weight: 500;
}

.login-link a:hover {
  text-decoration: underline;
}
</style>
