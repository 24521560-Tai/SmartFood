import { NavLink } from 'react-router-dom'
import { Leaf, LogOut } from 'lucide-react'
import { menuItems } from '../config/menu'
import { useAuth } from '../context/useAuth'
import './Sidebar.css'

function Sidebar() {
  const { logout } = useAuth()

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <div className="sidebar-logo-icon">
          <Leaf size={22} />
        </div>
        <span className="sidebar-logo-text">SmartFood</span>
      </div>

      <nav className="sidebar-nav">
        {menuItems.map((item) => {
          const Icon = item.icon
          return (
            <NavLink
              key={item.path}
              to={item.path}
              end={item.path === '/'}
              className={({ isActive }) =>
                isActive ? 'sidebar-link active' : 'sidebar-link'
              }
            >
              <Icon size={20} />
              <span>{item.label}</span>
            </NavLink>
          )
        })}
      </nav>

      {/* Đăng xuất: xóa trạng thái đăng nhập, ProtectedRoute sẽ tự chuyển về /login */}
      <button className="sidebar-logout" type="button" onClick={logout}>
        <LogOut size={20} />
        <span>Đăng xuất</span>
      </button>
    </aside>
  )
}

export default Sidebar