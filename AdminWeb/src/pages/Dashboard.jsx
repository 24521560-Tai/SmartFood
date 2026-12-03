import { Users, Apple, Tags, Package } from 'lucide-react'
import StatCard from '../components/StatCard'
import UserGrowthChart from '../components/UserGrowthChart'
import FoodDistributionChart from '../components/FoodDistributionChart'
import { dashboardStats } from '../data/mockData'
import './Dashboard.css'

// Ghép "key" của từng thẻ với icon tương ứng
const iconMap = {
  users: Users,
  foods: Apple,
  categories: Tags,
  inventory: Package,
}

function Dashboard() {
  return (
    <div className="dashboard">
      <div className="stat-grid">
        {dashboardStats.map((stat) => (
          <StatCard
            key={stat.key}
            label={stat.label}
            value={stat.value}
            icon={iconMap[stat.key]}
            trend={stat.trend}
            trendText={stat.trendText}
          />
        ))}
      </div>

      <div className="chart-grid">
        <UserGrowthChart />
        <FoodDistributionChart />
      </div>
    </div>
  )
}

export default Dashboard