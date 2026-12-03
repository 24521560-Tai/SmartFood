import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthProvider'
import ProtectedRoute from './components/ProtectedRoute'
import AdminLayout from './layouts/AdminLayout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Users from './pages/Users'
import Foods from './pages/Foods'
import Categories from './pages/Categories'
import Account from './pages/Account'

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Trang công khai */}
          <Route path="/login" element={<Login />} />

          {/* Các trang cần đăng nhập mới vào được */}
          <Route element={<ProtectedRoute />}>
            <Route path="/" element={<AdminLayout />}>
              <Route index element={<Dashboard />} />
              <Route path="users" element={<Users />} />
              <Route path="foods" element={<Foods />} />
              <Route path="categories" element={<Categories />} />
              <Route path="account" element={<Account />} />
            </Route>
          </Route>

          {/* Địa chỉ không tồn tại thì đưa về trang chủ */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App