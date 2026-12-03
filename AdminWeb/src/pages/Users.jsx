import { useState } from 'react'
import { Search, Trash2 } from 'lucide-react'
import { mockUsers } from '../data/mockUsers'
import { mockInventory } from '../data/mockInventory'
import ConfirmDialog from '../components/ConfirmDialog'
import UserInventoryDrawer from '../components/UserInventoryDrawer'
import './Users.css'

// Lấy danh sách thực phẩm trong kho của một người dùng (không có thì là mảng rỗng)
function getInventory(userId) {
  return mockInventory[userId] || []
}

function Users() {
  const [users, setUsers] = useState(mockUsers)
  const [keyword, setKeyword] = useState('')
  const [roleFilter, setRoleFilter] = useState('all')
  const [userToDelete, setUserToDelete] = useState(null)
  const [selectedUser, setSelectedUser] = useState(null)

  // Danh sách hiển thị = danh sách gốc đã qua tìm kiếm và lọc vai trò
  const filteredUsers = users.filter((user) => {
    const text = keyword.trim().toLowerCase()
    const matchKeyword =
      user.fullName.toLowerCase().includes(text) ||
      user.email.toLowerCase().includes(text)
    const matchRole = roleFilter === 'all' || user.role === roleFilter
    return matchKeyword && matchRole
  })

  function handleConfirmDelete() {
    setUsers((current) => current.filter((user) => user.id !== userToDelete.id))
    setUserToDelete(null)
  }

  function getInitial(fullName) {
    return fullName.trim().split(' ').pop().charAt(0).toUpperCase()
  }

  return (
    <div className="users-page">
      <div className="users-toolbar">
        <div className="users-search">
          <Search size={18} />
          <input
            type="text"
            placeholder="Tìm theo tên hoặc email..."
            value={keyword}
            onChange={(event) => setKeyword(event.target.value)}
          />
        </div>

        <select
          className="users-filter"
          value={roleFilter}
          onChange={(event) => setRoleFilter(event.target.value)}
        >
          <option value="all">Tất cả vai trò</option>
          <option value="Admin">Admin</option>
          <option value="User">User</option>
        </select>

        <span className="users-count">
          Hiển thị {filteredUsers.length} / {users.length} người dùng
        </span>
      </div>

      <div className="users-table-card">
        <div className="users-table-scroll">
          <table className="users-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Người dùng</th>
                <th>Email</th>
                <th>Vai trò</th>
                <th>Ngày tạo</th>
                <th>Thực phẩm trong kho</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filteredUsers.map((user) => (
                <tr
                  key={user.id}
                  style={{ cursor: 'pointer' }}
                  title="Bấm để xem kho thực phẩm"
                  onClick={() => setSelectedUser(user)}
                >
                  <td>{user.id}</td>
                  <td>
                    <div className="users-name-cell">
                      <div className="users-avatar">{getInitial(user.fullName)}</div>
                      <span className="users-name">{user.fullName}</span>
                    </div>
                  </td>
                  <td>{user.email}</td>
                  <td>
                    <span className={user.role === 'Admin' ? 'role-badge admin' : 'role-badge'}>
                      {user.role}
                    </span>
                  </td>
                  <td>{new Date(user.createdAt).toLocaleDateString('vi-VN')}</td>
                  <td>{getInventory(user.id).length}</td>
                  <td>
                    <button
                      type="button"
                      className="users-delete-btn"
                      disabled={user.role === 'Admin'}
                      title={
                        user.role === 'Admin'
                          ? 'Không thể xóa tài khoản Admin'
                          : 'Xóa người dùng'
                      }
                      onClick={(event) => {
                        // Chặn sự kiện nổi lên dòng (tr) để không mở drawer khi bấm Xóa
                        event.stopPropagation()
                        setUserToDelete(user)
                      }}
                    >
                      <Trash2 size={16} />
                      <span>Xóa</span>
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {filteredUsers.length === 0 && (
          <div className="users-empty">Không tìm thấy người dùng phù hợp.</div>
        )}
      </div>

      {userToDelete && (
        <ConfirmDialog
          title="Xóa người dùng?"
          message={`Bạn có chắc muốn xóa "${userToDelete.fullName}" (${userToDelete.email})? Hành động này không thể hoàn tác.`}
          confirmText="Xóa người dùng"
          onConfirm={handleConfirmDelete}
          onCancel={() => setUserToDelete(null)}
        />
      )}

      {selectedUser && (
        <UserInventoryDrawer
          user={selectedUser}
          items={getInventory(selectedUser.id)}
          onClose={() => setSelectedUser(null)}
        />
      )}
    </div>
  )
}

export default Users