using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MyAPI.Database;
using MyAPI.DTO;
using System.Security.Claims;

namespace MyAPI.Controllers
{
    [ApiController]
    [Route("api/admin/users")]
    [Authorize(Roles = "Admin")]
    public class AdminUsersController : ControllerBase
    {
        private readonly MyDBContext _context;

        public AdminUsersController(MyDBContext context)
        {
            _context = context;
        }

        // GET: api/admin/users
        [HttpGet]
        public async Task<IActionResult> GetUsers()
        {
            var users = await _context.Users
                .AsNoTracking()
                .Select(u => new AdminUserListDto
                {
                    Id = u.Id,
                    Username = u.Username,
                    Email = u.Email,
                    Role = u.Role,
                    Avatar = u.Avatar,
                    CreatedAt = u.CreatedAt,

                    // Đếm số bản ghi FoodItems thuộc người dùng
                    FoodItemCount = _context.FoodItems
                        .Count(fi => fi.UserId == u.Id)
                })
                .OrderByDescending(u => u.CreatedAt)
                .ToListAsync();

            return Ok(users);
        }
        [HttpGet("{userId}/food-items")]
        public async Task<IActionResult> GetUserFoodItems(int userId)
        {
            // Kiểm tra người dùng tồn tại
            var userExists = await _context.Users
                .AnyAsync(u => u.Id == userId);

            if (!userExists)
            {
                return NotFound("Không tìm thấy người dùng.");
            }

            var foodItems = await _context.FoodItems
                .AsNoTracking()
                .Where(fi => fi.UserId == userId)
                .OrderBy(fi => fi.ExpiryDate)
                .ThenByDescending(fi => fi.AddedAt)
                .Select(fi => new
                {
                    id = fi.Id,

                    name = fi.CustomName
                        ?? (fi.Food != null ? fi.Food.Name : null),

                    categoryId = fi.CustomCategoryId
                        ?? (fi.Food != null
                            ? (int?)fi.Food.CategoryId
                            : null),

                    categoryName = fi.CustomCategory != null
                        ? fi.CustomCategory.Name
                        : fi.Food != null
                            ? fi.Food.Category.Name
                            : null,

                    imageUrl = fi.CustomImageUrl
                        ?? (fi.Food != null
                            ? fi.Food.ImageUrl
                            : null),

                    quantity = fi.Quantity,
                    unit = fi.Unit,
                    expiryDate = fi.ExpiryDate,
                    note = fi.Note,
                    addedAt = fi.AddedAt,

                    barcode = fi.Food != null
                        ? fi.Food.Barcode
                        : null
                })
                .ToListAsync();

            return Ok(foodItems);
        }

        // DELETE: api/admin/users/{userId}
        [HttpDelete("{userId}")]
        public async Task<IActionResult> DeleteUser(int userId)
        {
            // Lấy ID của Admin đang đăng nhập từ JWT
            var currentAdminId = User.FindFirstValue(ClaimTypes.NameIdentifier);

            if (!int.TryParse(currentAdminId, out var adminId))
            {
                return Unauthorized("Không xác định được tài khoản quản trị.");
            }

            // Không cho phép Admin tự xóa tài khoản của mình
            if (userId == adminId)
            {
                return BadRequest("Bạn không thể xóa tài khoản đang đăng nhập.");
            }

            // Tìm người dùng cần xóa
            var user = await _context.Users
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null)
            {
                return NotFound("Không tìm thấy người dùng.");
            }

            try
            {
                _context.Users.Remove(user);
                await _context.SaveChangesAsync();

                return Ok(new
                {
                    message = "Xóa người dùng thành công.",
                    userId = userId
                });
            }
            catch (DbUpdateException)
            {
                return Conflict(
                    "Không thể xóa người dùng vì vẫn còn dữ liệu liên quan chưa được xử lý."
                );
            }
        }

    }
}