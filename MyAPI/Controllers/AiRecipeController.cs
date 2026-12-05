
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using MyAPI.DTOs.AiRecipe;
using MyAPI.Services.Interfaces;
using System.Security.Claims;

namespace MyAPI.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    [Authorize]
    public class AiRecipeController : ControllerBase
    {
        private readonly IAiRecipeService _aiRecipeService;

        public AiRecipeController(IAiRecipeService aiRecipeService)
        {
            _aiRecipeService = aiRecipeService;
        }

        // Lấy UserId từ JWT
        private bool TryGetUserId(out int userId)
        {
            var userIdClaim = User.FindFirst(
                ClaimTypes.NameIdentifier)?.Value;

            return int.TryParse(userIdClaim, out userId);
        }

        // POST: api/AiRecipe/custom
        [HttpPost("custom")]
        public async Task<IActionResult> SuggestCustom(
            [FromBody] CustomRecipeRequest request,
            CancellationToken cancellationToken)
        {
            if (!TryGetUserId(out int userId))
            {
                return Unauthorized();
            }

            var recipe = await _aiRecipeService.SuggestCustomAsync(
                userId,
                request.Prompt,
                cancellationToken);

            return Ok(recipe);
        }

        // POST: api/AiRecipe/inventory
        [HttpPost("inventory")]
        public async Task<IActionResult> SuggestFromInventory(
            [FromBody] InventoryRecipeRequest request,
            CancellationToken cancellationToken)
        {
            if (!TryGetUserId(out int userId))
            {
                return Unauthorized();
            }

            var recipe = await _aiRecipeService.SuggestFromInventoryAsync(
                userId,
                request.FoodItemIds,
                cancellationToken);

            return Ok(recipe);
        }


        // GET: api/AiRecipe/history
        [HttpGet("history")]
        public async Task<IActionResult> GetHistory(
            CancellationToken cancellationToken)
        {
            if (!TryGetUserId(out int userId))
                return Unauthorized();

            var recipes = await _aiRecipeService.GetHistoryAsync(
                userId,
                cancellationToken);

            return Ok(recipes);
        }

        // GET: api/AiRecipe/favorites
        [HttpGet("favorites")]
        public async Task<IActionResult> GetFavorites(
            CancellationToken cancellationToken)
        {
            if (!TryGetUserId(out int userId))
                return Unauthorized();

            var recipes = await _aiRecipeService.GetFavoritesAsync(
                userId,
                cancellationToken);

            return Ok(recipes);
        }

        // GET: api/AiRecipe/{id}
        [HttpGet("{id:int}")]
        public async Task<IActionResult> GetRecipeDetail(
            int id,
            CancellationToken cancellationToken)
        {
            if (!TryGetUserId(out int userId))
                return Unauthorized();

            var recipe = await _aiRecipeService.GetRecipeDetailAsync(
                userId,
                id,
                cancellationToken);

            if (recipe == null)
                return NotFound("Không tìm thấy công thức.");

            return Ok(recipe);
        }
        [HttpPut("{id:int}/favorite")]
        public async Task<IActionResult> AddFavorite(
    int id,
    CancellationToken cancellationToken)
        {
            if (!TryGetUserId(out int userId))
                return Unauthorized();

            var result = await _aiRecipeService.AddFavoriteAsync(
                userId, id, cancellationToken);

            if (!result)
                return NotFound("Không tìm thấy công thức.");

            return Ok(new { message = "Đã thêm công thức vào yêu thích." });
        }
        [HttpDelete("{id:int}/favorite")]
        public async Task<IActionResult> RemoveFavorite(
    int id,
    CancellationToken cancellationToken)
        {
            if (!TryGetUserId(out int userId))
                return Unauthorized();

            var result = await _aiRecipeService.RemoveFavoriteAsync(
                userId, id, cancellationToken);

            if (!result)
                return NotFound("Không tìm thấy công thức.");

            return Ok(new { message = "Đã bỏ công thức khỏi yêu thích." });
        }
    }
}
