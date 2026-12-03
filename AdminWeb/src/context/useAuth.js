import { useContext } from 'react'
import { AuthContext } from './authContext'

// Cách ngắn gọn để component lấy thông tin đăng nhập:
// const { admin, login, logout } = useAuth()
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth phải được dùng bên trong AuthProvider')
  }
  return context
}