
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MyAPI.Database;

namespace MyAPI.Controllers
{
    [ApiController]
    [Route("api/admin/dashboard")]
    [Authorize(Roles = "Admin")]
    public class AdminDashboardController : ControllerBase
    {
        private readonly MyDBContext _context;

        public AdminDashboardController(MyDBContext context)
        {
            _context = context;
        }

        [HttpGet]
        public async Task<IActionResult> GetDashboard()
        {
            // 1. Tổng số người dùng
            var totalUsers = await _context.Users
                .CountAsync();

            // 2. Tổng số danh mục
            var totalCategories = await _context.Categories
                .CountAsync();

            // 3. Tổng số bản ghi trong kho thực phẩm
            var totalInventoryItems = await _context.FoodItems
                .CountAsync();

            // 4. Tăng trưởng người dùng:
            // Tổng số tài khoản tích lũy đến cuối mỗi tháng,
            // trong 6 tháng gần nhất, bao gồm tháng hiện tại.
            var now = DateTime.Now;
            var currentMonth = new DateTime(now.Year, now.Month, 1);
            var firstMonth = currentMonth.AddMonths(-5);

            var usersInPeriod = await _context.Users
                .AsNoTracking()
                .Where(u => u.CreatedAt < currentMonth.AddMonths(1))
                .Select(u => u.CreatedAt)
                .ToListAsync();

            var userGrowth = Enumerable.Range(0, 6)
                .Select(i =>
                {
                    var month = firstMonth.AddMonths(i);
                    var nextMonth = month.AddMonths(1);

                    var cumulativeUsers = usersInPeriod.Count(
                        createdAt => createdAt < nextMonth
                    );

                    return new
                    {
                        month = month.ToString("MM/yyyy"),
                        users = cumulativeUsers
                    };
                })
                .ToList();

            // 5. Phân bố FoodItems theo danh mục.
            // Ưu tiên CustomCategoryId, nếu không có
            // thì lấy Food.CategoryId.
            var categoryDistribution = await _context.FoodItems
                .AsNoTracking()
                .Select(fi => new
                {
                    CategoryId = fi.CustomCategoryId
                        ?? (fi.Food != null
                            ? (int?)fi.Food.CategoryId
                            : null)
                })
                .GroupBy(x => x.CategoryId)
                .Select(g => new
                {
                    CategoryId = g.Key,
                    Count = g.Count()
                })
                .ToListAsync();

            var categoryNames = await _context.Categories
                .AsNoTracking()
                .ToDictionaryAsync(c => c.Id, c => c.Name);

            var foodDistribution = categoryDistribution
                .Select(item => new
                {
                    name = item.CategoryId.HasValue
                        && categoryNames.TryGetValue(
                            item.CategoryId.Value,
                            out var categoryName)
                                ? categoryName
                                : "Khác",

                    value = item.Count
                })
                .GroupBy(item => item.name)
                .Select(g => new
                {
                    name = g.Key,
                    value = g.Sum(x => x.value)
                })
                .OrderByDescending(x => x.value)
                .ToList();

            return Ok(new
            {
                totalUsers,
                totalCategories,
                totalInventoryItems,
                userGrowth,
                foodDistribution
            });
        }
    }
}
