
import { Link, useLocation } from 'react-router-dom'
import { menuItems, accountPage } from '../config/menu'
import { useAuth } from '../context/useAuth'
import './Header.css'

function Header() {
  const location = useLocation()
  const { admin } = useAuth()

  // Tìm tiêu đề trang theo đường dẫn hiện tại
  const allPages = [...menuItems, accountPage]
  const currentPage = allPages.find(
    (page) => page.path === location.pathname
  )
  const title = currentPage ? currentPage.title : 'SmartFood Admin'

  // Thông tin quản trị viên đang đăng nhập
  const adminName = admin?.fullName || 'Admin'
  const adminInitial = adminName.trim().split(' ').pop().charAt(0).toUpperCase()

  return (
    <header className="header">
      <h1 className="header-title">{title}</h1>

      <div className="header-right">
        <Link to="/account" className="header-user">
          <div className="header-avatar">{adminInitial}</div>

          <div className="header-user-info">
            <span className="header-user-name">{adminName}</span>
            <span className="header-user-role">Quản trị viên</span>
          </div>
        </Link>
      </div>
    </header>
  )
}

export default Header
