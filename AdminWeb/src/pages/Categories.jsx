
import { useEffect, useState } from 'react'
import api from '../services/api'
import './Categories.css'

function formatPercent(value) {
  return Number(value || 0).toLocaleString('vi-VN', {
    minimumFractionDigits: 1,
    maximumFractionDigits: 1,
  })
}

function Categories() {
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function fetchCategories() {
      try {
        setLoading(true)
        setError('')

        const response = await api.get('/api/admin/categories')
        setCategories(response.data)
      } catch (err) {
        console.error('Lỗi tải danh mục:', err)

        if (err.response?.status === 401) {
          setError('Phiên đăng nhập không hợp lệ hoặc đã hết hạn.')
        } else if (err.response?.status === 403) {
          setError('Tài khoản hiện tại không có quyền Admin.')
        } else {
          setError('Không thể tải danh sách danh mục. Vui lòng thử lại.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchCategories()
  }, [])

  const totalFoods = categories.reduce(
    (sum, category) => sum + (category.foodCount || 0),
    0
  )

  return (
    <div className="categories-page">
      <div className="categories-card">
        {loading ? (
          <div className="categories-state">
            Đang tải danh sách danh mục...
          </div>
        ) : error ? (
          <div className="categories-state categories-error">
            {error}
          </div>
        ) : categories.length === 0 ? (
          <div className="categories-state">
            Chưa có danh mục nào.
          </div>
        ) : (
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
                  const ratio = Number(category.percentage || 0)

                  return (
                    <tr key={category.id}>
                      <td>{category.id}</td>

                      <td className="categories-name">
                        {category.name}
                      </td>

                      <td>
                        {(category.foodCount || 0).toLocaleString('vi-VN')}
                      </td>

                      <td>
                        <div className="ratio-cell">
                          <div className="ratio-bar">
                            <div
                              className="ratio-fill"
                              style={{
                                width: `${Math.min(100, Math.max(0, ratio))}%`,
                              }}
                            />
                          </div>

                          <span className="ratio-text">
                            {formatPercent(ratio)}%
                          </span>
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
                  <td>
                    {totalFoods > 0 ? '100%' : '0%'}
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}

export default Categories
