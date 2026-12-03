import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from 'recharts'
import { userGrowth } from '../data/mockData'
import './ChartCard.css'

function UserGrowthChart() {
  return (
    <div className="chart-card">
      <h2 className="chart-card-title">Tăng trưởng người dùng</h2>
      <p className="chart-card-subtitle">Tổng số người dùng trong 6 tháng gần nhất</p>

      <ResponsiveContainer width="100%" height={300}>
        <LineChart data={userGrowth} margin={{ top: 10, right: 16, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e3e8e3" />
          <XAxis dataKey="month" stroke="#78909c" tickLine={false} />
          <YAxis stroke="#78909c" tickLine={false} axisLine={false} />
          <Tooltip formatter={(value) => [value.toLocaleString('vi-VN'), 'Người dùng']} />
          <Line
            type="monotone"
            dataKey="users"
            stroke="#2e7d32"
            strokeWidth={3}
            dot={{ r: 4, fill: '#2e7d32' }}
            activeDot={{ r: 6 }}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  )
}

export default UserGrowthChart