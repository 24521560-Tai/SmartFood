
import { useEffect, useState } from 'react'
import { Users, Tags, Package } from 'lucide-react'
import StatCard from '../components/StatCard'
import UserGrowthChart from '../components/UserGrowthChart'
import FoodDistributionChart from '../components/FoodDistributionChart'
import api from '../services/api'
import './Dashboard.css'

const iconMap = {
  users: Users,
  categories: Tags,
  inventory: Package,
}

function Dashboard() {
  const [dashboardData, setDashboardData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchDashboard() {
      try {
        setLoading(true)
        setError('')

        const response = await api.get('/api/admin/dashboard')
        setDashboardData(response.data)
      } catch (err) {
        console.error('Lỗi tải Dashboard:', err)

        if (err.response?.status === 401) {
          setError('Phiên đăng nhập không hợp lệ hoặc đã hết hạn.')
        } else if (err.response?.status === 403) {
          setError('Tài khoản hiện tại không có quyền Admin.')
        } else {
          setError('Không thể tải dữ liệu Dashboard. Vui lòng thử lại.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchDashboard()
  }, [])

  const stats = dashboardData
    ? [
        {
          key: 'users',
          label: 'Tổng người dùng',
          value: dashboardData.totalUsers,
        },
        {
          key: 'categories',
          label: 'Tổng danh mục',
          value: dashboardData.totalCategories,
        },
        {
          key: 'inventory',
          label: 'Thực phẩm trong kho',
          value: dashboardData.totalInventoryItems,
        },
      ]
    : []

  if (loading) {
    return (
      <div className="dashboard-state">
        Đang tải dữ liệu Dashboard...
      </div>
    )
  }

  if (error) {
    return (
      <div className="dashboard-state dashboard-error">
        {error}
      </div>
    )
  }

  return (
    <div className="dashboard">
      <div className="stat-grid">
        {stats.map((stat) => (
          <StatCard
            key={stat.key}
            label={stat.label}
            value={stat.value.toLocaleString('vi-VN')}
            icon={iconMap[stat.key]}
          />
        ))}
      </div>

      <div className="chart-grid">
        <UserGrowthChart data={dashboardData.userGrowth} />
        <FoodDistributionChart data={dashboardData.foodDistribution} />
      </div>
    </div>
  )
}

export default Dashboard
