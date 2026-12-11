using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MyAPI.Database;
using MyAPI.DTOs;
using MyAPI.Model;

namespace MyAPI.Controllers
{
    [ApiController]
    [Route("api/admin/foods")]
    [Authorize(Roles = "Admin")]
    public class AdminFoodsController : ControllerBase
    {
        private readonly MyDBContext _context;

        public AdminFoodsController(MyDBContext context)
        {
            _context = context;
        }

        // GET: api/admin/foods
        [HttpGet]
        public async Task<IActionResult> GetAllFoods()
        {
            var foods = await _context.Foods
                .AsNoTracking()
                .OrderBy(f => f.Name)
                .Select(f => new
                {
                    id = f.Id,
                    barcode = f.Barcode,
                    name = f.Name,
                    brand = f.Brand,
                    categoryId = f.CategoryId,
                    categoryName = f.Category.Name,
                    imageUrl = f.ImageUrl,
                    imageSource = f.ImageSource,
                    createdAt = f.CreatedAt
                })
                .ToListAsync();

            return Ok(foods);
        }

        // POST: api/admin/foods
        [HttpPost]
        public async Task<IActionResult> AddFood(
            [FromBody] AdminFood request)
        {
            // 1. Kiểm tra barcode đã tồn tại chưa
            var barcodeExists = await _context.Foods
                .AnyAsync(f => f.Barcode == request.Barcode.Trim());

            if (barcodeExists)
            {
                return Conflict("Barcode này đã tồn tại.");
            }

            // 2. Kiểm tra danh mục
            var categoryExists = await _context.Categories
                .AnyAsync(c => c.Id == request.CategoryId);

            if (!categoryExists)
            {
                return BadRequest("Danh mục không hợp lệ.");
            }

            // 3. Tạo Food mới
            var food = new Food
            {
                Barcode = request.Barcode.Trim(),
                Name = request.Name.Trim(),
                Brand = string.IsNullOrWhiteSpace(request.Brand)
                    ? null
                    : request.Brand.Trim(),
                CategoryId = request.CategoryId,
                ImageUrl = string.IsNullOrWhiteSpace(request.ImageUrl)
                    ? null
                    : request.ImageUrl.Trim(),
                ImageSource = string.IsNullOrWhiteSpace(request.ImageSource)
                    ? null
                    : request.ImageSource.Trim(),
                CreatedAt = DateTime.Now
            };

            // 4. Lưu database
            _context.Foods.Add(food);
            await _context.SaveChangesAsync();

            // 5. Trả kết quả
            return CreatedAtAction(
                nameof(GetAllFoods),
                new
                {
                    id = food.Id
                },
                new
                {
                    message = "Thêm thực phẩm thành công.",
                    id = food.Id,
                    barcode = food.Barcode,
                    name = food.Name,
                    brand = food.Brand,
                    categoryId = food.CategoryId,
                    imageUrl = food.ImageUrl,
                    imageSource = food.ImageSource
                });
        }
        // PUT: api/admin/foods/{id}
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateFood(
            int id,
            [FromBody] AdminFood request)
        {
            // 1. Tìm thực phẩm
            var food = await _context.Foods
                .FirstOrDefaultAsync(f => f.Id == id);

            if (food == null)
            {
                return NotFound("Không tìm thấy thực phẩm.");
            }

            // 2. Kiểm tra barcode trùng với thực phẩm khác
            var barcodeExists = await _context.Foods
                .AnyAsync(f =>
                    f.Barcode == request.Barcode.Trim() &&
                    f.Id != id);

            if (barcodeExists)
            {
                return Conflict("Barcode này đã được sử dụng.");
            }

            // 3. Kiểm tra danh mục
            var categoryExists = await _context.Categories
                .AnyAsync(c => c.Id == request.CategoryId);

            if (!categoryExists)
            {
                return BadRequest("Danh mục không hợp lệ.");
            }

            // 4. Cập nhật thông tin
            food.Barcode = request.Barcode.Trim();
            food.Name = request.Name.Trim();

            food.Brand = string.IsNullOrWhiteSpace(request.Brand)
                ? null
                : request.Brand.Trim();

            food.CategoryId = request.CategoryId;

            food.ImageUrl = string.IsNullOrWhiteSpace(request.ImageUrl)
                ? null
                : request.ImageUrl.Trim();

            food.ImageSource = string.IsNullOrWhiteSpace(request.ImageSource)
                ? null
                : request.ImageSource.Trim();

            // 5. Lưu database
            await _context.SaveChangesAsync();

            return Ok(new
            {
                message = "Cập nhật thực phẩm thành công.",
                id = food.Id,
                barcode = food.Barcode,
                name = food.Name,
                brand = food.Brand,
                categoryId = food.CategoryId,
                imageUrl = food.ImageUrl,
                imageSource = food.ImageSource
            });
        }


        // DELETE: api/admin/foods/{id}
        [HttpDelete("{id:int}")]
        public async Task<IActionResult> DeleteFood(int id)
        {
            await using var transaction =
                await _context.Database.BeginTransactionAsync();

            try
            {
                // 1. Tìm thực phẩm cần xóa
                var food = await _context.Foods
                    .FirstOrDefaultAsync(f => f.Id == id);

                if (food == null)
                {
                    return NotFound("Không tìm thấy thực phẩm.");
                }

                // 2. Xóa tất cả thực phẩm trong kho người dùng
                // có liên kết với Food đang xóa
                var deletedFoodItemCount = await _context.FoodItems
                    .Where(fi => fi.FoodId == id)
                    .ExecuteDeleteAsync();

                // 3. Xóa thực phẩm gốc
                _context.Foods.Remove(food);

                await _context.SaveChangesAsync();

                // 4. Xác nhận transaction
                await transaction.CommitAsync();

                return Ok(new
                {
                    message = "Xóa thực phẩm thành công.",
                    foodId = id,
                    foodName = food.Name,
                    deletedFoodItemCount
                });
            }
            catch (DbUpdateException)
            {
                await transaction.RollbackAsync();

                return Conflict(
                    "Không thể xóa thực phẩm do dữ liệu đang được sử dụng ở nơi khác."
                );
            }
            catch
            {
                await transaction.RollbackAsync();
                throw;
            }
        }

    }
}