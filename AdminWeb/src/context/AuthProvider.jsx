
import { useState } from 'react'
import { AuthContext } from './authContext'
import api from '../services/api'

const STORAGE_KEY = 'smartfood_admin'
const TOKEN_KEY = 'smartfood_admin_token'

// Đọc thông tin admin đã đăng nhập trước đó
function readSavedAdmin() {
  try {
    const token = localStorage.getItem(TOKEN_KEY)
    const raw = localStorage.getItem(STORAGE_KEY)

    if (!token || !raw) return null

    return JSON.parse(raw)
  } catch {
    return null
  }
}

// Đọc nội dung payload trong JWT
function decodeJwtPayload(token) {
  const base64 = token.split('.')[1]
    .replace(/-/g, '+')
    .replace(/_/g, '/')

  const padded = base64.padEnd(
    base64.length + ((4 - (base64.length % 4)) % 4),
    '='
  )

  const bytes = Uint8Array.from(
    atob(padded),
    (char) => char.charCodeAt(0)
  )

  return JSON.parse(new TextDecoder().decode(bytes))
}

export function AuthProvider({ children }) {
  const [admin, setAdmin] = useState(readSavedAdmin)

  // Đăng nhập bằng Backend ASP.NET Core
  async function login(email, password) {
    try {
      const response = await api.post('/api/Auth/login', {
        email: email.trim(),
        password,
      })

      const data = response.data

      if (!data.token) {
        return {
          ok: false,
          message: 'Backend không trả về JWT Token.',
        }
      }

      // Đọc quyền từ JWT
      const payload = decodeJwtPayload(data.token)

      const role =
        payload['http://schemas.microsoft.com/ws/2008/06/identity/claims/role'] ||
        payload.role ||
        payload.Role

      // Chỉ cho phép tài khoản Admin
      if (
        !role ||
        (Array.isArray(role)
          ? !role.some((item) => item.toLowerCase() === 'admin')
          : role.toLowerCase() !== 'admin')
      ) {
        localStorage.removeItem(TOKEN_KEY)
        localStorage.removeItem(STORAGE_KEY)

        return {
          ok: false,
          message: 'Tài khoản này không có quyền truy cập trang quản trị.',
        }
      }

      // Lưu JWT và thông tin admin
      const info = {
        email: data.email || email.trim(),
        fullName: data.username || 'Admin SmartFood',
        role: 'Admin',
      }

      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(STORAGE_KEY, JSON.stringify(info))

      setAdmin(info)

      return { ok: true }
    } catch (error) {
      console.error('Lỗi đăng nhập:', error)

      const errorData = error.response?.data

      return {
        ok: false,
        message:
          typeof errorData === 'string'
            ? errorData
            : errorData?.message || 'Không thể kết nối đến máy chủ. Vui lòng thử lại.',
      }
    }
  }

  // Đăng xuất
  function logout() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(STORAGE_KEY)
    setAdmin(null)
  }

  return (
    <AuthContext.Provider
      value={{
        admin,
        isAuthenticated: Boolean(admin),
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}
