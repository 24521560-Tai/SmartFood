
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MyAPI.Database;

namespace MyAPI.Controllers
{
    [ApiController]
    [Route("api/admin/categories")]
    [Authorize(Roles = "Admin")]
    public class AdminCategoriesController : ControllerBase
    {
        private readonly MyDBContext _context;

        public AdminCategoriesController(MyDBContext context)
        {
            _context = context;
        }

        // GET: api/admin/categories
        [HttpGet]
        public async Task<IActionResult> GetCategories()
        {
            // 1. Đếm số FoodItems thuộc từng danh mục
            // Ưu tiên CustomCategoryId đối với thực phẩm nhập thủ công.
            // Nếu không có thì lấy CategoryId từ Food.
            var categoryCounts = await _context.FoodItems
                .AsNoTracking()
                .Select(fi => new
                {
                    CategoryId = fi.CustomCategoryId
                        ?? (fi.Food != null
                            ? (int?)fi.Food.CategoryId
                            : null)
                })
                .Where(x => x.CategoryId != null)
                .GroupBy(x => x.CategoryId)
                .Select(g => new
                {
                    CategoryId = g.Key!.Value,
                    FoodCount = g.Count()
                })
                .ToListAsync();

            // 2. Chuyển kết quả đếm thành Dictionary
            var countDictionary = categoryCounts
                .ToDictionary(
                    x => x.CategoryId,
                    x => x.FoodCount
                );

            // 3. Lấy toàn bộ danh mục
            // Bao gồm cả danh mục chưa có thực phẩm.
            var categories = await _context.Categories
                .AsNoTracking()
                .OrderBy(c => c.Id)
                .Select(c => new
                {
                    id = c.Id,
                    name = c.Name
                })
                .ToListAsync();

            // 4. Tính tổng số thực phẩm
            var totalFoods = categoryCounts.Sum(x => x.FoodCount);

            // 5. Ghép thông tin và tính tỷ lệ
            var result = categories.Select(category =>
            {
                int foodCount = countDictionary.GetValueOrDefault(
                    category.id,
                    0
                );

                double percentage = totalFoods > 0
                    ? Math.Round(foodCount * 100.0 / totalFoods, 1)
                    : 0;

                return new
                {
                    id = category.id,
                    name = category.name,
                    foodCount = foodCount,
                    percentage = percentage
                };
            });

            return Ok(result);
        }
    }
}
