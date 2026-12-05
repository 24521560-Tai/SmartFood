
import { useEffect } from 'react'
import { X, Apple } from 'lucide-react'
import './UserInventoryDrawer.css'

const STATUS_LABELS = {
  fresh: 'Còn hạn',
  expiring: 'Sắp hết hạn',
  expired: 'Đã hết hạn',
  unknown: 'Chưa xác định',
}

function formatDate(dateString) {
  if (!dateString) return '—'

  const date = new Date(dateString)

  if (Number.isNaN(date.getTime())) return '—'

  return date.toLocaleDateString('vi-VN')
}

// Xác định trạng thái dựa trên hạn sử dụng
function getItemStatus(expiryDate) {
  if (!expiryDate) return 'unknown'

  const expiry = new Date(expiryDate)
  if (Number.isNaN(expiry.getTime())) return 'unknown'

  const today = new Date()
  today.setHours(0, 0, 0, 0)

  expiry.setHours(0, 0, 0, 0)

  const diffDays = Math.ceil(
    (expiry.getTime() - today.getTime()) / (1000 * 60 * 60 * 24)
  )

  if (diffDays < 0) return 'expired'
  if (diffDays <= 3) return 'expiring'

  return 'fresh'
}

function UserInventoryDrawer({
  user,
  items,
  loading,
  error,
  onClose,
}) {
  // Nhấn phím Esc để đóng drawer
  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') onClose()
    }

    window.addEventListener('keydown', handleKeyDown)

    return () => {
      window.removeEventListener('keydown', handleKeyDown)
    }
  }, [onClose])

  return (
    <div className="drawer-overlay" onClick={onClose}>
      <aside
        className="drawer"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="drawer-header">
          <div className="drawer-user">
            <div className="drawer-avatar">
              {(user.username || '?')
                .trim()
                .split(' ')
                .pop()
                .charAt(0)
                .toUpperCase()}
            </div>

            <div>
              <h2 className="drawer-user-name">
                {user.username}
              </h2>

              <p className="drawer-user-email">
                {user.email}
              </p>
            </div>
          </div>

          <button
            type="button"
            className="drawer-close"
            onClick={onClose}
            aria-label="Đóng"
          >
            <X size={20} />
          </button>
        </div>

        <div className="drawer-body">
          <h3 className="drawer-section-title">
            Kho thực phẩm ({loading ? '...' : items.length})
          </h3>

          {loading ? (
            <div className="drawer-empty">
              Đang tải kho thực phẩm...
            </div>
          ) : error ? (
            <div className="drawer-empty">
              {error}
            </div>
          ) : items.length === 0 ? (
            <div className="drawer-empty">
              Người dùng này chưa có thực phẩm nào trong kho.
            </div>
          ) : (
            <div className="drawer-table-scroll">
              <table className="drawer-table">
                <thead>
                  <tr>
                    <th>Hình ảnh</th>
                    <th>Tên thực phẩm</th>
                    <th>Danh mục</th>
                    <th>Số lượng</th>
                    <th>Ngày thêm</th>
                    <th>Hạn sử dụng</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>

                <tbody>
                  {items.map((item) => {
                    const status = getItemStatus(item.expiryDate)

                    return (
                      <tr key={item.id}>
                        <td>
                          {item.imageUrl ? (
                            <img
                              className="drawer-image"
                              src={item.imageUrl}
                              alt={item.name || 'Thực phẩm'}
                            />
                          ) : (
                            <div className="drawer-image placeholder">
                              <Apple size={18} />
                            </div>
                          )}
                        </td>

                        <td className="drawer-item-name">
                          {item.name || 'Không có tên'}
                        </td>

                        <td>
                          <span className="drawer-category">
                            {item.categoryName || 'Chưa phân loại'}
                          </span>
                        </td>

                        <td>
                          {item.quantity} {item.unit || ''}
                        </td>

                        <td>{formatDate(item.addedAt)}</td>

                        <td>{formatDate(item.expiryDate)}</td>

                        <td>
                          <span className={`status-badge ${status}`}>
                            {STATUS_LABELS[status]}
                          </span>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </aside>
    </div>
  )
}

export default UserInventoryDrawer
