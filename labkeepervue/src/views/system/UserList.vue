<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="query.username" placeholder="用户名" clearable></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="query.realName" placeholder="真实姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部角色" clearable>
            <el-option label="管理员" value="ADMIN"></el-option>
            <el-option label="普通用户" value="USER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" icon="el-icon-plus" @click="openDialog(null)">新增用户</el-button>
    </div>

    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="username" label="用户名" width="130"></el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="120"></el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="130"></el-table-column>
        <el-table-column prop="role" label="角色" width="100" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="mini">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template slot-scope="{ row }">
            <el-switch
              :value="row.status === 1"
              @change="(val) => handleStatusChange(row.id, val ? 1 : 0)"
              active-text="启用"
              inactive-text="停用"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该用户？" @confirm="handleDelete(row.id)">
              <el-button slot="reference" type="text" size="small" style="color: #F56C6C;">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          :current-page.sync="query.page"
          :page-size.sync="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        ></el-pagination>
      </div>
    </div>

    <el-dialog
      :visible.sync="dialogVisible"
      :title="editingId ? '编辑用户' : '新增用户'"
      width="500px"
      :destroy-on-close="true"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-50个字符" :disabled="!!editingId"></el-input>
        </el-form-item>
        <el-form-item v-if="!editingId" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="6-50个字符" show-password></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" placeholder="真实姓名"></el-input>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="邮箱地址"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号">
              <el-input v-model="form.phone" placeholder="手机号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio label="ADMIN">管理员</el-radio>
            <el-radio label="USER">普通用户</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getUserList, createUser, updateUser, updateUserStatus, deleteUser } from '@/api/user'

export default {
  name: 'UserList',
  data() {
    return {
      loading: false,
      submitting: false,
      tableData: [],
      total: 0,
      dialogVisible: false,
      editingId: null,
      query: { username: '', realName: '', role: '', page: 1, size: 10 },
      form: {
        username: '', password: '', realName: '', email: '', phone: '', role: 'USER'
      },
      formRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 3, max: 50, message: '3-50个字符', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 50, message: '6-50个字符', trigger: 'blur' }],
        role: [{ required: true, message: '请选择角色', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    resetQuery() {
      Object.assign(this.query, { username: '', realName: '', role: '', page: 1 })
      this.loadData()
    },
    async loadData() {
      this.loading = true
      try {
        const params = { ...this.query }
        Object.keys(params).forEach(k => { if (!params[k]) delete params[k] })
        const res = await getUserList(params)
        this.tableData = (res.data && res.data.list) || []
        this.total = (res.data && res.data.total) || 0
      } finally {
        this.loading = false
      }
    },
    openDialog(row) {
      if (row) {
        this.editingId = row.id
        Object.assign(this.form, { username: row.username, password: '', realName: row.realName, email: row.email, phone: row.phone, role: row.role })
      } else {
        this.editingId = null
        Object.assign(this.form, { username: '', password: '', realName: '', email: '', phone: '', role: 'USER' })
      }
      this.dialogVisible = true
    },
    async handleSubmit() {
      try {
        await this.$refs.formRef.validate()
      } catch (e) {
        return
      }
      this.submitting = true
      try {
        if (this.editingId) {
          const data = { ...this.form }
          delete data.password
          await updateUser(this.editingId, data)
          this.$message.success('更新成功')
        } else {
          await createUser(this.form)
          this.$message.success('创建成功')
        }
        this.dialogVisible = false
        this.loadData()
      } finally {
        this.submitting = false
      }
    },
    async handleStatusChange(id, status) {
      await updateUserStatus(id, status)
      this.$message.success(status ? '已启用' : '已停用')
      this.loadData()
    },
    async handleDelete(id) {
      await deleteUser(id)
      this.$message.success('删除成功')
      this.loadData()
    }
  }
}
</script>

<style scoped>
.page-container { max-width: 1200px; margin: 0 auto; }
.search-bar {
  display: flex; align-items: flex-start; justify-content: space-between;
  background: #fff; border-radius: 14px; padding: 20px 24px 4px;
  margin-bottom: 20px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); border: 1px solid #f0f0f0;
}
.search-form { flex: 1; }
.table-card {
  background: #fff; border-radius: 14px; padding: 20px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04); border: 1px solid #f0f0f0;
}
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
