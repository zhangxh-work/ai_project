<template>
  <div class="user-management">
    <el-card>
      <template slot="header">
        <div class="card-header">
          <span>用户管理</span>
          <div class="header-actions">
            <el-button
              type="primary"
              @click="handleAdd"
              v-if="hasPermission('system:user:add')"
            >
              <i class="el-icon-plus"></i> 新增
            </el-button>
            <el-button
              type="warning"
              @click="handleBatchDelete"
              v-if="hasPermission('system:user:delete')"
            >
              <i class="el-icon-delete"></i> 批量删除
            </el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="账号">
          <el-input
            v-model="searchForm.account"
            placeholder="请输入账号"
          ></el-input>
        </el-form-item>
        <el-form-item label="用户名称">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名称"
          ></el-input>
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input
            v-model="searchForm.phone"
            placeholder="请输入手机号码"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="用户状态">
            <el-option label="全部" value=""></el-option>
            <el-option label="启用" value="1"></el-option>
            <el-option label="禁用" value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="searchForm.createTime"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        :data="users"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column
          prop="id"
          label="用户编号"
          width="100"
        ></el-table-column>
        <el-table-column prop="account" label="账号"></el-table-column>
        <el-table-column prop="username" label="用户名称"></el-table-column>
        <el-table-column prop="nickName" label="用户昵称"></el-table-column>
        <el-table-column
          prop="department.deptName"
          label="部门"
        ></el-table-column>
        <el-table-column prop="phone" label="手机号码"></el-table-column>
        <el-table-column prop="enabled" label="状态" width="100">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.enabled"
              @change="handleStatusChange(scope.row)"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="small"
              @click="handleEdit(scope.row)"
              v-if="hasPermission('system:user:edit')"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(scope.row)"
              v-if="hasPermission('system:user:delete')"
            >
              删除
            </el-button>
            <el-button
              size="small"
              @click="handleResetPassword(scope.row)"
              v-if="hasPermission('system:user:resetPwd')"
            >
              重置密码
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </el-card>

    <!-- 新增/编辑用户对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form">
        <el-form-item label="账号" prop="account">
          <el-input v-model="form.account" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
          ></el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickName">
          <el-input v-model="form.nickName" placeholder="请输入昵称"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话"></el-input>
        </el-form-item>
        <el-form-item label="部门" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择部门">
            <el-option
              v-for="dept in departments"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色">
            <el-option
              v-for="role in roles"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input
            type="password"
            v-model="form.password"
            placeholder="请输入密码"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.enabled"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog
      title="重置密码"
      :visible.sync="resetPasswordVisible"
      width="400px"
    >
      <el-form
        :model="resetPasswordForm"
        :rules="resetPasswordRules"
        ref="resetPasswordForm"
      >
        <el-form-item label="新密码" prop="password">
          <el-input
            type="password"
            v-model="resetPasswordForm.password"
            placeholder="请输入新密码"
          ></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            type="password"
            v-model="resetPasswordForm.confirmPassword"
            placeholder="请确认新密码"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="resetPasswordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleResetPasswordSubmit"
          >确定</el-button
        >
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from "@/api/axios";

