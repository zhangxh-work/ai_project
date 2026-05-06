<template>
  <div class="department-management">
    <el-card>
      <template slot="header">
        <div class="card-header">
          <span>部门管理</span>
          <div class="header-actions">
            <el-button
              type="primary"
              @click="handleAdd"
              v-if="hasPermission('system:department:add')"
            >
              <i class="el-icon-plus"></i> 新增
            </el-button>
            <el-button
              type="danger"
              @click="handleBatchDelete"
              v-if="hasPermission('system:department:delete')"
            >
              <i class="el-icon-delete"></i> 批量删除
            </el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="部门名称">
          <el-input
            v-model="searchForm.deptName"
            placeholder="请输入部门名称"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="部门状态" clearable>
            <el-option label="全部" value=""></el-option>
            <el-option label="启用" value="1"></el-option>
            <el-option label="禁用" value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-loading="loading"
        :data="departments"
        style="width: 100%"
        row-key="id"
        :tree-props="{ children: 'children' }"
        @selection-change="handleSelectionChange"
        default-expand-all
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="部门编号" width="100"></el-table-column>
        <el-table-column prop="deptName" label="部门名称"></el-table-column>
        <el-table-column prop="parentName" label="上级部门"></el-table-column>
        <el-table-column prop="orderNum" label="排序"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createBy" label="创建人" width="120"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="text"
              size="small"
              @click="handleAdd(scope.row)"
              v-if="hasPermission('system:department:add')"
            >
              新增子部门
            </el-button>
            <el-button
              type="text"
              size="small"
              @click="handleEdit(scope.row)"
              v-if="hasPermission('system:department:edit')"
            >
              编辑
            </el-button>
            <el-button
              type="text"
              size="small"
              @click="handleDelete(scope.row)"
              v-if="hasPermission('system:department:delete')"
            >
              删除
            </el-button>
            <el-button
              type="text"
              size="small"
              @click="handleViewUsers(scope.row)"
              v-if="hasPermission('system:user:view')"
            >
              查看用户
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑部门对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="departmentForm" label-width="100px">
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入部门名称"></el-input>
        </el-form-item>
        <el-form-item label="上级部门" prop="parentId">
          <el-cascader
            v-model="form.parentId"
            :options="departmentsForSelector"
            :props="{ label: 'deptName', value: 'id', children: 'children', checkStrictly: true, emitPath: false }"
            placeholder="请选择上级部门"
            clearable
          ></el-cascader>
        </el-form-item>
        <el-form-item label="排序" prop="orderNum">
          <el-input-number v-model="form.orderNum" :min="0" :max="999"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入部门描述"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <!-- 部门用户对话框 -->
    <el-dialog title="部门用户" :visible.sync="userDialogVisible" width="800px">
      <el-table
        v-loading="userLoading"
        :data="departmentUsers"
        style="width: 100%"
      >
        <el-table-column prop="id" label="用户编号" width="100"></el-table-column>
        <el-table-column prop="account" label="账号"></el-table-column>
        <el-table-column prop="username" label="用户名"></el-table-column>
        <el-table-column prop="nickName" label="昵称"></el-table-column>
        <el-table-column prop="phone" label="手机号"></el-table-column>
        <el-table-column prop="email" label="邮箱"></el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button @click="userDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from "@/api/axios";

