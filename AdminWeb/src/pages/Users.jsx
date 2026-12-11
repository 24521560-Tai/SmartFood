
import { useEffect, useState } from 'react'
import { Search, Trash2 } from 'lucide-react'
import api from '../services/api'
import UserInventoryDrawer from '../components/UserInventoryDrawer'
import './Users.css'
import UserAvatar from '../components/UserAvatar'

function getInitial(username) {
  if (!username) return '?'

  return username.trim().split(' ').pop().charAt(0).toUpperCase()
}

function Users() {
  const [users, setUsers] = useState([])
  const [keyword, setKeyword] = useState('')
  const [roleFilter, setRoleFilter] = useState('all')

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [deleteError, setDeleteError] = useState('')
  const [deletingUserId, setDeletingUserId] = useState(null)

  const [selectedUser, setSelectedUser] = useState(null)
  const [inventory, setInventory] = useState([])
  const [inventoryLoading, setInventoryLoading] = useState(false)
  const [inventoryError, setInventoryError] = useState('')

  // Lấy danh sách người dùng từ Backend
  useEffect(() => {
    async function fetchUsers() {
      try {
        setLoading(true)
        setError('')

        const response = await api.get('/api/admin/users')
        setUsers(response.data)
      } catch (err) {
        console.error('Lỗi lấy danh sách người dùng:', err)

        if (err.response?.status === 401) {
          setError('Phiên đăng nhập không hợp lệ hoặc đã hết hạn.')
        } else if (err.response?.status === 403) {
          setError('Tài khoản hiện tại không có quyền Admin.')
        } else {
          setError('Không thể tải danh sách người dùng. Vui lòng thử lại.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchUsers()
  }, [])

  // Tìm kiếm và lọc vai trò
  const filteredUsers = users.filter((user) => {
    const text = keyword.trim().toLowerCase()

    const matchKeyword =
      (user.username || '').toLowerCase().includes(text) ||
      (user.email || '').toLowerCase().includes(text)

    const matchRole =
      roleFilter === 'all' || user.role === roleFilter

    return matchKeyword && matchRole
  })

  // Mở drawer và tải kho thực phẩm của người dùng
  async function handleSelectUser(user) {
    setSelectedUser(user)
    setInventory([])
    setInventoryError('')

    try {
      setInventoryLoading(true)

      const response = await api.get(
        `/api/admin/users/${user.id}/food-items`
      )

      setInventory(response.data)
    } catch (err) {
      console.error('Lỗi lấy kho thực phẩm:', err)
      setInventoryError(
        'Không thể tải kho thực phẩm của người dùng này.'
      )
    } finally {
      setInventoryLoading(false)
    }
  }

  // Xóa người dùng
  async function handleDeleteUser(event, user) {
    event.stopPropagation()
    setDeleteError('')

    const confirmed = window.confirm(
      `Bạn có chắc chắn muốn xóa người dùng này?\n\n` +
      `Tên: ${user.username || 'Chưa có tên'}\n` +
      `Email: ${user.email}\n\n` +
      `Toàn bộ thực phẩm trong kho của người dùng cũng sẽ bị xóa.`
    )

    if (!confirmed) return

    try {
      setDeletingUserId(user.id)

      await api.delete(`/api/admin/users/${user.id}`)

      // Cập nhật danh sách sau khi xóa thành công
      setUsers((currentUsers) =>
        currentUsers.filter((item) => item.id !== user.id)
      )

      // Nếu đang mở kho thực phẩm của người vừa bị xóa thì đóng drawer
      if (selectedUser?.id === user.id) {
        setSelectedUser(null)
        setInventory([])
      }
    } catch (err) {
      console.error('Lỗi xóa người dùng:', err)

      const status = err.response?.status

      if (status === 400) {
        setDeleteError(
          err.response?.data || 'Không thể xóa tài khoản này.'
        )
      } else if (status === 404) {
        setDeleteError('Người dùng không tồn tại hoặc đã bị xóa.')
      } else if (status === 403) {
        setDeleteError('Bạn không có quyền thực hiện thao tác này.')
      } else {
        setDeleteError(
          err.response?.data ||
          'Không thể xóa người dùng. Vui lòng thử lại.'
        )
      }
    } finally {
      setDeletingUserId(null)
    }
  }

  const formatDate = (dateString) => {
    if (!dateString) return '—'

    const date = new Date(dateString)

    if (Number.isNaN(date.getTime())) return '—'

    return date.toLocaleDateString('vi-VN')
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

      {deleteError && (
        <div className="users-delete-error">
          {deleteError}
        </div>
      )}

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
              {!loading && !error && filteredUsers.map((user) => (
                <tr
                  key={user.id}
                  style={{ cursor: 'pointer' }}
                  title="Bấm để xem kho thực phẩm"
                  onClick={() => handleSelectUser(user)}
                >
                  <td>{user.id}</td>

                  <td>
                    <div className="users-name-cell">
                     <UserAvatar
                      avatar={user.avatar}
                      username={user.username}
                                              />
                      <span className="users-name">
                        {user.username}
                      </span>
                    </div>
                  </td>

                  <td>{user.email}</td>

                  <td>
                    <span
                      className={
                        user.role === 'Admin'
                          ? 'role-badge admin'
                          : 'role-badge'
                      }
                    >
                      {user.role}
                    </span>
                  </td>

                  <td>{formatDate(user.createdAt)}</td>

                  <td>{user.foodItemCount ?? 0}</td>

                  <td>
                    <button
                      type="button"
                      className="users-delete-btn"
                      disabled={deletingUserId === user.id}
                      title="Xóa người dùng"
                      onClick={(event) => handleDeleteUser(event, user)}
                    >
                      <Trash2 size={16} />
                      <span>
                        {deletingUserId === user.id
                          ? 'Đang xóa...'
                          : 'Xóa'}
                      </span>
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {loading && (
          <div className="users-empty">
            Đang tải danh sách người dùng...
          </div>
        )}

        {!loading && error && (
          <div className="users-empty">
            {error}
          </div>
        )}

        {!loading && !error && filteredUsers.length === 0 && (
          <div className="users-empty">
            Không tìm thấy người dùng phù hợp.
          </div>
        )}
      </div>

      {selectedUser && (
        <UserInventoryDrawer
          user={selectedUser}
          items={inventory}
          loading={inventoryLoading}
          error={inventoryError}
          onClose={() => setSelectedUser(null)}
        />
      )}
    </div>
  )
}

export default Users
