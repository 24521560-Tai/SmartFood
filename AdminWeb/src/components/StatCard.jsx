import { TrendingUp, Minus } from 'lucide-react'
import './StatCard.css'

function StatCard({ label, value, icon: Icon, trend, trendText }) {
  const hasGrowth = trend > 0

  return (
    <div className="stat-card">
      <div className="stat-card-top">
        <div>
          <p className="stat-card-label">{label}</p>
          <p className="stat-card-value">{value.toLocaleString('vi-VN')}</p>
        </div>
        <div className="stat-card-icon">
          <Icon size={24} />
        </div>
      </div>

      <div className={hasGrowth ? 'stat-card-trend up' : 'stat-card-trend'}>
        {hasGrowth ? <TrendingUp size={16} /> : <Minus size={16} />}
        <span className="stat-card-trend-number">
          {hasGrowth ? `+${trend}%` : '0%'}
        </span>
        <span className="stat-card-trend-text">{trendText}</span>
      </div>
    </div>
  )
}

export default StatCard