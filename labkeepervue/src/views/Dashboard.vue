<template>
  <div class="dashboard">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-content">
        <h2>{{ greeting }}，{{ userInfo.realName || userInfo.username }}</h2>
        <p>今天是 {{ today }}，祝你工作顺利</p>
      </div>
      <div class="welcome-illustration">
        <svg viewBox="0 0 200 120" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M70 20 L70 60 L45 100 L95 100 L70 60 L70 20" stroke="rgba(255,255,255,0.6)" stroke-width="2" fill="rgba(168,216,234,0.2)"/>
          <line x1="60" y1="20" x2="80" y2="20" stroke="rgba(255,255,255,0.6)" stroke-width="2"/>
          <circle cx="65" cy="80" r="3" fill="rgba(168,216,234,0.6)"/>
          <circle cx="75" cy="85" r="2" fill="rgba(168,216,234,0.4)"/>
          <rect x="120" y="30" width="12" height="60" rx="6" stroke="rgba(255,255,255,0.5)" stroke-width="1.5" fill="rgba(255,255,255,0.1)"/>
          <rect x="120" y="60" width="12" height="30" rx="6" fill="rgba(168,216,234,0.3)"/>
          <circle cx="160" cy="40" r="8" stroke="rgba(255,255,255,0.4)" stroke-width="1.5" fill="none"/>
          <circle cx="180" cy="55" r="6" stroke="rgba(255,255,255,0.4)" stroke-width="1.5" fill="none"/>
          <line x1="166" y1="46" x2="175" y2="50" stroke="rgba(255,255,255,0.3)" stroke-width="1.5"/>
        </svg>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card" v-for="(item, idx) in statCards" :key="idx" :style="{ '--accent': item.color }">
        <div class="stat-icon">
          <i :class="item.icon" style="font-size: 28px;"></i>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ item.value }}</span>
          <span class="stat-label">{{ item.label }}</span>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-row">
      <div class="chart-card chart-large">
        <h3 class="chart-title">近期出入库趋势</h3>
        <div ref="trendChart" class="chart"></div>
      </div>
      <div class="chart-card chart-small">
        <h3 class="chart-title">耗材分类占比</h3>
        <div ref="pieChart" class="chart"></div>
      </div>
    </div>

    <!-- 消耗TOP10柱状图 -->
    <div class="chart-row">
      <div class="chart-card" style="grid-column: span 2">
        <h3 class="chart-title">耗材消耗 TOP10</h3>
        <div ref="barChart" class="chart"></div>
      </div>
    </div>

    <!-- 有效期预警列表 -->
    <div class="warning-section" style="margin-bottom: 24px">
      <div class="section-header">
        <h3>有效期预警（30天内到期）</h3>
      </div>
      <el-table :data="expiringList" style="width: 100%" stripe :empty-text="'暂无即将过期耗材'">
        <el-table-column prop="consumableName" label="耗材名称" min-width="160"></el-table-column>
        <el-table-column prop="consumableCode" label="编码" width="130"></el-table-column>
        <el-table-column prop="batchNo" label="批次号" width="130"></el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" align="center"></el-table-column>
        <el-table-column prop="expireDate" label="到期日期" width="120"></el-table-column>
        <el-table-column prop="daysLeft" label="剩余天数" width="100" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="row.daysLeft <= 7 ? 'danger' : 'warning'" size="mini">
              {{ row.daysLeft }}天
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 库存预警列表 -->
    <div class="warning-section">
      <div class="section-header">
        <h3>库存预警</h3>
        <el-button type="text" @click="$router.push('/consumables')">查看全部</el-button>
      </div>
      <el-table :data="warningList" style="width: 100%" stripe :empty-text="'暂无预警耗材'">
        <el-table-column prop="code" label="编码" width="130"></el-table-column>
        <el-table-column prop="name" label="耗材名称" min-width="160"></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120"></el-table-column>
        <el-table-column prop="specification" label="规格" width="120"></el-table-column>
        <el-table-column prop="currentStock" label="当前库存" width="100" align="center">
          <template slot-scope="{ row }">
            <el-tag type="danger" effect="dark" size="mini">{{ row.currentStock }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="最低库存" width="100" align="center"></el-table-column>
        <el-table-column prop="unit" label="单位" width="80" align="center"></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts/core'
import { LineChart, PieChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getConsumableList } from '@/api/consumable'
import { getCategoryList } from '@/api/category'
import { getStockInList } from '@/api/stockIn'
import { getStockOutList } from '@/api/stockOut'
import { getTopConsumed, getExpiringItems } from '@/api/dashboard'
import { mapState } from 'vuex'

echarts.use([CanvasRenderer, LineChart, PieChart, BarChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

export default {
  name: 'Dashboard',
  data() {
    return {
      trendChartInstance: null,
      pieChartInstance: null,
      barChartInstance: null,
      expiringList: [],
      statCards: [
        { label: '耗材总数', value: 0, icon: 'el-icon-goods', color: '#0f3460' },
        { label: '分类数量', value: 0, icon: 'el-icon-folder-opened', color: '#e94560' },
        { label: '库存预警', value: 0, icon: 'el-icon-warning', color: '#f39c12' },
        { label: '本月入库', value: 0, icon: 'el-icon-download', color: '#27ae60' }
      ],
      warningList: [],
      trendOption: {
        tooltip: { trigger: 'axis' },
        legend: { data: ['入库', '出库'], bottom: 0 },
        grid: { top: 20, right: 20, bottom: 40, left: 50 },
        xAxis: {
          type: 'category',
          data: [],
          axisLine: { lineStyle: { color: '#ddd' } },
          axisLabel: { color: '#666' }
        },
        yAxis: {
          type: 'value',
          axisLine: { show: false },
          splitLine: { lineStyle: { color: '#f0f0f0' } },
          axisLabel: { color: '#666' }
        },
        series: [
          {
            name: '入库',
            type: 'line',
            smooth: true,
            data: [],
            itemStyle: { color: '#27ae60' },
            areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(39,174,96,0.25)' }, { offset: 1, color: 'rgba(39,174,96,0)' }] } }
          },
          {
            name: '出库',
            type: 'line',
            smooth: true,
            data: [],
            itemStyle: { color: '#e94560' },
            areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(233,69,96,0.25)' }, { offset: 1, color: 'rgba(233,69,96,0)' }] } }
          }
        ]
      },
      pieOption: {
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '50%'],
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}\n{d}%', fontSize: 11, color: '#666' },
          data: [],
          color: ['#0f3460', '#16213e', '#a8d8ea', '#e94560', '#f39c12', '#27ae60', '#8e44ad', '#2980b9']
        }]
      }
    }
  },
  computed: {
    ...mapState(['userInfo']),
    greeting() {
      const h = new Date().getHours()
      if (h < 6) return '夜深了'
      if (h < 12) return '上午好'
      if (h < 14) return '中午好'
      if (h < 18) return '下午好'
      return '晚上好'
    },
    today() {
      const d = new Date()
      return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`
    }
  },
  mounted() {
    this.initCharts()
    this.loadDashboardData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.trendChartInstance) this.trendChartInstance.dispose()
    if (this.pieChartInstance) this.pieChartInstance.dispose()
    if (this.barChartInstance) this.barChartInstance.dispose()
  },
  methods: {
    initCharts() {
      this.trendChartInstance = echarts.init(this.$refs.trendChart)
      this.pieChartInstance = echarts.init(this.$refs.pieChart)
      this.barChartInstance = echarts.init(this.$refs.barChart)
      this.trendChartInstance.setOption(this.trendOption)
      this.pieChartInstance.setOption(this.pieOption)
    },
    handleResize() {
      if (this.trendChartInstance) this.trendChartInstance.resize()
      if (this.pieChartInstance) this.pieChartInstance.resize()
      if (this.barChartInstance) this.barChartInstance.resize()
    },
    async loadDashboardData() {
      try {
        const consumableRes = await getConsumableList({ page: 1, size: 1000 })
        const consumables = (consumableRes.data && consumableRes.data.list) || []
        this.statCards[0].value = (consumableRes.data && consumableRes.data.total) || 0

        const warningRes = await getConsumableList({ stockWarning: true, page: 1, size: 10 })
        this.warningList = (warningRes.data && warningRes.data.list) || []
        this.statCards[2].value = (warningRes.data && warningRes.data.total) || 0

        const categoryRes = await getCategoryList()
        const categories = categoryRes.data || []
        this.statCards[1].value = categories.length

        const categoryMap = {}
        categories.forEach(c => { categoryMap[c.id] = c.name })
        const pieCounts = {}
        consumables.forEach(c => {
          const catName = c.categoryName || categoryMap[c.categoryId] || '未分类'
          pieCounts[catName] = (pieCounts[catName] || 0) + 1
        })
        this.pieOption.series[0].data = Object.entries(pieCounts).map(([name, value]) => ({ name, value }))
        if (this.pieChartInstance) this.pieChartInstance.setOption(this.pieOption)

        const endDate = new Date().toISOString().split('T')[0]
        const startDate = new Date(Date.now() - 30 * 24 * 3600 * 1000).toISOString().split('T')[0]

        const [stockInRes, stockOutRes] = await Promise.all([
          getStockInList({ startDate, endDate, page: 1, size: 1000 }),
          getStockOutList({ startDate, endDate, page: 1, size: 1000 })
        ])

        const stockInList = (stockInRes.data && stockInRes.data.list) || []
        const stockOutList = (stockOutRes.data && stockOutRes.data.list) || []

        const thisMonth = new Date().toISOString().slice(0, 7)
        this.statCards[3].value = stockInList.filter(s => (s.inDate || '').startsWith(thisMonth)).length

        const days = []
        const inMap = {}
        const outMap = {}
        for (let i = 29; i >= 0; i--) {
          const d = new Date(Date.now() - i * 24 * 3600 * 1000)
          const key = d.toISOString().split('T')[0]
          days.push(key.slice(5))
          inMap[key] = 0
          outMap[key] = 0
        }
        stockInList.forEach(s => { if (inMap[s.inDate] !== undefined) inMap[s.inDate] += s.quantity })
        stockOutList.forEach(s => { if (outMap[s.outDate] !== undefined) outMap[s.outDate] += s.quantity })

        this.trendOption.xAxis.data = days
        this.trendOption.series[0].data = Object.values(inMap)
        this.trendOption.series[1].data = Object.values(outMap)
        if (this.trendChartInstance) this.trendChartInstance.setOption(this.trendOption)

        // 加载 TOP10 消耗数据
        try {
          const topRes = await getTopConsumed()
          const topData = topRes.data || []
          const barOption = {
            tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
            grid: { top: 10, right: 30, bottom: 30, left: 120 },
            xAxis: {
              type: 'value',
              axisLabel: { color: '#666' },
              splitLine: { lineStyle: { color: '#f0f0f0' } }
            },
            yAxis: {
              type: 'category',
              data: topData.map(d => d.consumableName).reverse(),
              axisLabel: { color: '#666' }
            },
            series: [{
              type: 'bar',
              data: topData.map(d => d.totalQuantity).reverse(),
              barWidth: 16,
              itemStyle: {
                borderRadius: [0, 8, 8, 0],
                color: {
                  type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
                  colorStops: [
                    { offset: 0, color: '#0f3460' },
                    { offset: 1, color: '#a8d8ea' }
                  ]
                }
              }
            }]
          }
          if (this.barChartInstance) this.barChartInstance.setOption(barOption)
        } catch (e) {
          console.error('TOP10 data load failed:', e)
        }

        // 加载有效期预警数据
        try {
          const expiryRes = await getExpiringItems()
          this.expiringList = expiryRes.data || []
        } catch (e) {
          console.error('Expiring data load failed:', e)
        }
      } catch (e) {
        console.error('Dashboard data load failed:', e)
      }
    }
  }
}
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #0f3460, #16213e);
  border-radius: 16px;
  padding: 30px 40px;
  margin-bottom: 24px;
  color: #fff;
  overflow: hidden;
  position: relative;
}

.welcome-banner::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -10%;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  background: rgba(168, 216, 234, 0.08);
}

.welcome-content h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.welcome-content p {
  color: rgba(255,255,255,0.7);
  font-size: 14px;
}

.welcome-illustration {
  width: 200px;
  height: 120px;
  opacity: 0.8;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 14px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 18px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--accent);
  color: #fff;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 4px;
}

.chart-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  background: #fff;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.chart {
  height: 280px;
}

.warning-section {
  background: #fff;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.section-header h3 {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}
</style>
