<template>
  <div class="page-container">
    <div class="password-card">
      <div class="card-icon">
        <i class="el-icon-lock" style="font-size: 48px; color: #0f3460;"></i>
      </div>
      <h3>修改密码</h3>
      <p class="card-desc">为了账户安全，请定期修改密码</p>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px" class="password-form">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" placeholder="请输入旧密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" placeholder="6-50个字符" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入新密码" show-password></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit" style="width: 100%">
            确认修改
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { changePassword } from '@/api/user'

export default {
  name: 'ChangePassword',
  data() {
    const validateConfirm = (rule, value, callback) => {
      if (value !== this.form.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    return {
      loading: false,
      form: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      formRules: {
        oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, max: 50, message: '6-50个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirm, trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    async handleSubmit() {
      try {
        await this.$refs.formRef.validate()
      } catch (e) {
        return
      }
      this.loading = true
      try {
        await changePassword({ oldPassword: this.form.oldPassword, newPassword: this.form.newPassword })
        this.$message.success('密码修改成功')
        Object.assign(this.form, { oldPassword: '', newPassword: '', confirmPassword: '' })
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.page-container {
  display: flex;
  justify-content: center;
  padding-top: 40px;
}

.password-card {
  background: #fff;
  border-radius: 16px;
  padding: 48px 40px;
  width: 460px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
  text-align: center;
}

.card-icon {
  margin-bottom: 16px;
}

.password-card h3 {
  font-size: 20px;
  color: #1a1a2e;
  margin-bottom: 8px;
}

.card-desc {
  color: #999;
  font-size: 13px;
  margin-bottom: 32px;
}

.password-form {
  text-align: left;
}
</style>
