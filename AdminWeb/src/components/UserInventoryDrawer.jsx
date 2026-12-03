import { useEffect } from 'react'
import { X, Apple } from 'lucide-react'
import './UserInventoryDrawer.css'

const STATUS_LABELS = {
  fresh: 'Còn hạn',
  expiring: 'Sắp hết hạn',
  expired: 'Đã hết hạn',
}

function formatDate(dateString) {
  return new Date(dateString).toLocaleDateString('vi-VN')
}

function UserInventoryDrawer({ user, items, onClose }) {
  // Nhấn phím Esc để đóng drawer
  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onClose])

  return (
    <div className="drawer-overlay" onClick={onClose}>
      {/* stopPropagation: bấm vào bên trong drawer thì không bị đóng */}
      <aside className="drawer" onClick={(event) => event.stopPropagation()}>
        <div className="drawer-header">
          <div className="drawer-user">
            <div className="drawer-avatar">
              {user.fullName.trim().split(' ').pop().charAt(0).toUpperCase()}
            </div>
            <div>
              <h2 className="drawer-user-name">{user.fullName}</h2>
              <p className="drawer-user-email">{user.email}</p>
            </div>
          </div>
          <button type="button" className="drawer-close" onClick={onClose} aria-label="Đóng">
            <X size={20} />
          </button>
        </div>

        <div className="drawer-body">
          <h3 className="drawer-section-title">Kho thực phẩm ({items.length})</h3>

          {items.length === 0 ? (
            <div className="drawer-empty">Người dùng này chưa có thực phẩm nào trong kho.</div>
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
                  {items.map((item) => (
                    <tr key={item.id}>
                      <td>
                        {item.imageUrl ? (
                          <img className="drawer-image" src={item.imageUrl} alt={item.name} />
                        ) : (
                          <div className="drawer-image placeholder">
                            <Apple size={18} />
                          </div>
                        )}
                      </td>
                      <td className="drawer-item-name">{item.name}</td>
                      <td>
                        <span className="drawer-category">{item.category}</span>
                      </td>
                      <td>
                        {item.quantity} {item.unit}
                      </td>
                      <td>{formatDate(item.addedAt)}</td>
                      <td>{formatDate(item.expiryDate)}</td>
                      <td>
                        <span className={`status-badge ${item.status}`}>
                          {STATUS_LABELS[item.status]}
                        </span>
                      </td>
                    </tr>
                  ))}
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