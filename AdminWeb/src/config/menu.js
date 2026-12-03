import { LayoutDashboard, Users, Apple, Tags } from 'lucide-react'

// Danh sách mục menu: Sidebar dùng "label" và "icon", Header dùng "title".
export const menuItems = [
  { path: '/', label: 'Dashboard', title: 'Dashboard', icon: LayoutDashboard },
  {
    path: '/users',
    label: 'Người dùng và kho thực phẩm',
    title: 'Người dùng và kho thực phẩm người dùng',
    icon: Users,
  },
  { path: '/foods', label: 'Thực phẩm', title: 'Quản lý thực phẩm', icon: Apple },
  { path: '/categories', label: 'Danh mục', title: 'Quản lý danh mục', icon: Tags },
]

export const accountPage = { path: '/account', title: 'Thông tin tài khoản' }