<template>
  <div class="menu-management">
    <el-card>
      <template slot="header">
        <div class="card-header">
          <span>菜单管理</span>
          <el-button
            type="primary"
            @click="handleAdd"
            v-if="hasPermission('system:menu:add')"
          >
            <i class="el-icon-plus"></i> 新增
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="菜单名称">
          <el-input
            v-model="searchForm.menuName"
            placeholder="请输入菜单名称"
          ></el-input>
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-select v-model="searchForm.menuType" placeholder="请选择菜单类型">
            <el-option label="全部" value=""></el-option>
            <el-option label="目录" value="0"></el-option>
            <el-option label="菜单" value="1"></el-option>
            <el-option label="按钮" value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-loading="loading"
        :data="menuTree"
        style="width: 100%"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
      >
        <el-table-column prop="menuName" label="菜单名称"></el-table-column>
        <el-table-column prop="menuType" label="菜单类型" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.menuType === '0'">目录</el-tag>
            <el-tag type="success" v-else-if="scope.row.menuType === '1'"
              >菜单</el-tag
            >
            <el-tag type="warning" v-else-if="scope.row.menuType === '2'"
              >按钮</el-tag
            >
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由地址"></el-table-column>
        <el-table-column prop="perms" label="权限标识"></el-table-column>
        <el-table-column
          prop="orderNum"
          label="排序"
          width="80"
        ></el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template slot-scope="scope">
            <i :class="scope.row.icon" v-if="scope.row.icon"></i>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="small"
              @click="handleEdit(scope.row)"
              v-if="hasPermission('system:menu:edit')"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(scope.row)"
              v-if="hasPermission('system:menu:delete')"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑菜单对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input
            v-model="form.menuName"
            placeholder="请输入菜单名称"
          ></el-input>
        </el-form-item>
        <el-form-item label="父菜单" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择父菜单">
            <el-option label="无" value="0"></el-option>
            <el-option
              v-for="menu in menus"
              :key="menu.id"
              :label="menu.menuName"
              :value="menu.id"
              :disabled="form.id && menu.id === form.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio label="0">目录</el-radio>
            <el-radio label="1">菜单</el-radio>
            <el-radio label="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由地址" prop="path" v-if="form.menuType !== '2'">
          <el-input v-model="form.path" placeholder="请输入路由地址"></el-input>
        </el-form-item>
        <el-form-item
          label="组件路径"
          prop="component"
          v-if="form.menuType === '1'"
        >
          <el-input
            v-model="form.component"
            placeholder="请输入组件路径"
          ></el-input>
        </el-form-item>
        <el-form-item
          label="权限标识"
          prop="perms"
          v-if="form.menuType === '2'"
        >
          <el-input
            v-model="form.perms"
            placeholder="请输入权限标识"
          ></el-input>
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="orderNum">
          <el-input-number
            v-model="form.orderNum"
            :min="0"
            placeholder="请输入排序"
          ></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from "@/api/axios";

