
import { useEffect, useState } from 'react'
import { X } from 'lucide-react'
import './FoodFormModal.css'

function FoodFormModal({ food, categories, foods, onSave, onCancel }) {
  const isEdit = Boolean(food)

  const [form, setForm] = useState({
    name: food?.name || '',
    brand: food?.brand || '',
    barcode: food?.barcode || '',
    categoryId: food?.categoryId
      ? String(food.categoryId)
      : String(categories[0]?.id || ''),
    imageUrl: food?.imageUrl || '',
  })

  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape' && !saving) onCancel()
    }

    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onCancel, saving])

  function handleChange(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
    setErrors((current) => ({ ...current, [field]: '' }))
  }

  function validate() {
    const newErrors = {}

    if (!form.name.trim()) {
      newErrors.name = 'Vui lòng nhập tên thực phẩm.'
    }

    if (!form.barcode.trim()) {
      newErrors.barcode = 'Vui lòng nhập mã vạch.'
    } else if (!/^\d+$/.test(form.barcode.trim())) {
      newErrors.barcode = 'Mã vạch chỉ gồm chữ số.'
    } else if (
      form.barcode.trim().length < 8 ||
      form.barcode.trim().length > 50
    ) {
      newErrors.barcode = 'Mã vạch phải có từ 8 đến 50 chữ số.'
    } else {
      const duplicate = foods.some(
        (item) =>
          item.barcode === form.barcode.trim() &&
          (!food || item.id !== food.id)
      )

      if (duplicate) {
        newErrors.barcode = 'Mã vạch này đã tồn tại.'
      }
    }

    if (!form.categoryId) {
      newErrors.categoryId = 'Vui lòng chọn danh mục.'
    }

    return newErrors
  }

  async function handleSubmit(event) {
    event.preventDefault()

    const newErrors = validate()

    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors)
      return
    }

    try {
      setSaving(true)

      await onSave({
        name: form.name.trim(),
        brand: form.brand.trim(),
        barcode: form.barcode.trim(),
        categoryId: Number(form.categoryId),
        imageUrl: form.imageUrl.trim(),
        imageSource: form.imageUrl.trim() ? 'Manual' : '',
      })
    } catch (error) {
      // Lỗi đã được xử lý và hiển thị ở component cha
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="modal-overlay">
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">
            {isEdit ? 'Sửa thực phẩm' : 'Thêm thực phẩm'}
          </h2>

          <button
            type="button"
            className="modal-close"
            onClick={onCancel}
            disabled={saving}
            aria-label="Đóng"
          >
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
                maxLength={255}
                value={form.name}
                placeholder="Ví dụ: Sữa tươi tiệt trùng 1L"
                onChange={(event) =>
                  handleChange('name', event.target.value)
                }
              />

              {errors.name && (
                <p className="form-error">{errors.name}</p>
              )}
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="food-brand">Thương hiệu</label>

                <input
                  id="food-brand"
                  type="text"
                  maxLength={150}
                  value={form.brand}
                  placeholder="Ví dụ: Vinamilk"
                  onChange={(event) =>
                    handleChange('brand', event.target.value)
                  }
                />
              </div>

              <div className="form-field">
                <label htmlFor="food-barcode">
                  Mã vạch <span className="required">*</span>
                </label>

                <input
                  id="food-barcode"
                  type="text"
                  maxLength={50}
                  value={form.barcode}
                  placeholder="Nhập mã vạch"
                  onChange={(event) =>
                    handleChange('barcode', event.target.value)
                  }
                />

                {errors.barcode && (
                  <p className="form-error">{errors.barcode}</p>
                )}
              </div>
            </div>

            <div className="form-field">
              <label htmlFor="food-category">Danh mục</label>

              <select
                id="food-category"
                value={form.categoryId}
                onChange={(event) =>
                  handleChange('categoryId', event.target.value)
                }
              >
                <option value="">-- Chọn danh mục --</option>

                {categories.map((category) => (
                  <option key={category.id} value={String(category.id)}>
                    {category.name}
                  </option>
                ))}
              </select>

              {errors.categoryId && (
                <p className="form-error">{errors.categoryId}</p>
              )}
            </div>

            <div className="form-field">
              <label htmlFor="food-image">Đường dẫn hình ảnh (URL)</label>

              <input
                id="food-image"
                type="text"
                value={form.imageUrl}
                placeholder="https://... (có thể để trống)"
                onChange={(event) =>
                  handleChange('imageUrl', event.target.value)
                }
              />
            </div>
          </div>

          <div className="modal-footer">
            <button
              type="button"
              className="form-btn cancel"
              onClick={onCancel}
              disabled={saving}
            >
              Hủy
            </button>

            <button
              type="submit"
              className="form-btn primary"
              disabled={saving}
            >
              {saving
                ? 'Đang lưu...'
                : isEdit
                  ? 'Lưu thay đổi'
                  : 'Thêm thực phẩm'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default FoodFormModal
