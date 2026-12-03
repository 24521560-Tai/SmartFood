import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

// Chưa đăng nhập thì chuyển về trang /login, đã đăng nhập thì cho vào bên trong
function ProtectedRoute() {
  const { isAuthenticated } = useAuth()
  return isAuthenticated ? <Outlet /> : <Navigate to="/login" replace />
}

export default ProtectedRoute