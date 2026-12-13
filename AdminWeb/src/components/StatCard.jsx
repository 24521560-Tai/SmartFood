
import './StatCard.css'

function StatCard({ label, value, icon: Icon }) {
  return (
    <div className="stat-card">
      <div className="stat-card-top">
        <div>
          <p className="stat-card-label">{label}</p>
          <p className="stat-card-value">{value}</p>
        </div>

        <div className="stat-card-icon">
          <Icon size={24} />
        </div>
      </div>
    </div>
  )
}

export default StatCard
