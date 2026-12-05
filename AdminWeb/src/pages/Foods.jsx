
import { useEffect, useState } from 'react'
import { Search, Plus, Pencil, Trash2, Apple } from 'lucide-react'
import api from '../services/api'
import FoodFormModal from '../components/FoodFormModal'
import './Foods.css'

function formatDate(dateString) {
  if (!dateString) return '—'

  const date = new Date(dateString)

  if (Number.isNaN(date.getTime())) return '—'

  return date.toLocaleDateString('vi-VN')
}

function Foods() {
  const [foods, setFoods] = useState([])
  const [categories, setCategories] = useState([])

  const [keyword, setKeyword] = useState('')
  const [categoryFilter, setCategoryFilter] = useState('all')

  const [formOpen, setFormOpen] = useState(false)
  const [editingFood, setEditingFood] = useState(null)

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  // Tải danh sách thực phẩm và danh mục từ Backend
  useEffect(() => {
    async function fetchData() {
      try {
        setLoading(true)
        setError('')

        const [foodsResponse, categoriesResponse] = await Promise.all([
          api.get('/api/admin/foods'),
          api.get('/api/admin/categories'),
        ])

        setFoods(foodsResponse.data)
        setCategories(categoriesResponse.data)
      } catch (err) {
        console.error('Lỗi tải dữ liệu thực phẩm:', err)

        if (err.response?.status === 401) {
          setError('Phiên đăng nhập không hợp lệ hoặc đã hết hạn.')
        } else if (err.response?.status === 403) {
          setError('Tài khoản hiện tại không có quyền Admin.')
        } else {
          setError('Không thể tải dữ liệu thực phẩm. Vui lòng thử lại.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchData()
  }, [])

  // Thống kê
  const totalFoods = foods.length

  // Tìm kiếm và lọc danh mục
  const filteredFoods = foods.filter((food) => {
    const text = keyword.trim().toLowerCase()

    const matchKeyword =
      (food.name || '').toLowerCase().includes(text) ||
      (food.barcode || '').toLowerCase().includes(text)

    const matchCategory =
      categoryFilter === 'all' ||
      String(food.categoryId) === categoryFilter

    return matchKeyword && matchCategory
  })

  function openAddForm() {
    setEditingFood(null)
    setFormOpen(true)
    setSuccessMessage('')
  }

  function openEditForm(food) {
    setEditingFood(food)
    setFormOpen(true)
    setSuccessMessage('')
  }

  function closeForm() {
    setFormOpen(false)
    setEditingFood(null)
  }

  // Thêm hoặc cập nhật thực phẩm trên database
  async function handleSave(data) {
    try {
      setSaving(true)
      setError('')
      setSuccessMessage('')

      if (editingFood) {
        await api.put(`/api/admin/foods/${editingFood.id}`, data)

        setFoods((current) =>
          current.map((food) =>
            food.id === editingFood.id
              ? {
                  ...food,
                  ...data,
                  categoryName:
                    categories.find(
                      (category) => category.id === data.categoryId
                    )?.name || food.categoryName,
                }
              : food
          )
        )

        setSuccessMessage('Cập nhật thực phẩm thành công.')
      } else {
        const response = await api.post('/api/admin/foods', data)

        // Tải lại danh sách để nhận ID và thông tin mới nhất từ Backend
        const foodsResponse = await api.get('/api/admin/foods')
        setFoods(foodsResponse.data)

        setSuccessMessage('Thêm thực phẩm thành công.')
      }

      closeForm()
    } catch (err) {
      console.error('Lỗi lưu thực phẩm:', err)

      if (err.response?.status === 409) {
        throw new Error('Barcode này đã tồn tại.')
      }

      if (err.response?.status === 400) {
        throw new Error(
          typeof err.response.data === 'string'
            ? err.response.data
            : 'Dữ liệu không hợp lệ. Vui lòng kiểm tra lại.'
        )
      }

      throw new Error('Không thể lưu thực phẩm. Vui lòng thử lại.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="foods-page">
      {/* Thống kê */}
      <div className="foods-stats">
        <div className="foods-stat">
          <div className="foods-stat-icon">
            <Apple size={24} />
          </div>

          <div>
            <p className="foods-stat-label">Tổng số thực phẩm</p>
            <p className="foods-stat-value">
              {totalFoods.toLocaleString('vi-VN')}
            </p>
          </div>
        </div>

        <div className="foods-stat">
          <div className="foods-stat-icon">
            <Apple size={24} />
          </div>

          <div>
            <p className="foods-stat-label">Danh mục thực phẩm</p>
            <p className="foods-stat-value">
              {categories.length.toLocaleString('vi-VN')}
            </p>
          </div>
        </div>
      </div>

      {/* Thông báo */}
      {error && (
        <div className="foods-empty">
          {error}
        </div>
      )}

      {successMessage && (
        <div className="foods-empty">
          {successMessage}
        </div>
      )}

      {/* Thanh công cụ */}
      <div className="foods-toolbar">
        <div className="foods-search">
          <Search size={18} />

          <input
            type="text"
            placeholder="Tìm theo tên thực phẩm hoặc mã vạch..."
            value={keyword}
            onChange={(event) => setKeyword(event.target.value)}
          />
        </div>

        <select
          className="foods-filter"
          value={categoryFilter}
          onChange={(event) => setCategoryFilter(event.target.value)}
        >
          <option value="all">Tất cả danh mục</option>

          {categories.map((category) => (
            <option key={category.id} value={String(category.id)}>
              {category.name}
            </option>
          ))}
        </select>

        <span className="foods-count">
          Hiển thị {filteredFoods.length} / {foods.length} thực phẩm
        </span>

        <button
          type="button"
          className="foods-add-btn"
          onClick={openAddForm}
          disabled={loading || categories.length === 0}
        >
          <Plus size={18} />
          <span>Thêm thực phẩm</span>
        </button>
      </div>

      {/* Bảng danh sách */}
      <div className="foods-table-card">
        <div className="foods-table-scroll">
          <table className="foods-table">
            <thead>
              <tr>
                <th>Hình ảnh</th>
                <th>Tên thực phẩm</th>
                <th>Thương hiệu</th>
                <th>Mã vạch</th>
                <th>Danh mục</th>
                <th>Ngày tạo</th>
                <th>Thao tác</th>
              </tr>
            </thead>

            <tbody>
              {!loading && filteredFoods.map((food) => (
                <tr key={food.id}>
                  <td>
                    {food.imageUrl ? (
                      <img
                        className="foods-image"
                        src={food.imageUrl}
                        alt={food.name}
                      />
                    ) : (
                      <div className="foods-image placeholder">
                        <Apple size={22} />
                      </div>
                    )}
                  </td>

                  <td className="foods-name">{food.name}</td>

                  <td>{food.brand || '—'}</td>

                  <td className="foods-barcode">
                    {food.barcode || '—'}
                  </td>

                  <td>
                    <span className="category-badge">
                      {food.categoryName || 'Chưa phân loại'}
                    </span>
                  </td>

                  <td>{formatDate(food.createdAt)}</td>

                  <td>
                    <div className="foods-actions">
                      <button
                        type="button"
                        className="foods-action-btn"
                        title="Sửa"
                        onClick={() => openEditForm(food)}
                      >
                        <Pencil size={16} />
                      </button>

                      <button
                        type="button"
                        className="foods-action-btn danger"
                        title="Chưa hỗ trợ xóa"
                        disabled
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {loading && (
          <div className="foods-empty">
            Đang tải danh sách thực phẩm...
          </div>
        )}

        {!loading && !error && filteredFoods.length === 0 && (
          <div className="foods-empty">
            Không tìm thấy thực phẩm phù hợp.
          </div>
        )}
      </div>

      {/* Form thêm / sửa */}
      {formOpen && (
        <FoodFormModal
          key={editingFood ? editingFood.id : 'new'}
          food={editingFood}
          foods={foods}
          categories={categories}
          onSave={handleSave}
          onCancel={closeForm}
        />
      )}
    </div>
  )
}

export default Foods
