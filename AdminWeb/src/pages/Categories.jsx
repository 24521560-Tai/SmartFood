import { categoryNames, foodDistribution } from '../data/mockData'
import './Categories.css'

// Ghép danh sách tên danh mục với số thực phẩm của từng danh mục.
// ID tạm thời đánh số theo thứ tự 1, 2, 3... (ID thật sẽ lấy từ backend sau này).
const categories = categoryNames.map((name, index) => {
  const found = foodDistribution.find((item) => item.name === name)
  return {
    id: index + 1,
    name,
    foodCount: found ? found.value : 0,
  }
})

const totalFoods = categories.reduce((sum, category) => sum + category.foodCount, 0)

// Tỷ lệ phần trăm của một danh mục so với tổng số thực phẩm
function getRatio(foodCount) {
  return totalFoods === 0 ? 0 : (foodCount / totalFoods) * 100
}

function formatPercent(value) {
  return value.toLocaleString('vi-VN', {
    minimumFractionDigits: 1,
    maximumFractionDigits: 1,
  })
}

function Categories() {
  return (
    <div className="categories-page">
      <div className="categories-card">
        <div className="categories-scroll">
          <table className="categories-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Tên danh mục</th>
                <th>Số thực phẩm</th>
                <th>Tỷ lệ</th>
              </tr>
            </thead>
            <tbody>
              {categories.map((category) => {
                const ratio = getRatio(category.foodCount)
                return (
                  <tr key={category.id}>
                    <td>{category.id}</td>
                    <td className="categories-name">{category.name}</td>
                    <td>{category.foodCount.toLocaleString('vi-VN')}</td>
                    <td>
                      <div className="ratio-cell">
                        <div className="ratio-bar">
                          <div className="ratio-fill" style={{ width: `${ratio}%` }} />
                        </div>
                        <span className="ratio-text">{formatPercent(ratio)}%</span>
                      </div>
                    </td>
                  </tr>
                )
              })}
            </tbody>
            <tfoot>
              <tr>
                <td />
                <td>Tổng</td>
                <td>{totalFoods.toLocaleString('vi-VN')}</td>
                <td>100%</td>
              </tr>
            </tfoot>
          </table>
        </div>
      </div>
    </div>
  )
}

export default Categories