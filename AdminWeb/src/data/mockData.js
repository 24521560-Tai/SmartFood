// DỮ LIỆU MẪU - chỉ dùng tạm để dựng giao diện.
// Ở giai đoạn kết nối API, dữ liệu này sẽ được thay bằng dữ liệu thật từ backend.

// Danh sách 10 danh mục thực phẩm của SmartFood
export const categoryNames = [
  'Rau củ',
  'Trái cây',
  'Thịt',
  'Hải sản',
  'Sữa & sản phẩm từ sữa',
  'Đồ uống',
  'Đồ khô',
  'Gia vị',
  'Bánh kẹo',
  'Khác',
]

export const dashboardStats = [
  {
    key: 'users',
    label: 'Tổng người dùng',
    value: 1284,
    trend: 12.5,
    trendText: 'so với tháng trước',
  },
  {
    key: 'foods',
    label: 'Tổng thực phẩm',
    value: 856,
    trend: 4.2,
    trendText: 'so với tháng trước',
  },
  {
    key: 'categories',
    label: 'Tổng danh mục',
    value: categoryNames.length,
    trend: 0,
    trendText: 'không thay đổi',
  },
  {
    key: 'inventory',
    label: 'Bản ghi trong kho người dùng',
    value: 3920,
    trend: 8.7,
    trendText: 'so với tháng trước',
  },
]

// Tổng số người dùng tích lũy theo từng tháng (biểu đồ đường)
export const userGrowth = [
  { month: 'T7', users: 720 },
  { month: 'T8', users: 840 },
  { month: 'T9', users: 960 },
  { month: 'T10', users: 1040 },
  { month: 'T11', users: 1150 },
  { month: 'T12', users: 1284 },
]

// Số lượng thực phẩm theo danh mục (biểu đồ tròn). Tổng = 856.
export const foodDistribution = [
  { name: 'Rau củ', value: 190 },
  { name: 'Trái cây', value: 160 },
  { name: 'Thịt', value: 110 },
  { name: 'Hải sản', value: 70 },
  { name: 'Sữa & sản phẩm từ sữa', value: 85 },
  { name: 'Đồ uống', value: 60 },
  { name: 'Đồ khô', value: 80 },
  { name: 'Gia vị', value: 55 },
  { name: 'Bánh kẹo', value: 36 },
  { name: 'Khác', value: 10 },
]