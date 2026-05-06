<template>
  <div class="role-management">
    <el-card>
      <template slot="header">
        <div class="card-header">
          <span>角色管理</span>
          <el-button
            type="primary"
            @click="handleAdd"
            v-if="hasPermission('system:role:add')"
          >
            <i class="el-icon-plus"></i> 新增
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="角色名称">
          <el-input
            v-model="searchForm.roleName"
            placeholder="请输入角色名称"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value=""></el-option>
            <el-option label="正常" value="0"></el-option>
            <el-option label="停用" value="1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="roles" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="roleName" label="角色名称"></el-table-column>
        <el-table-column prop="roleKey" label="角色标识"></el-table-column>
        <el-table-column
          prop="roleSort"
          label="排序"
          width="80"
        ></el-table-column>
        <el-table-column prop="dataScope" label="数据范围" width="150">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.dataScope === '1'">全部数据权限</el-tag>
            <el-tag type="success" v-else-if="scope.row.dataScope === '2'"
              >本部门及以下数据权限</el-tag
            >
            <el-tag type="warning" v-else-if="scope.row.dataScope === '3'"
              >本部门数据权限</el-tag
            >
            <el-tag type="danger" v-else-if="scope.row.dataScope === '4'"
              >仅本人数据权限</el-tag
            >
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === '0'">正常</el-tag>
            <el-tag type="danger" v-else-if="scope.row.status === '1'"
              >停用</el-tag
            >
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="250">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="small"
              @click="handleEdit(scope.row)"
              v-if="hasPermission('system:role:edit')"
            >
              编辑
            </el-button>
            <el-button
              type="success"
              size="small"
              @click="handlePermissions(scope.row)"
              v-if="hasPermission('system:role:edit')"
            >
              权限设置
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(scope.row)"
              v-if="hasPermission('system:role:delete')"
            >
              删除
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="handleAssignUsers(scope.row)"
              v-if="hasPermission('system:role:edit')"
            >
              分配用户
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

    <!-- 新增/编辑角色对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="form">
        <el-form-item label="角色名称" prop="roleName">
          <el-input
            v-model="form.roleName"
            placeholder="请输入角色名称"
          ></el-input>
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input
            v-model="form.roleKey"
            placeholder="请输入角色标识"
          ></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="roleSort">
          <el-input-number
            v-model="form.roleSort"
            :min="0"
            placeholder="请输入排序"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="数据范围" prop="dataScope">
          <el-select v-model="form.dataScope" placeholder="请选择数据范围">
            <el-option label="全部数据权限" value="1"></el-option>
            <el-option label="本部门及以下数据权限" value="2"></el-option>
            <el-option label="本部门数据权限" value="3"></el-option>
            <el-option label="仅本人数据权限" value="4"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <!-- 权限设置对话框 -->
    <el-dialog title="权限设置" :visible.sync="permissionVisible" width="600px">
      <el-tree
        ref="permissionTree"
        :data="menuTree"
        show-checkbox
        node-key="id"
        :props="{
          label: 'menuName',
        }"
        :default-expanded-keys="expandedKeys"
        :default-checked-keys="checkedKeys"
        @check-change="handleCheckChange"
      >
        <template slot-scope="{ node }">
          <span class="custom-tree-node">{{ node.label }}</span>
        </template>
      </el-tree>
      <div slot="footer" class="dialog-footer">
        <el-button @click="permissionVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePermissionSubmit"
          >确定</el-button
        >
      </div>
    </el-dialog>

    <!-- 分配用户对话框 -->
    <el-dialog title="分配用户" :visible.sync="assignUserVisible" width="800px">
      <div class="assign-user-header">
        <el-button type="primary" size="small" @click="handleOpenAddUser">
          <i class="el-icon-plus"></i> 添加用户
        </el-button>
      </div>
      <el-table :data="roleUsers" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名"></el-table-column>
        <el-table-column prop="account" label="账号"></el-table-column>
        <el-table-column prop="email" label="邮箱"></el-table-column>
        <el-table-column prop="enabled" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.enabled">启用</el-tag>
            <el-tag type="danger" v-else-if="!scope.row.enabled">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template slot-scope="scope">
            <el-button
              type="danger"
              size="small"
              @click="handleRemoveUser(scope.row)"
            >
              移除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          @size-change="handleRoleUserSizeChange"
          @current-change="handleRoleUserCurrentChange"
          :current-page="roleUserPageNum"
          :page-sizes="[10, 20, 50]"
          :page-size="roleUserPageSize"
          layout="total, sizes, prev, pager, next"
          :total="roleUserTotal"
        >
        </el-pagination>
      </div>
    </el-dialog>

    <!-- 添加用户对话框 -->
    <el-dialog title="添加用户" :visible.sync="addUserVisible" width="600px">
      <div class="search-form">
        <el-form :inline="true" :model="userSearchForm" class="mb-4">
          <el-form-item label="用户名">
            <el-input
              v-model="userSearchForm.username"
              placeholder="请输入用户名"
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item label="账号">
            <el-input
              v-model="userSearchForm.account"
              placeholder="请输入账号"
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadAvailableUsers"
              >搜索</el-button
            >
            <el-button @click="resetUserSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <el-table
        ref="addUserTable"
        :data="availableUsers"
        style="width: 100%"
        @selection-change="handleAddUserSelectionChange"
      >
        <el-table-column type="selection" width="50"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名"></el-table-column>
        <el-table-column prop="account" label="账号"></el-table-column>
        <el-table-column prop="email" label="邮箱"></el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          @size-change="handleAvailableUserSizeChange"
          @current-change="handleAvailableUserCurrentChange"
          :current-page="availableUserPageNum"
          :page-sizes="[10, 20, 50]"
          :page-size="availableUserPageSize"
          layout="total, sizes, prev, pager, next"
          :total="availableUserTotal"
        >
        </el-pagination>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addUserVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddUserSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from "@/api/axios";