export default {
  name: "UserManagement",
  data() {
    return {
      users: [],
      departments: [],
      roles: [],
      searchForm: {
        account: "",
        username: "",
        phone: "",
        status: "",
        createTime: [],
      },
      form: {
        id: "",
        account: "",
        username: "",
        nickName: "",
        email: "",
        phone: "",
        deptId: "",
        roleIds: [],
        password: "",
        enabled: true,
      },
      resetPasswordForm: {
        password: "",
        confirmPassword: "",
      },
      rules: {
        account: [
          { required: true, message: "请输入账号", trigger: "blur" },
          {
            min: 3,
            max: 20,
            message: "账号长度在 3 到 20 个字符",
            trigger: "blur",
          },
        ],
        username: [
          { required: true, message: "请输入用户名", trigger: "blur" },
        ],
        nickName: [{ required: true, message: "请输入昵称", trigger: "blur" }],
        email: [
          { required: true, message: "请输入邮箱", trigger: "blur" },
          { type: "email", message: "请输入正确的邮箱格式", trigger: "blur" },
        ],
        deptId: [{ required: true, message: "请选择部门", trigger: "change" }],
        roleIds: [{ required: true, message: "请选择角色", trigger: "change" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }],
      },
      resetPasswordRules: {
        password: [
          { required: true, message: "请输入新密码", trigger: "blur" },
        ],
        confirmPassword: [
          { required: true, message: "请确认新密码", trigger: "blur" },
          { validator: this.validateConfirmPassword, trigger: "blur" },
        ],
      },
      dialogVisible: false,
      resetPasswordVisible: false,
      dialogTitle: "",
      currentPage: 1,
      pageSize: 10,
      total: 0,
      currentUserId: "",
      selectedRows: [],
    };
  },
  mounted() {
    this.loadUsers();
    this.loadDepartments();
    this.loadRoles();
  },
  methods: {
    async loadUsers() {
      try {
        const params = {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          account: this.searchForm.account,
          username: this.searchForm.username,
          phone: this.searchForm.phone,
          enabled: this.searchForm.status || undefined,
        };
        const response = await axios.get("/user/list", { params });
        if (response.data && response.data.code === 200) {
          this.users = response.data.data.rows || [];
          this.total = response.data.data.total || 0;
        } else {
          this.$message.error(response.data.message || "获取用户列表失败");
        }
      } catch (error) {
        console.error("获取用户列表失败:", error);
        this.$message.error("获取用户列表失败");
      }
    },
    async loadDepartments() {
      try {
        const response = await axios.get("/department/list");
        if (response.data && response.data.code === 200) {
          this.departments = response.data.data;
        } else {
          this.$message.error(response.data.message || "获取部门列表失败");
        }
      } catch (error) {
        console.error("获取部门列表失败:", error);
        this.$message.error("获取部门列表失败");
      }
    },
    async loadRoles() {
      try {
        const response = await axios.get("/role/list");
        if (response.data && response.data.code === 200) {
          this.roles = response.data.data;
        } else {
          this.$message.error(response.data.message || "获取角色列表失败");
        }
      } catch (error) {
        console.error("获取角色列表失败:", error);
        this.$message.error("获取角色列表失败");
      }
    },
    handleSearch() {
      this.loadUsers();
    },
    resetForm() {
      this.searchForm = {
        account: "",
        username: "",
        phone: "",
        status: "",
        createTime: [],
      };
    },
    handleSelectionChange(selection) {
      this.selectedRows = selection;
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.loadUsers();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.loadUsers();
    },
    handleAdd() {
      this.form = {
        id: "",
        account: "",
        username: "",
        nickName: "",
        email: "",
        phone: "",
        deptId: "",
        roleIds: [],
        password: "",
        enabled: true,
      };
      this.dialogTitle = "新增用户";
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogTitle = "编辑用户";
      this.dialogVisible = true;
    },
    async handleDelete(row) {
      this.$confirm("确定要删除这个用户吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(async () => {
          try {
            const response = await axios.delete(`/user/delete/${row.id}`);
            if (response.data && response.data.code === 200) {
              this.$message.success("删除成功");
              this.loadUsers();
            } else {
              this.$message.error(response.data.message || "删除失败");
            }
          } catch (error) {
            console.error("删除失败:", error);
            this.$message.error("删除失败");
          }
        })
        .catch(() => {
          this.$message.info("已取消删除");
        });
    },
    async handleBatchDelete() {
      if (this.selectedRows.length === 0) {
        this.$message.warning("请选择要删除的用户");
        return;
      }
      this.$confirm(
        `确定要删除选中的 ${this.selectedRows.length} 个用户吗？`,
        "提示",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        },
      )
        .then(async () => {
          try {
            const deletePromises = this.selectedRows.map((row) =>
              axios.delete(`/user/delete/${row.id}`),
            );
            await Promise.all(deletePromises);
            this.$message.success("删除成功");
            this.loadUsers();
            this.selectedRows = [];
          } catch (error) {
            console.error("删除失败:", error);
            this.$message.error("删除失败");
          }
        })
        .catch(() => {
          this.$message.info("已取消删除");
        });
    },
    handleResetPassword(row) {
      this.currentUserId = row.id;
      this.resetPasswordForm = {
        password: "",
        confirmPassword: "",
      };
      this.resetPasswordVisible = true;
    },
    async handleStatusChange(row) {
      try {
        const response = await axios.put("/user/edit", {
          id: row.id,
          enabled: row.enabled,
        });
        if (response.data && response.data.code === 200) {
          this.$message.success("状态已更新");
        } else {
          this.$message.error(response.data.message || "状态更新失败");
          row.enabled = !row.enabled;
        }
      } catch (error) {
        console.error("状态更新失败:", error);
        this.$message.error("状态更新失败");
        row.enabled = !row.enabled;
      }
    },
    async handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            let response;
            if (this.form.id) {
              response = await axios.put("/user/edit", this.form);
            } else {
              response = await axios.post("/user/add", this.form);
            }
            if (response.data && response.data.code === 200) {
              this.$message.success(this.form.id ? "编辑成功" : "新增成功");
              this.dialogVisible = false;
              this.loadUsers();
            } else {
              this.$message.error(response.data.message || "操作失败");
            }
          } catch (error) {
            console.error("操作失败:", error);
            this.$message.error("操作失败");
          }
        }
      });
    },
    async handleResetPasswordSubmit() {
      this.$refs.resetPasswordForm.validate(async (valid) => {
        if (valid) {
          try {
            const response = await axios.post("/user/changePassword", {
              id: this.currentUserId,
              oldPassword: "123456",
              newPassword: this.resetPasswordForm.password,
            });
            if (response.data && response.data.code === 200) {
              this.$message.success("密码重置成功");
              this.resetPasswordVisible = false;
            } else {
              this.$message.error(response.data.message || "密码重置失败");
            }
          } catch (error) {
            console.error("密码重置失败:", error);
            this.$message.error("密码重置失败");
          }
        }
      });
    },
    validateConfirmPassword(rule, value, callback) {
      if (value !== this.resetPasswordForm.password) {
        callback(new Error("两次输入密码不一致"));
      } else {
        callback();
      }
    },
    hasPermission(permission) {
      const user = JSON.parse(localStorage.getItem("user") || "{}");
      return user.authorities && user.authorities.includes(permission);
    },
  },
};
</script>

<style scoped>
.user-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
