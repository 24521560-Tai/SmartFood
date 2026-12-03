import { useState } from 'react'
import { AuthContext } from './authContext'

const STORAGE_KEY = 'smartfood_admin'

// TÀI KHOẢN MẪU - chỉ dùng tạm để dựng giao diện.
// Ở giai đoạn kết nối API, phần này sẽ bị xóa và thay bằng đăng nhập qua backend.
const DEMO_ACCOUNT = {
  email: 'admin@smartfood.vn',
  password: 'admin123',
  fullName: 'Admin SmartFood',
  role: 'Admin',
}

// Đọc thông tin đăng nhập đã lưu (nếu có) khi mở lại trang
function readSavedAdmin() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [admin, setAdmin] = useState(readSavedAdmin)

  // Giả lập việc gọi API đăng nhập (chờ khoảng 0,6 giây)
  async function login(email, password) {
    await new Promise((resolve) => setTimeout(resolve, 600))

    const isValid =
      email.trim().toLowerCase() === DEMO_ACCOUNT.email && password === DEMO_ACCOUNT.password

    if (!isValid) {
      return { ok: false, message: 'Email hoặc mật khẩu không đúng.' }
    }

    // Chỉ lưu thông tin hiển thị, KHÔNG lưu mật khẩu
    const info = {
      email: DEMO_ACCOUNT.email,
      fullName: DEMO_ACCOUNT.fullName,
      role: DEMO_ACCOUNT.role,
    }
    localStorage.setItem(STORAGE_KEY, JSON.stringify(info))
    setAdmin(info)
    return { ok: true }
  }

  function logout() {
    localStorage.removeItem(STORAGE_KEY)
    setAdmin(null)
  }

  return (
    <AuthContext.Provider value={{ admin, isAuthenticated: Boolean(admin), login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}