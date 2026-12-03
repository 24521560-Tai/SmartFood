import { useEffect, useState } from 'react'
import { X } from 'lucide-react'
import { categoryNames } from '../data/mockData'
import './FoodFormModal.css'

// Giá trị ban đầu của biểu mẫu khi Thêm mới
const emptyForm = {
  name: '',
  brand: '',
  barcode: '',
  category: categoryNames[0],
  imageUrl: '',
  isActive: true,
}

// food: có giá trị => chế độ Sửa, không có (null) => chế độ Thêm
// foods: toàn bộ danh sách hiện tại, dùng để kiểm tra trùng mã vạch
function FoodFormModal({ food, foods, onSave, onCancel }) {
  const isEdit = Boolean(food)

  const [form, setForm] = useState(
    food
      ? {
          name: food.name,
          brand: food.brand,
          barcode: food.barcode,
          category: food.category,
          imageUrl: food.imageUrl,
          isActive: food.isActive,
        }
      : emptyForm,
  )
  const [errors, setErrors] = useState({})

  // Nhấn phím Esc để đóng biểu mẫu
  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') onCancel()
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onCancel])

  function handleChange(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
    // Người dùng đang sửa ô nào thì xóa thông báo lỗi của ô đó
    setErrors((current) => ({ ...current, [field]: '' }))
  }

  function validate() {
    const newErrors = {}

    if (!form.name.trim()) {
      newErrors.name = 'Vui lòng nhập tên thực phẩm.'
    }

    const barcode = form.barcode.trim()
    if (barcode) {
      if (!/^\d+$/.test(barcode)) {
        newErrors.barcode = 'Mã vạch chỉ gồm chữ số.'
      } else if (barcode.length < 8 || barcode.length > 14) {
        newErrors.barcode = 'Mã vạch gồm từ 8 đến 14 chữ số.'
      } else {
        // Trùng với thực phẩm khác (bỏ qua chính thực phẩm đang sửa)
        const isDuplicate = foods.some(
          (item) => item.barcode === barcode && (!food || item.id !== food.id),
        )
        if (isDuplicate) newErrors.barcode = 'Mã vạch này đã tồn tại.'
      }
    }

    return newErrors
  }

  function handleSubmit(event) {
    event.preventDefault()

    const newErrors = validate()
    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors)
      return
    }

    onSave({
      name: form.name.trim(),
      brand: form.brand.trim(),
      barcode: form.barcode.trim(),
      category: form.category,
      imageUrl: form.imageUrl.trim(),
      isActive: form.isActive,
    })
  }

  return (
    <div className="modal-overlay">
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">{isEdit ? 'Sửa thực phẩm' : 'Thêm thực phẩm'}</h2>
          <button type="button" className="modal-close" onClick={onCancel} aria-label="Đóng">
            <X size={20} />
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            <div className="form-field">
              <label htmlFor="food-name">
                Tên thực phẩm <span className="required">*</span>
              </label>
              <input
                id="food-name"
                type="text"
                value={form.name}
                placeholder="Ví dụ: Sữa tươi tiệt trùng 100% 1L"
                onChange={(event) => handleChange('name', event.target.value)}
              />
              {errors.name && <p className="form-error">{errors.name}</p>}
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="food-brand">Thương hiệu</label>
                <input
                  id="food-brand"
                  type="text"
                  value={form.brand}
                  placeholder="Ví dụ: Vinamilk (có thể để trống)"
                  onChange={(event) => handleChange('brand', event.target.value)}
                />
              </div>

              <div className="form-field">
                <label htmlFor="food-barcode">Mã vạch</label>
                <input
                  id="food-barcode"
                  type="text"
                  value={form.barcode}
                  placeholder="8 đến 14 chữ số"
                  onChange={(event) => handleChange('barcode', event.target.value)}
                />
                {errors.barcode && <p className="form-error">{errors.barcode}</p>}
              </div>
            </div>

            <div className="form-field">
              <label htmlFor="food-category">Danh mục</label>
              <select
                id="food-category"
                value={form.category}
                onChange={(event) => handleChange('category', event.target.value)}
              >
                {categoryNames.map((name) => (
                  <option key={name} value={name}>
                    {name}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-field">
              <label htmlFor="food-image">Đường dẫn hình ảnh (URL)</label>
              <input
                id="food-image"
                type="text"
                value={form.imageUrl}
                placeholder="https://... (có thể để trống)"
                onChange={(event) => handleChange('imageUrl', event.target.value)}
              />
            </div>

            <label className="form-checkbox">
              <input
                type="checkbox"
                checked={form.isActive}
                onChange={(event) => handleChange('isActive', event.target.checked)}
              />
              <span>Đang hoạt động</span>
            </label>
          </div>

          <div className="modal-footer">
            <button type="button" className="form-btn cancel" onClick={onCancel}>
              Hủy
            </button>
            <button type="submit" className="form-btn primary">
              {isEdit ? 'Lưu thay đổi' : 'Thêm thực phẩm'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default FoodFormModal