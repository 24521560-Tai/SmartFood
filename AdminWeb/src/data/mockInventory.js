// DỮ LIỆU MẪU - kho thực phẩm của từng người dùng (FoodItems).
// Khóa (key) là ID của người dùng, giá trị là danh sách thực phẩm trong kho của người đó.
// Người dùng không có trong danh sách này tức là kho trống.
// status: 'fresh' = còn hạn, 'expiring' = sắp hết hạn, 'expired' = đã hết hạn.
// Các trường (field) chỉ là dự kiến, sẽ điều chỉnh theo backend ở giai đoạn kiểm tra API.

export const mockInventory = {
  2: [
    { id: 101, name: 'Sữa tươi tiệt trùng 100% 1L', category: 'Sữa & sản phẩm từ sữa', quantity: 2, unit: 'hộp', imageUrl: '', addedAt: '2026-11-28', expiryDate: '2026-12-20', status: 'fresh' },
    { id: 102, name: 'Cà rốt Đà Lạt', category: 'Rau củ', quantity: 500, unit: 'g', imageUrl: '', addedAt: '2026-11-29', expiryDate: '2026-12-04', status: 'expiring' },
    { id: 103, name: 'Ức gà phi lê 500g', category: 'Thịt', quantity: 1, unit: 'khay', imageUrl: '', addedAt: '2026-11-25', expiryDate: '2026-11-30', status: 'expired' },
    { id: 104, name: 'Gạo ST25 5kg', category: 'Đồ khô', quantity: 1, unit: 'bao', imageUrl: '', addedAt: '2026-11-10', expiryDate: '2027-05-10', status: 'fresh' },
  ],
  3: [
    { id: 105, name: 'Táo Fuji nhập khẩu', category: 'Trái cây', quantity: 6, unit: 'quả', imageUrl: '', addedAt: '2026-11-30', expiryDate: '2026-12-10', status: 'fresh' },
    { id: 106, name: 'Nước mắm Nam Ngư 500ml', category: 'Gia vị', quantity: 1, unit: 'chai', imageUrl: '', addedAt: '2026-10-15', expiryDate: '2027-10-15', status: 'fresh' },
    { id: 107, name: 'Tôm sú đông lạnh 500g', category: 'Hải sản', quantity: 1, unit: 'gói', imageUrl: '', addedAt: '2026-11-20', expiryDate: '2026-12-03', status: 'expiring' },
  ],
  4: [
    { id: 108, name: 'Sữa tươi TH true MILK 180ml', category: 'Sữa & sản phẩm từ sữa', quantity: 4, unit: 'hộp', imageUrl: '', addedAt: '2026-11-27', expiryDate: '2026-12-15', status: 'fresh' },
    { id: 109, name: 'Chuối già', category: 'Trái cây', quantity: 1, unit: 'nải', imageUrl: '', addedAt: '2026-11-29', expiryDate: '2026-12-03', status: 'expiring' },
    { id: 110, name: 'Cải xanh', category: 'Rau củ', quantity: 300, unit: 'g', imageUrl: '', addedAt: '2026-11-26', expiryDate: '2026-12-01', status: 'expired' },
    { id: 111, name: 'Thịt ba rọi heo 500g', category: 'Thịt', quantity: 1, unit: 'khay', imageUrl: '', addedAt: '2026-12-01', expiryDate: '2026-12-08', status: 'fresh' },
    { id: 112, name: 'Bánh quy Oreo 137g', category: 'Bánh kẹo', quantity: 3, unit: 'gói', imageUrl: '', addedAt: '2026-10-30', expiryDate: '2027-02-28', status: 'fresh' },
    { id: 113, name: 'Nước ngọt Coca-Cola 330ml', category: 'Đồ uống', quantity: 6, unit: 'lon', imageUrl: '', addedAt: '2026-11-15', expiryDate: '2027-03-15', status: 'fresh' },
  ],
  5: [
    { id: 114, name: 'Cá basa phi lê đông lạnh', category: 'Hải sản', quantity: 2, unit: 'gói', imageUrl: '', addedAt: '2026-11-22', expiryDate: '2026-12-30', status: 'fresh' },
    { id: 115, name: 'Gạo ST25 5kg', category: 'Đồ khô', quantity: 1, unit: 'bao', imageUrl: '', addedAt: '2026-11-05', expiryDate: '2027-05-05', status: 'fresh' },
  ],
  6: [
    { id: 116, name: 'Sữa tươi tiệt trùng 100% 1L', category: 'Sữa & sản phẩm từ sữa', quantity: 3, unit: 'hộp', imageUrl: '', addedAt: '2026-11-30', expiryDate: '2026-12-25', status: 'fresh' },
    { id: 117, name: 'Cà rốt Đà Lạt', category: 'Rau củ', quantity: 1, unit: 'kg', imageUrl: '', addedAt: '2026-11-28', expiryDate: '2026-12-12', status: 'fresh' },
    { id: 118, name: 'Chuối già', category: 'Trái cây', quantity: 1, unit: 'nải', imageUrl: '', addedAt: '2026-11-24', expiryDate: '2026-11-29', status: 'expired' },
  ],
  7: [
    { id: 119, name: 'Nước mắm Nam Ngư 500ml', category: 'Gia vị', quantity: 2, unit: 'chai', imageUrl: '', addedAt: '2026-11-18', expiryDate: '2027-11-18', status: 'fresh' },
  ],
  8: [
    { id: 120, name: 'Táo Fuji nhập khẩu', category: 'Trái cây', quantity: 4, unit: 'quả', imageUrl: '', addedAt: '2026-11-29', expiryDate: '2026-12-03', status: 'expiring' },
    { id: 121, name: 'Bánh quy Oreo 137g', category: 'Bánh kẹo', quantity: 2, unit: 'gói', imageUrl: '', addedAt: '2026-11-12', expiryDate: '2027-03-01', status: 'fresh' },
  ],
}