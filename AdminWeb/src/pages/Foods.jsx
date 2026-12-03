import { useState } from 'react'
import { Search, Plus, Pencil, Trash2, Apple, Check } from 'lucide-react'
import { mockFoods } from '../data/mockFoods'
import { categoryNames } from '../data/mockData'
import ConfirmDialog from '../components/ConfirmDialog'
import FoodFormModal from '../components/FoodFormModal'
import './Foods.css'

// Lấy ngày hôm nay theo giờ máy tính, dạng YYYY-MM-DD
function getToday() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

function Foods() {
  const [foods, setFoods] = useState(mockFoods)
  const [keyword, setKeyword] = useState('')
  const [categoryFilter, setCategoryFilter] = useState('all')
  const [foodToDelete, setFoodToDelete] = useState(null)

  // Biểu mẫu Thêm/Sửa: formOpen = đang mở hay không,
  // editingFood = thực phẩm đang sửa (null nghĩa là đang Thêm mới)
  const [formOpen, setFormOpen] = useState(false)
  const [editingFood, setEditingFood] = useState(null)

  // Hai số thống kê được tính từ danh sách hiện tại,
  // nên thêm hoặc xóa thực phẩm thì số liệu tự cập nhật theo.
  const totalFoods = foods.length
  const activeFoods = foods.filter((food) => food.isActive).length

  // Danh sách hiển thị = danh sách gốc đã qua tìm kiếm (tên hoặc mã vạch) và lọc danh mục
  const filteredFoods = foods.filter((food) => {
    const text = keyword.trim().toLowerCase()
    const matchKeyword =
      food.name.toLowerCase().includes(text) || food.barcode.includes(text)
    const matchCategory = categoryFilter === 'all' || food.category === categoryFilter
    return matchKeyword && matchCategory
  })

  function openAddForm() {
    setEditingFood(null)
    setFormOpen(true)
  }

  function openEditForm(food) {
    setEditingFood(food)
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setEditingFood(null)
  }

  function handleSave(data) {
    if (editingFood) {
      // Sửa: cập nhật thực phẩm có cùng id
      setFoods((current) =>
        current.map((food) => (food.id === editingFood.id ? { ...food, ...data } : food)),
      )
    } else {
      // Thêm: id mới = id lớn nhất hiện có + 1, đặt lên đầu danh sách
      const nextId = foods.reduce((max, food) => Math.max(max, food.id), 0) + 1
      setFoods((current) => [{ id: nextId, ...data, createdAt: getToday() }, ...current])
    }
    closeForm()
  }

  function handleConfirmDelete() {
    setFoods((current) => current.filter((food) => food.id !== foodToDelete.id))
    setFoodToDelete(null)
  }

  return (
    <div className="foods-page">
      {/* ===== Hai thẻ thống kê ===== */}
      <div className="foods-stats">
        <div className="foods-stat">
          <div className="foods-stat-icon">
            <Apple size={24} />
          </div>
          <div>
            <p className="foods-stat-label">Tổng số thực phẩm</p>
            <p className="foods-stat-value">{totalFoods.toLocaleString('vi-VN')}</p>
          </div>
        </div>

        <div className="foods-stat">
          <div className="foods-stat-icon">
            <Check size={24} />
          </div>
          <div>
            <p className="foods-stat-label">Đang hoạt động</p>
            <p className="foods-stat-value">{activeFoods.toLocaleString('vi-VN')}</p>
          </div>
        </div>
      </div>

      {/* ===== Thanh công cụ ===== */}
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
          {categoryNames.map((name) => (
            <option key={name} value={name}>
              {name}
            </option>
          ))}
        </select>

        <span className="foods-count">
          Hiển thị {filteredFoods.length} / {foods.length} thực phẩm
        </span>

        <button type="button" className="foods-add-btn" onClick={openAddForm}>
          <Plus size={18} />
          <span>Thêm thực phẩm</span>
        </button>
      </div>

      {/* ===== Bảng danh sách ===== */}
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
              {filteredFoods.map((food) => (
                <tr key={food.id}>
                  <td>
                    {food.imageUrl ? (
                      <img className="foods-image" src={food.imageUrl} alt={food.name} />
                    ) : (
                      <div className="foods-image placeholder">
                        <Apple size={22} />
                      </div>
                    )}
                  </td>
                  <td className="foods-name">{food.name}</td>
                  <td>{food.brand || '—'}</td>
                  <td className="foods-barcode">{food.barcode || '—'}</td>
                  <td>
                    <span className="category-badge">{food.category}</span>
                  </td>
                  <td>{new Date(food.createdAt).toLocaleDateString('vi-VN')}</td>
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
                        title="Xóa"
                        onClick={() => setFoodToDelete(food)}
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

        {filteredFoods.length === 0 && (
          <div className="foods-empty">Không tìm thấy thực phẩm phù hợp.</div>
        )}
      </div>

      {formOpen && (
        <FoodFormModal
          key={editingFood ? editingFood.id : 'new'}
          food={editingFood}
          foods={foods}
          onSave={handleSave}
          onCancel={closeForm}
        />
      )}

      {foodToDelete && (
        <ConfirmDialog
          title="Xóa thực phẩm?"
          message={`Bạn có chắc muốn xóa "${foodToDelete.name}"? Hành động này không thể hoàn tác.`}
          confirmText="Xóa thực phẩm"
          onConfirm={handleConfirmDelete}
          onCancel={() => setFoodToDelete(null)}
        />
      )}
    </div>
  )
}

export default Foods