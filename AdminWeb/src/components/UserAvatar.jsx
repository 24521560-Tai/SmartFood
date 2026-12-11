
import {
  useState
} from 'react'

import api from '../services/api'

import avatarCarrot from '../assets/avatars/avatar_carrot.png'
import avatarBroccoli from '../assets/avatars/avatar_broccoli.png'
import avatarTomato from '../assets/avatars/avatar_tomato.png'
import avatarCabbage from '../assets/avatars/avatar_cabbage.png'
import avatarCorn from '../assets/avatars/avatar_corn.png'
import avatarAvocado from '../assets/avatars/avatar_avocado.png'
import avatarOrange from '../assets/avatars/avatar_orange.png'
import avatarChili from '../assets/avatars/avatar_chili.png'

import './UserAvatar.css'

const PRESET_AVATARS = {
  avatar_carrot: avatarCarrot,
  avatar_broccoli: avatarBroccoli,
  avatar_tomato: avatarTomato,
  avatar_cabbage: avatarCabbage,
  avatar_corn: avatarCorn,
  avatar_avocado: avatarAvocado,
  avatar_orange: avatarOrange,
  avatar_chili: avatarChili,
}

function getInitial(username) {
  if (!username) return '?'

  return username.trim().split(' ').pop().charAt(0).toUpperCase()
}

function getAvatarUrl(avatar) {
  if (!avatar) return null

  // Avatar mặc định
  if (PRESET_AVATARS[avatar]) {
    return PRESET_AVATARS[avatar]
  }

  // Avatar người dùng tải lên
  if (avatar.startsWith('/uploads/avatars/')) {
    const baseUrl = api.defaults.baseURL || window.location.origin
    return `${baseUrl.replace(/\/$/, '')}${avatar}`
  }

  // Hỗ trợ trường hợp Backend trả về URL đầy đủ
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    return avatar
  }

  return null
}

function UserAvatar({ avatar, username, className = '' }) {
  const [imageError, setImageError] = useState(false)

  const avatarUrl = getAvatarUrl(avatar)

  return (
    <div className={`users-avatar ${className}`}>
      {avatarUrl && !imageError ? (
        <img
          src={avatarUrl}
          alt={`Avatar của ${username || 'người dùng'}`}
          onError={() => setImageError(true)}
        />
      ) : (
        getInitial(username)
      )}
    </div>
  )
}

export default UserAvatar
