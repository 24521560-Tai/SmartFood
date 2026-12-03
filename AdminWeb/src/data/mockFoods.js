// DỮ LIỆU MẪU - danh sách thực phẩm giả để dựng giao diện.
// Các trường (field) và mã vạch bên dưới chỉ là dữ liệu tạm, sẽ được điều chỉnh
// theo dữ liệu thật của backend ở giai đoạn kiểm tra API.
// imageUrl để trống thì giao diện sẽ hiện ô giữ chỗ thay cho ảnh.

export const mockFoods = [
  { id: 1, name: 'Sữa tươi tiệt trùng 100% 1L', brand: 'Vinamilk', barcode: '8934673101015', category: 'Sữa & sản phẩm từ sữa', imageUrl: '', isActive: true, createdAt: '2026-07-05' },
  { id: 2, name: 'Sữa tươi TH true MILK 180ml', brand: 'TH True Milk', barcode: '8936036021012', category: 'Sữa & sản phẩm từ sữa', imageUrl: '', isActive: true, createdAt: '2026-07-05' },
  { id: 3, name: 'Cà rốt Đà Lạt', brand: '', barcode: '8930000010011', category: 'Rau củ', imageUrl: '', isActive: true, createdAt: '2026-07-18' },
  { id: 4, name: 'Cải xanh', brand: '', barcode: '8930000010028', category: 'Rau củ', imageUrl: '', isActive: true, createdAt: '2026-07-18' },
  { id: 5, name: 'Chuối già', brand: '', barcode: '8930000020010', category: 'Trái cây', imageUrl: '', isActive: true, createdAt: '2026-08-02' },
  { id: 6, name: 'Táo Fuji nhập khẩu', brand: '', barcode: '8930000020027', category: 'Trái cây', imageUrl: '', isActive: true, createdAt: '2026-08-02' },
  { id: 7, name: 'Ức gà phi lê 500g', brand: 'CP Foods', barcode: '8934710101018', category: 'Thịt', imageUrl: '', isActive: true, createdAt: '2026-08-14' },
  { id: 8, name: 'Thịt ba rọi heo 500g', brand: 'Vissan', barcode: '8934572111013', category: 'Thịt', imageUrl: '', isActive: true, createdAt: '2026-08-14' },
  { id: 9, name: 'Cá basa phi lê đông lạnh', brand: '', barcode: '8930000040018', category: 'Hải sản', imageUrl: '', isActive: true, createdAt: '2026-09-01' },
  { id: 10, name: 'Tôm sú đông lạnh 500g', brand: 'Sagiri', barcode: '8935024140013', category: 'Hải sản', imageUrl: '', isActive: false, createdAt: '2026-09-01' },
  { id: 11, name: 'Nước ngọt Coca-Cola 330ml', brand: 'Coca-Cola', barcode: '8934588012013', category: 'Đồ uống', imageUrl: '', isActive: true, createdAt: '2026-09-20' },
  { id: 12, name: 'Gạo ST25 5kg', brand: '', barcode: '8930000060016', category: 'Đồ khô', imageUrl: '', isActive: true, createdAt: '2026-10-03' },
  { id: 13, name: 'Nước mắm Nam Ngư 500ml', brand: 'Masan', barcode: '8934804020014', category: 'Gia vị', imageUrl: '', isActive: true, createdAt: '2026-10-10' },
  { id: 14, name: 'Bánh quy Oreo 137g', brand: 'Oreo', barcode: '8934684030010', category: 'Bánh kẹo', imageUrl: '', isActive: false, createdAt: '2026-11-08' },
]