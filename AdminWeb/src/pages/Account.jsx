import { User, Mail, ShieldCheck, LogOut } from 'lucide-react'
import { useAuth } from '../context/useAuth'
import './Account.css'

function Account() {
  const { admin, logout } = useAuth()

  // Trang này nằm trong ProtectedRoute nên admin luôn có giá trị,
  // đây chỉ là bước phòng hờ.
  if (!admin) return null

  const initial = admin.fullName.trim().split(' ').pop().charAt(0).toUpperCase()

  return (
    <div className="account-page">
      <div className="account-card">
        <div className="account-top">
          <div className="account-avatar">{initial}</div>
          <h2 className="account-name">{admin.fullName}</h2>
          <span className="account-role">{admin.role}</span>
        </div>

        <div className="account-info">
          <div className="account-row">
            <div className="account-row-icon">
              <User size={18} />
            </div>
            <div>
              <p className="account-row-label">Họ và tên</p>
              <p className="account-row-value">{admin.fullName}</p>
            </div>
          </div>

          <div className="account-row">
            <div className="account-row-icon">
              <Mail size={18} />
            </div>
            <div>
              <p className="account-row-label">Email</p>
              <p className="account-row-value">{admin.email}</p>
            </div>
          </div>

          <div className="account-row">
            <div className="account-row-icon">
              <ShieldCheck size={18} />
            </div>
            <div>
              <p className="account-row-label">Vai trò</p>
              <p className="account-row-value">{admin.role}</p>
            </div>
          </div>
        </div>

        <button type="button" className="account-logout" onClick={logout}>
          <LogOut size={18} />
          <span>Đăng xuất</span>
        </button>
      </div>
    </div>
  )
}

export default Account