
import {
  PieChart,
  Pie,
  Cell,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from 'recharts'
import './ChartCard.css'

// Màu sắc cho các danh mục
const COLORS = [
  '#2e7d32',
  '#66bb6a',
  '#a5d6a7',
  '#ffb74d',
  '#4fc3f7',
  '#ba68c8',
  '#f06292',
  '#ffd54f',
  '#8d6e63',
]

// Màu riêng cho nhóm Khác
const OTHER_NAME = 'Khác'
const OTHER_COLOR = '#90a4ae'

function getColor(item, index) {
  return item.name === OTHER_NAME
    ? OTHER_COLOR
    : COLORS[index % COLORS.length]
}

function FoodDistributionChart({ data = [] }) {
  // Sắp xếp danh mục từ nhiều đến ít.
  // Nhóm Khác luôn nằm cuối.
  const mainItems = data
    .filter((item) => item.name !== OTHER_NAME)
    .sort((a, b) => b.value - a.value)

  const otherItems = data.filter(
    (item) => item.name === OTHER_NAME
  )

  const chartData = [...mainItems, ...otherItems]

  return (
    <div className="chart-card">
      <h2 className="chart-card-title">Phân bố thực phẩm</h2>
      <p className="chart-card-subtitle">
        Số lượng thực phẩm theo danh mục
      </p>

      {chartData.length === 0 ? (
        <div className="chart-empty">
          Chưa có dữ liệu thực phẩm.
        </div>
      ) : (
        <ResponsiveContainer width="100%" height={360}>
          <PieChart>
            <Pie
              data={chartData}
              dataKey="value"
              nameKey="name"
              innerRadius={55}
              outerRadius={90}
              paddingAngle={2}
            >
              {chartData.map((item, index) => (
                <Cell
                  key={item.name}
                  fill={getColor(item, index)}
                />
              ))}
            </Pie>

            <Tooltip
              formatter={(value) => [
                value.toLocaleString('vi-VN'),
                'Thực phẩm',
              ]}
            />

            <Legend
              verticalAlign="bottom"
              iconType="circle"
              wrapperStyle={{ fontSize: 12 }}
            />
          </PieChart>
        </ResponsiveContainer>
      )}
    </div>
  )
}

export default FoodDistributionChart