export default {
  name: "MenuManagement",
  data() {
    return {
      loading: false,
      menus: [],
      menuTree: [], // 树形数据
      searchForm: {
        menuName: "",
        menuType: "",
      },
      form: {
        id: "",
        menuName: "",
        parentId: 0,
        menuType: "0",
        path: "",
        component: "",
        perms: "",
        icon: "",
        orderNum: 0,
      },
      rules: {
        menuName: [
          { required: true, message: "请输入菜单名称", trigger: "blur" },
        ],
        menuType: [
          { required: true, message: "请选择菜单类型", trigger: "change" },
        ],
        path: [{ required: true, message: "请输入路由地址", trigger: "blur" }],
        component: [
          { required: true, message: "请输入组件路径", trigger: "blur" },
        ],
        perms: [{ required: true, message: "请输入权限标识", trigger: "blur" }],
        orderNum: [{ required: true, message: "请输入排序", trigger: "blur" }],
      },
      dialogVisible: false,
      dialogTitle: "",
      currentPage: 1,
      pageSize: 10,
      total: 0,
    };
  },
  mounted() {
    this.loadMenus();
  },
  methods: {
    async loadMenus() {
      this.loading = true;
      try {
        const params = {
          menuName: this.searchForm.menuName || undefined,
          menuType: this.searchForm.menuType || undefined,
        };
        const response = await axios.get("/menu/list", { params });
        if (response.data && response.data.code === 200) {
          const flatList = response.data.data || [];
          this.menus = flatList;
          this.total = flatList.length;
          // 构建树形结构
          this.menuTree = this.buildTree(flatList);
        } else {
          this.$message.error(response.data.message || "获取菜单失败");
          this.loadMockData();
        }
      } catch (error) {
        console.error("获取菜单失败:", error);
        this.$message.error("获取菜单失败");
        this.loadMockData();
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
    loadMockData() {
      const mockData = [
        {
          id: 1,
          menuName: "系统管理",
          parentId: 0,
          parentName: "无",
          menuType: "0",
          path: "system",
          component: "Layout",
          perms: "",
          icon: "#",
          orderNum: 0,
          createTime: "2024-01-01 00:00:00",
        },
        {
          id: 2,
          menuName: "用户管理",
          parentId: 1,
          parentName: "系统管理",
          menuType: "1",
          path: "user",
          component: "system/user/index",
          perms: "system:user:list",
          icon: "#",
          orderNum: 0,
          createTime: "2024-01-02 00:00:00",
        },
        {
          id: 3,
          menuName: "部门管理",
          parentId: 1,
          parentName: "系统管理",
          menuType: "1",
          path: "department",
          component: "system/department/index",
          perms: "system:department:list",
          icon: "#",
          orderNum: 1,
          createTime: "2024-01-03 00:00:00",
        },
        {
          id: 4,
          menuName: "角色管理",
          parentId: 1,
          parentName: "系统管理",
          menuType: "1",
          path: "role",
          component: "system/role/index",
          perms: "system:role:list",
          icon: "#",
          orderNum: 2,
          createTime: "2024-01-04 00:00:00",
        },
        {
          id: 5,
          menuName: "菜单管理",
          parentId: 1,
          parentName: "系统管理",
          menuType: "1",
          path: "menu",
          component: "system/menu/index",
          perms: "system:menu:list",
          icon: "#",
          orderNum: 3,
          createTime: "2024-01-05 00:00:00",
        },
      ];
      this.menus = mockData;
      this.menuTree = this.buildTree(mockData);
      this.total = mockData.length;
    },
    handleSearch() {
      this.loadMenus();
    },
    resetForm() {
      this.searchForm = {
        menuName: "",
        menuType: "",
      };
      this.loadMenus();
    },
    handleAdd() {
      this.form = {
        id: "",
        menuName: "",
        parentId: 0,
        menuType: "0",
        path: "",
        component: "",
        perms: "",
        icon: "",
        orderNum: 0,
      };
      this.dialogTitle = "新增菜单";
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogTitle = "编辑菜单";
      this.dialogVisible = true;
    },
    async handleDelete(row) {
      // 检查是否有子菜单
      const hasChildren = this.menuTree.some((node) => {
        return this.checkHasChildren(node, row.id);
      });

      if (hasChildren) {
        this.$message.warning(`无法删除"${row.menuName}"，该菜单下存在子菜单`);
        return;
      }

      this.$confirm(`确定要删除菜单"${row.menuName}"吗？`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(async () => {
          try {
            const response = await axios.delete(`/menu/${row.id}`);
            if (response.data && response.data.code === 200) {
              this.$message.success("删除成功");
              this.loadMenus();
            } else {
              this.$message.error(response.data.message || "删除失败");
            }
          } catch (error) {
            console.error("删除菜单失败:", error);
            this.$message.error(
              (error.response &&
                error.response.data &&
                error.response.data.message) ||
                "删除菜单失败",
            );
          }
        })
        .catch(() => {
          this.$message.info("已取消删除");
        });
    },
    // 递归检查节点是否有子菜单
    checkHasChildren(node, targetId) {
      if (node.id === targetId && node.children && node.children.length > 0) {
        return true;
      }
      if (node.children && node.children.length > 0) {
        for (const child of node.children) {
          if (this.checkHasChildren(child, targetId)) {
            return true;
          }
        }
      }
      return false;
    },
    async handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            let response;
            if (this.form.id) {
              response = await axios.put("/menu/edit", this.form);
            } else {
              response = await axios.post("/menu/add", this.form);
            }
            if (response.data && response.data.code === 200) {
              this.$message.success(this.form.id ? "编辑成功" : "新增成功");
              this.dialogVisible = false;
              this.loadMenus();
            } else {
              this.$message.error(response.data.message || "操作失败");
            }
          } catch (error) {
            console.error("操作失败:", error);
            this.$message.error(
              (error.response &&
                error.response.data &&
                error.response.data.message) ||
                "操作失败",
            );
          }
        }
      });
    },
    hasPermission() {
      // 模拟权限检查
      return true;
    },
  },
};
</script>

<style scoped>
.menu-management {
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

:deep(.el-table__row) {
  height: 45px;
}

:deep(.el-table--enable-row-hover .el-table__body tr:hover > td) {
  background-color: #f9fafb !important;
}
</style>