export default {
  name: "RoleManagement",
  data() {
    return {
      roles: [],
      menuTree: [],
      searchForm: {
        roleName: "",
        status: "",
      },
      form: {
        id: "",
        roleName: "",
        roleKey: "",
        roleSort: 0,
        dataScope: "1",
        status: "0",
      },
      rules: {
        roleName: [
          { required: true, message: "请输入角色名称", trigger: "blur" },
        ],
        roleKey: [
          { required: true, message: "请输入角色标识", trigger: "blur" },
        ],
        roleSort: [{ required: true, message: "请输入排序", trigger: "blur" }],
        dataScope: [
          { required: true, message: "请选择数据范围", trigger: "change" },
        ],
      },
      dialogVisible: false,
      permissionVisible: false,
      assignUserVisible: false,
      addUserVisible: false,
      dialogTitle: "",
      currentPage: 1,
      pageSize: 10,
      total: 0,
      currentRoleId: "",
      expandedKeys: [],
      checkedKeys: [],
      // 角色用户列表
      roleUsers: [],
      roleUserPageNum: 1,
      roleUserPageSize: 10,
      roleUserTotal: 0,
      // 可添加用户列表
      availableUsers: [],
      availableUserPageNum: 1,
      availableUserPageSize: 10,
      availableUserTotal: 0,
      selectedUserIds: [],
      // 用户搜索表单
      userSearchForm: {
        username: "",
        account: "",
      },
    };
  },
  mounted() {
    this.loadRoles();
  },
  methods: {
    loadRoles() {
      try {
        axios.get("/role/list").then((response) => {
          if (response.data && response.data.code === 200) {
            this.roles = response.data.data;
            this.total = this.roles.length;
          } else {
            this.$message.error(response.data.message || "获取角色列表失败");
          }
        });
      } catch (error) {
        console.error("获取角色列表失败:", error);
        this.$message.error("获取角色列表失败");
      }
    },
    handleSearch() {
      try {
        axios
          .get("/role/list", { params: this.searchForm })
          .then((response) => {
            if (response.data && response.data.code === 200) {
              this.roles = response.data.data;
              this.total = this.roles.length;
            } else {
              this.$message.error(response.data.message || "搜索角色失败");
            }
          });
      } catch (error) {
        console.error("搜索角色失败:", error);
        this.$message.error("搜索角色失败");
      }
    },
    resetForm() {
      this.searchForm = {
        roleName: "",
        status: "",
      };
      this.loadRoles();
    },
    handleAdd() {
      this.form = {
        id: "",
        roleName: "",
        roleKey: "",
        roleSort: 0,
        dataScope: "1",
        status: "0",
      };
      this.dialogTitle = "新增角色";
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogTitle = "编辑角色";
      this.dialogVisible = true;
    },
    handleDelete(row) {
      this.$confirm("确定要删除这个角色吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          try {
            axios.delete(`/role/${row.id}`).then((response) => {
              if (response.data && response.data.code === 200) {
                this.$message.success("删除成功");
                this.loadRoles();
              } else {
                this.$message.error(response.data.message || "删除失败");
              }
            });
          } catch (error) {
            console.error("删除角色失败:", error);
            this.$message.error("删除角色失败");
          }
        })
        .catch(() => {
          this.$message.info("已取消删除");
        });
    },
    handlePermissions(row) {
      this.currentRoleId = row.id;
      try {
        axios.get(`/menu/roleTree/${row.id}`).then((response) => {
          if (response.data && response.data.code === 200) {
            const data = response.data.data;
            this.menuTree = data.menuTree || [];
            this.expandedKeys = this.getExpandedKeys(this.menuTree);
            // 先设置 menuTree 和 expandedKeys，再显示 dialog
            this.$nextTick(() => {
              this.checkedKeys = data.permittedIds || [];
              console.log("1111111", this.checkedKeys);
              this.permissionVisible = true;
            });
          } else {
            this.$message.error(response.data.message || "获取角色权限失败");
          }
        });
      } catch (error) {
        console.error("获取角色权限失败:", error);
        this.$message.error("获取角色权限失败");
      }
    },
    getExpandedKeys(tree) {
      const keys = [];
      tree.forEach((node) => {
        if (node.children && node.children.length > 0) {
          keys.push(node.id);
          keys.push(...this.getExpandedKeys(node.children));
        }
      });
      return keys;
    },
    handleCheckChange() {
      // el-tree 会自动处理选中状态，不需要额外逻辑
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          try {
            const method = this.form.id ? "put" : "post";
            const url = this.form.id ? `/role/${this.form.id}` : "/role";

            axios[method](url, this.form).then((response) => {
              if (response.data && response.data.code === 200) {
                this.$message.success(this.form.id ? "编辑成功" : "新增成功");
                this.dialogVisible = false;
                this.loadRoles();
              } else {
                this.$message.error(response.data.message || "操作失败");
              }
            });
          } catch (error) {
            console.error("提交角色数据失败:", error);
            this.$message.error("操作失败");
          }
        }
      });
    },
    handlePermissionSubmit() {
      // 获取完全选中的节点（叶子节点 + 用户直接选中的父节点）
      const checkedKeys = this.$refs.permissionTree.getCheckedKeys();
      // 只保存用户直接选中的节点（不保存因级联自动选中的父节点）
      const menuIds = checkedKeys;

      try {
        axios
          .put(`/role/updateMenus/${this.currentRoleId}`, menuIds)
          .then((response) => {
            if (response.data && response.data.code === 200) {
              this.$message.success("权限设置成功");
              this.permissionVisible = false;
              this.loadRoles();
            } else {
              this.$message.error(response.data.message || "权限设置失败");
            }
          });
      } catch (error) {
        console.error("设置角色权限失败:", error);
        this.$message.error("权限设置失败");
      }
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.loadRoles();
    },
    handleCurrentChange(current) {
      this.currentPage = current;
      this.loadRoles();
    },
    hasPermission() {
      // 模拟权限检查
      return true;
    },
    // 分配用户相关方法
    handleAssignUsers(row) {
      this.currentRoleId = row.id;
      this.roleUserPageNum = 1;
      this.loadRoleUsers();
      this.assignUserVisible = true;
    },
    loadRoleUsers() {
      console.log("222222222");
      try {
        axios
          .get(`/role/users/${this.currentRoleId}`, {
            params: {
              pageNum: this.roleUserPageNum,
              pageSize: this.roleUserPageSize,
            },
          })
          .then((response) => {
            if (response.data && response.data.code === 200) {
              const data = response.data.data;
              this.roleUsers = data.rows || [];
              this.roleUserTotal = data.total || 0;
            } else {
              this.$message.error(response.data.message || "获取角色用户失败");
            }
          });
      } catch (error) {
        console.error("获取角色用户失败:", error);
        this.$message.error("获取角色用户失败");
      }
    },
    handleRoleUserSizeChange(size) {
      this.roleUserPageSize = size;
      this.loadRoleUsers();
    },
    handleRoleUserCurrentChange(current) {
      this.roleUserPageNum = current;
      this.loadRoleUsers();
    },
    handleRemoveUser(row) {
      this.$confirm("确定要从该角色移除此用户吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          try {
            axios
              .delete(`/role/removeUser/${this.currentRoleId}/${row.id}`)
              .then((response) => {
                if (response.data && response.data.code === 200) {
                  this.$message.success("移除成功");
                  this.loadRoleUsers();
                } else {
                  this.$message.error(response.data.message || "移除失败");
                }
              });
          } catch (error) {
            console.error("移除用户失败:", error);
            this.$message.error("移除用户失败");
          }
        })
        .catch(() => {
          this.$message.info("已取消移除");
        });
    },
    handleOpenAddUser() {
      this.availableUserPageNum = 1;
      this.selectedUserIds = [];
      this.loadAvailableUsers();
      this.addUserVisible = true;
    },
    loadAvailableUsers() {
      try {
        axios
          .get(`/role/availableUsers/${this.currentRoleId}`, {
            params: {
              pageNum: this.availableUserPageNum,
              pageSize: this.availableUserPageSize,
              username: this.userSearchForm.username,
              account: this.userSearchForm.account,
            },
          })
          .then((response) => {
            if (response.data && response.data.code === 200) {
              const data = response.data.data;
              console.log("222222", data);
              this.availableUsers = data.rows || [];
              this.availableUserTotal = data.total || 0;
            } else {
              this.$message.error(response.data.message || "获取用户列表失败");
            }
          });
      } catch (error) {
        console.error("获取用户列表失败:", error);
        this.$message.error("获取用户列表失败");
      }
    },
    resetUserSearch() {
      this.userSearchForm = {
        username: "",
        account: "",
      };
      this.availableUserPageNum = 1;
      this.loadAvailableUsers();
    },
    handleAvailableUserSizeChange(size) {
      this.availableUserPageSize = size;
      this.loadAvailableUsers();
    },
    handleAvailableUserCurrentChange(current) {
      this.availableUserPageNum = current;
      this.loadAvailableUsers();
    },
    handleAddUserSelectionChange(selection) {
      this.selectedUserIds = selection.map((user) => user.id);
    },
    handleAddUserSubmit() {
      if (this.selectedUserIds.length === 0) {
        this.$message.warning("请选择要添加的用户");
        return;
      }
      try {
        axios
          .post(`/role/addUsers/${this.currentRoleId}`, this.selectedUserIds)
          .then((response) => {
            if (response.data && response.data.code === 200) {
              this.$message.success("添加成功");
              this.addUserVisible = false;
              this.loadRoleUsers();
            } else {
              this.$message.error(response.data.message || "添加失败");
            }
          });
      } catch (error) {
        console.error("添加用户失败:", error);
        this.$message.error("添加用户失败");
      }
    },
  },
};
</script>

<style scoped>
.role-management {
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

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.custom-tree-node {
  display: flex;
  align-items: center;
  width: 100%;
  font-size: 14px;
  color: #374151;
}

:deep(.el-tree) {
  background: #fff;
}

:deep(.el-tree-node__content) {
  height: 36px;
  border-radius: 6px;
  margin: 2px 0;
}

:deep(.el-tree-node__content:hover) {
  background: #f3f4f6;
}

.assign-user-header {
  margin-bottom: 15px;
}

.mb-4 {
  margin-bottom: 16px;
}
</style>
