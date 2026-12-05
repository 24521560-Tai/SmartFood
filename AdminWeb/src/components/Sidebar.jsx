
import { NavLink } from 'react-router-dom'
import { LogOut } from 'lucide-react'
import { menuItems } from '../config/menu'
import { useAuth } from '../context/useAuth'
import logo from '../assets/smartfood-logo.webp'
import './Sidebar.css'

function Sidebar() {
  const { logout } = useAuth()

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <img
          src={logo}
          alt="SmartFood Logo"
          className="sidebar-logo-image"
        />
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

    </aside>
  )
}

export default Sidebar
