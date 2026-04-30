<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">部门管理</div>
      <el-button type="primary" @click="handleAdd">
        <i class="el-icon-plus"></i> 新增部门
      </el-button>
    </div>
    <el-table
      :data="departmentList"
      row-key="id"
      border
      default-expand-all
      :tree-props="{children: 'children', hasChildren: 'hasChildren'}"
    >
      <el-table-column prop="deptName" label="部门名称" min-width="150" />
      <el-table-column prop="deptCode" label="部门编码" width="120" />
      <el-table-column prop="manager" label="负责人" width="100" />
      <el-table-column prop="managerPhone" label="联系电话" width="130" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" size="small" @click="handleAddChild(scope.row)">新增子部门</el-button>
          <el-button type="text" size="small" class="danger-text" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="上级部门" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="departmentOptions"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            placeholder="请选择上级部门"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="form.deptCode" placeholder="请输入部门编码" />
        </el-form-item>
        <el-form-item label="负责人" prop="manager">
          <el-input v-model="form.manager" placeholder="请输入负责人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="managerPhone">
          <el-input v-model="form.managerPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入描述"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getDepartmentTree, getDepartment, createDepartment, updateDepartment, deleteDepartment } from '@/api'

export default {
  name: 'Department',
  data() {
    return {
      departmentList: [],
      departmentOptions: [],
      dialogVisible: false,
      dialogTitle: '新增部门',
      form: {
        id: null,
        parentId: null,
        deptName: '',
        deptCode: '',
        manager: '',
        managerPhone: '',
        description: '',
        status: 1,
        sortOrder: 0
      },
      rules: {
        deptName: [
          { required: true, message: '请输入部门名称', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      getDepartmentTree().then(res => {
        this.departmentList = res.data || []
        this.departmentOptions = [{ id: null, deptName: '顶级部门', children: res.data || [] }]
      })
    },
    handleAdd() {
      this.dialogTitle = '新增部门'
      this.resetForm()
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑部门'
      getDepartment(row.id).then(res => {
        this.form = { ...res.data }
        this.dialogVisible = true
      })
    },
    handleAddChild(row) {
      this.dialogTitle = '新增子部门'
      this.resetForm()
      this.form.parentId = row.id
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除该部门吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteDepartment(row.id).then(() => {
          this.$message.success('删除成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.formRef.validate(valid => {
        if (valid) {
          const action = this.form.id ? updateDepartment : createDepartment
          action(this.form).then(() => {
            this.$message.success(this.form.id ? '更新成功' : '创建成功')
            this.dialogVisible = false
            this.fetchData()
          })
        }
      })
    },
    resetForm() {
      this.$refs.formRef?.resetFields()
      this.form = {
        id: null,
        parentId: null,
        deptName: '',
        deptCode: '',
        manager: '',
        managerPhone: '',
        description: '',
        status: 1,
        sortOrder: 0
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.danger-text {
  color: #f56c6c !important;
}
</style>
