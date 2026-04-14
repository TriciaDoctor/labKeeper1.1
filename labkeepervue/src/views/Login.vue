<template>
  <div class="login-page">
    <!-- 动态粒子背景 -->
    <canvas ref="canvasRef" class="particles-bg"></canvas>

    <!-- 背景图叠加层 -->
    <div class="bg-overlay"></div>

    <!-- 登录卡片 -->
    <div class="login-container">
      <div class="login-card">
        <!-- 左侧装饰 -->
        <div class="card-left">
          <div class="brand-area">
            <div class="brand-icon">
              <svg viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="50" cy="35" r="18" stroke="white" stroke-width="2.5" fill="none"/>
                <line x1="50" y1="53" x2="50" y2="85" stroke="white" stroke-width="2.5"/>
                <line x1="35" y1="70" x2="65" y2="70" stroke="white" stroke-width="2.5"/>
                <circle cx="50" cy="35" r="6" fill="rgba(168,216,234,0.8)"/>
                <circle cx="42" cy="30" r="2.5" fill="rgba(255,255,255,0.6)"/>
              </svg>
            </div>
            <h1 class="brand-title">LabKeeper</h1>
            <p class="brand-subtitle">Laboratory Consumables Management</p>
          </div>
          <div class="decoration-dots">
            <span v-for="i in 12" :key="i" class="dot" :style="getDotStyle(i)"></span>
          </div>
        </div>

        <!-- 右侧表单 -->
        <div class="card-right">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-desc">请输入您的账号信息登录系统</p>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            class="login-form"
            @submit.native.prevent="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
                prefix-icon="el-icon-user"
                clearable
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="el-icon-lock"
                show-password
                clearable
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                class="login-btn"
                :loading="loading"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="login-footer">
            <span>实验室耗材管理系统 v1.0</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      loading: false,
      animationId: null,
      form: {
        username: '',
        password: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.initParticles()
  },
  beforeDestroy() {
    if (this.animationId) cancelAnimationFrame(this.animationId)
  },
  methods: {
    getDotStyle(i) {
      const angle = (i / 12) * Math.PI * 2
      const radius = 80
      const x = Math.cos(angle) * radius
      const y = Math.sin(angle) * radius
      return {
        transform: `translate(${x}px, ${y}px)`,
        animationDelay: `${i * 0.15}s`,
        opacity: 0.3 + (i % 3) * 0.2
      }
    },
    async handleLogin() {
      try {
        await this.$refs.formRef.validate()
      } catch (e) {
        return
      }
      this.loading = true
      try {
        const res = await login(this.form)
        const { token, userInfo } = res.data
        this.$store.commit('SET_TOKEN', token)
        this.$store.commit('SET_USER_INFO', userInfo)
        this.$message.success(`欢迎回来，${userInfo.realName || userInfo.username}`)
        this.$router.push('/dashboard')
      } catch (e) {
        // error already handled by interceptor
      } finally {
        this.loading = false
      }
    },
    initParticles() {
      const canvas = this.$refs.canvasRef
      if (!canvas) return
      const ctx = canvas.getContext('2d')
      let w = canvas.width = window.innerWidth
      let h = canvas.height = window.innerHeight

      const particles = []
      const count = 60

      for (let i = 0; i < count; i++) {
        particles.push({
          x: Math.random() * w,
          y: Math.random() * h,
          r: Math.random() * 2 + 0.5,
          dx: (Math.random() - 0.5) * 0.6,
          dy: (Math.random() - 0.5) * 0.6,
          opacity: Math.random() * 0.4 + 0.1
        })
      }

      const self = this
      function animate() {
        ctx.clearRect(0, 0, w, h)
        particles.forEach(p => {
          p.x += p.dx
          p.y += p.dy
          if (p.x < 0 || p.x > w) p.dx *= -1
          if (p.y < 0 || p.y > h) p.dy *= -1

          ctx.beginPath()
          ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
          ctx.fillStyle = `rgba(168, 216, 234, ${p.opacity})`
          ctx.fill()
        })

        for (let i = 0; i < particles.length; i++) {
          for (let j = i + 1; j < particles.length; j++) {
            const dx = particles[i].x - particles[j].x
            const dy = particles[i].y - particles[j].y
            const dist = Math.sqrt(dx * dx + dy * dy)
            if (dist < 120) {
              ctx.beginPath()
              ctx.moveTo(particles[i].x, particles[i].y)
              ctx.lineTo(particles[j].x, particles[j].y)
              ctx.strokeStyle = `rgba(168, 216, 234, ${0.08 * (1 - dist / 120)})`
              ctx.stroke()
            }
          }
        }

        self.animationId = requestAnimationFrame(animate)
      }

      animate()

      window.addEventListener('resize', () => {
        w = canvas.width = window.innerWidth
        h = canvas.height = window.innerHeight
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: #0a0a1a;
}

.particles-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
}

.bg-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  background:
    radial-gradient(ellipse at 20% 50%, rgba(15, 52, 96, 0.4) 0%, transparent 60%),
    radial-gradient(ellipse at 80% 20%, rgba(26, 26, 46, 0.6) 0%, transparent 50%),
    radial-gradient(ellipse at 60% 80%, rgba(10, 30, 60, 0.5) 0%, transparent 50%);
}

.login-container {
  position: relative;
  z-index: 10;
}

.login-card {
  display: flex;
  width: 860px;
  min-height: 480px;
  border-radius: 20px;
  overflow: hidden;
  box-shadow:
    0 25px 60px rgba(0,0,0,0.4),
    0 0 0 1px rgba(255,255,255,0.05),
    inset 0 1px 0 rgba(255,255,255,0.1);
  backdrop-filter: blur(20px);
}

.card-left {
  width: 360px;
  background: linear-gradient(135deg, #0f3460 0%, #1a1a2e 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 40px;
}

.brand-area {
  text-align: center;
  z-index: 2;
}

.brand-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.brand-title {
  color: #fff;
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.brand-subtitle {
  color: rgba(168, 216, 234, 0.7);
  font-size: 12px;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.decoration-dots {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 1;
}

.dot {
  position: absolute;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: rgba(168, 216, 234, 0.3);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 0.2; transform: translate(var(--tx, 0), var(--ty, 0)) scale(1); }
  50% { opacity: 0.6; transform: translate(var(--tx, 0), var(--ty, 0)) scale(1.5); }
}

.card-right {
  flex: 1;
  background: rgba(255, 255, 255, 0.97);
  padding: 60px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-title {
  font-size: 26px;
  color: #1a1a2e;
  font-weight: 700;
  margin-bottom: 8px;
}

.form-desc {
  color: #999;
  font-size: 14px;
  margin-bottom: 36px;
}

.login-form >>> .el-input__inner {
  border-radius: 10px;
  padding: 4px 12px;
  height: 44px;
  line-height: 44px;
  transition: all 0.3s;
}

.login-form >>> .el-input__inner:hover {
  border-color: #0f3460;
}

.login-form >>> .el-input__inner:focus {
  border-color: #0f3460;
  box-shadow: 0 0 0 2px rgba(15, 52, 96, 0.2);
}

.login-btn {
  width: 100%;
  height: 46px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #0f3460, #16213e);
  border: none;
  transition: all 0.3s;
  margin-top: 8px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(15, 52, 96, 0.35);
}

.login-footer {
  text-align: center;
  margin-top: 30px;
  color: #bbb;
  font-size: 12px;
}
</style>
