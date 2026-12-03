import { useEffect } from 'react'
import { Trash2 } from 'lucide-react'
import './ConfirmDialog.css'

function ConfirmDialog({ title, message, confirmText = 'Xóa', onConfirm, onCancel }) {
  // Nhấn phím Esc để đóng hộp thoại
  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') onCancel()
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [onCancel])

  return (
    <div className="dialog-overlay" onClick={onCancel}>
      {/* stopPropagation: bấm vào bên trong hộp thoại thì không bị đóng */}
      <div className="dialog" onClick={(event) => event.stopPropagation()}>
        <div className="dialog-icon">
          <Trash2 size={26} />
        </div>
        <h2 className="dialog-title">{title}</h2>
        <p className="dialog-message">{message}</p>

        <div className="dialog-actions">
          <button type="button" className="dialog-btn cancel" onClick={onCancel}>
            Hủy
          </button>
          <button type="button" className="dialog-btn danger" onClick={onConfirm}>
            {confirmText}
          </button>
        </div>
      </div>
    </div>
  )
}

export default ConfirmDialog