export default {
  name: "DepartmentManagement",
  data() {
    return {
      loading: false,
      userLoading: false,
      departments: [], // 树形数据
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        deptName: "",
        status: "",
      },
      expandAll: true, // 默认展开所有
      form: {
        id: "",
        deptName: "",
        parentId: 0,
        orderNum: 0,
        status: 1,
        remark: "",
      },
      rules: {
        deptName: [
          { required: true, message: "请输入部门名称", trigger: "blur" },
          { min: 2, max: 50, message: "长度在 2 到 50 个字符", trigger: "blur" },
        ],
        parentId: [{ required: true, message: "请选择上级部门", trigger: "change" }],
        orderNum: [{ required: true, message: "请输入排序", trigger: "blur" }],
      },
      dialogVisible: false,
      dialogTitle: "",
      selectedRows: [],
      userDialogVisible: false,
      departmentUsers: [],
      currentDeptId: null,
      tempDeleteRow: null, // 临时存储待删除的行
    };
  },
  computed: {
    // 用于级联选择器的部门树形数据
    departmentsForSelector() {
      return this.departments;
    },
  },
  mounted() {
    this.loadDepartments();
  },
  methods: {
    // 加载部门树形数据（扁平数据结构）
    async loadDepartments() {
      this.loading = true;
      try {
        const params = {
          deptName: this.searchForm.deptName || undefined,
          status: this.searchForm.status || undefined,
        };
        const response = await axios.get("/department/list", { params });
        if (response.data && response.data.code === 200) {
          // 获取扁平数据，用于构建父子关系
          const flatList = response.data.data || [];
          this.total = flatList.length;
          // 构建树形结构
          this.departments = this.buildTree(flatList);
        } else {
          this.$message.error(response.data.message || "获取部门列表失败");
        }
      } catch (error) {
        console.error("获取部门列表失败:", error);
        this.$message.error("获取部门列表失败");
      } finally {
        this.loading = false;
      }
    },
    // 根据 parentId 构建树形结构
    buildTree(list) {
      const map = {};
      const roots = [];
      // 先创建所有节点的映射
      for (const item of list) {
        map[item.id] = { ...item, children: [] };
      }
      // 建立父子关系
      for (const item of list) {
        const node = map[item.id];
        if (item.parentId === 0 || item.parentId === null) {
          // 根节点
          roots.push(node);
        } else if (map[item.parentId]) {
          // 子节点
          map[item.parentId].children.push(node);
        } else {
          // 父节点不存在，作为根节点
          roots.push(node);
        }
      }
      return roots;
    },
    // 获取指定 ID 的节点
    findNodeById(id, nodes) {
      for (const node of nodes) {
        if (node.id === id) {
          return node;
        }
        if (node.children && node.children.length > 0) {
          const found = this.findNodeById(id, node.children);
          if (found) return found;
        }
      }
      return null;
    },
    // 检查节点是否有子节点
    hasChildren(nodes, id) {
      for (const node of nodes) {
        if (node.id === id) {
          return node.children && node.children.length > 0;
        }
        if (node.children && node.children.length > 0) {
          if (this.hasChildren(node.children, id)) {
            return true;
          }
        }
      }
      return false;
    },
    // 递归获取所有子孙节点 ID
    getAllDescendantIds(nodes, currentIds = []) {
      for (const node of nodes) {
        currentIds.push(node.id);
        if (node.children && node.children.length > 0) {
          this.getAllDescendantIds(node.children, currentIds);
        }
      }
      return currentIds;
    },
    handleSearch() {
      this.loadDepartments();
    },
    resetForm() {
      this.searchForm = {
        deptName: "",
        status: "",
      };
      this.handleSearch();
    },
    handleSelectionChange(selection) {
      this.selectedRows = selection;
    },
    toggleExpandAll() {
      this.expandAll = !this.expandAll;
    },
    // 判断是否需要展开某个节点
    isExpanded(node) {
      return this.expandAll || (!node.children || node.children.length === 0);
    },
    handleAdd(row) {
      this.form = {
        id: "",
        deptName: "",
        parentId: row ? row.id : 0,
        orderNum: 0,
        status: 1,
        remark: "",
      };
      this.dialogTitle = row ? `新增子部门 - ${row.deptName}` : "新增部门";
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogTitle = "编辑部门";
      this.dialogVisible = true;
    },
    // 删除前的子组织校验
    async handleDelete(row) {
      this.tempDeleteRow = row;
      try {
        // 校验是否有子组织
        const hasSubDepartments = this.hasChildren(this.departments, row.id);
        if (hasSubDepartments) {
          const subs = [];
          this.collectChildNames(this.departments, row.id, subs);
          this.$message.warning(
            `无法删除"${row.deptName}"，该部门下存在${subs.length}个子部门：${subs.join(", ")}`
          );
          return;
        }

        // 继续删除确认流程
        this.$confirm(`确定要删除部门"${row.deptName}"吗？`, "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }).then(async () => {
          await this.doDelete();
        }).catch(() => {
          this.$message.info("已取消删除");
        });
      } catch (error) {
        console.error("校验失败:", error);
      }
    },
    // 收集所有子部门的名称
    collectChildNames(nodes, parentId, names) {
      for (const node of nodes) {
        if (node.parentId === parentId || (parentId === 0 && (!node.parentId || node.parentId === null))) {
          names.push(node.deptName);
          if (node.children && node.children.length > 0) {
            this.collectChildNames(node.children, node.id, names);
          }
        }
      }
    },
    // 执行删除操作
    async doDelete() {
      try {
        const response = await axios.delete(`/department/${this.tempDeleteRow.id}`);
        if (response.data && response.data.code === 200) {
          this.$message.success("删除成功");
          this.loadDepartments();
        } else {
          this.$message.error(response.data.message || "删除失败");
        }
      } catch (error) {
        console.error("删除失败:", error);
        this.$message.error((error.response && error.response.data && error.response.data.message) || "删除失败");
      }
    },
    // 批量删除前先校验
    async handleBatchDelete() {
      if (this.selectedRows.length === 0) {
        this.$message.warning("请选择要删除的部门");
        return;
      }

      // 校验每个选中项是否有子部门
      const invalidRows = [];
      for (const row of this.selectedRows) {
        const hasSub = this.hasChildren(this.departments, row.id);
        if (hasSub) {
          invalidRows.push(row.deptName);
        }
      }

      if (invalidRows.length > 0) {
        this.$message.warning(
          `以下部门存在子部门，无法删除：${invalidRows.join(", ")}`
        );
        return;
      }

      this.$confirm(
        `确定要删除选中的 ${this.selectedRows.length} 个部门吗？`,
        "提示",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }
      )
        .then(async () => {
          try {
            const deletePromises = this.selectedRows.map((row) =>
              axios.delete(`/department/${row.id}`)
            );
            await Promise.all(deletePromises);
            this.$message.success("删除成功");
            this.loadDepartments();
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
    async handleSubmit() {
      this.$refs.departmentForm.validate(async (valid) => {
        if (valid) {
          try {
            let response;
            if (this.form.id) {
              response = await axios.put("/department/edit", this.form);
            } else {
              response = await axios.post("/department/add", this.form);
            }
            if (response.data && response.data.code === 200) {
              this.$message.success(this.form.id ? "编辑成功" : "新增成功");
              this.dialogVisible = false;
              this.loadDepartments();
            } else {
              this.$message.error(response.data.message || "操作失败");
            }
          } catch (error) {
            console.error("操作失败:", error);
            this.$message.error((error.response && error.response.data && error.response.data.message) || "操作失败");
          }
        }
      });
    },
    async handleViewUsers(row) {
      this.currentDeptId = row.id;
      this.userLoading = true;
      this.userDialogVisible = true;
      try {
        const response = await axios.get(`/department/user/list/${row.id}`);
        if (response.data && response.data.code === 200) {
          this.departmentUsers = response.data.data || [];
        } else {
          this.departmentUsers = [];
        }
      } catch (error) {
        console.error("获取部门用户失败:", error);
        this.departmentUsers = [];
      } finally {
        this.userLoading = false;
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
.department-management {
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

:deep(.el-tree-select) {
  width: 100%;
}

/* 树形表格样式优化 */
:deep(.el-table__row) {
  height: 45px;
}

:deep(.el-table--enable-row-hover .el-table__body tr:hover > td) {
  background-color: #f9fafb !important;
}
</style>
