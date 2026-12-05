
using MyAPI.DTOs.AiRecipe;

namespace MyAPI.Services.Interfaces
{
    public interface IAiRecipeService
    {
        Task<AiRecipeResponse> SuggestFromInventoryAsync(
            int userId,
            List<int> foodItemIds,
            CancellationToken cancellationToken = default);

        Task<AiRecipeResponse> SuggestCustomAsync(
            int userId,
            string prompt,
            CancellationToken cancellationToken = default);

        Task<List<AiRecipeHistoryResponse>> GetHistoryAsync(
            int userId,
            CancellationToken cancellationToken = default);

        Task<List<AiRecipeHistoryResponse>> GetFavoritesAsync(
            int userId,
            CancellationToken cancellationToken = default);

        Task<AiRecipeResponse?> GetRecipeDetailAsync(
            int userId,
            int recipeId,
            CancellationToken cancellationToken = default);
        Task<bool> AddFavoriteAsync(
    int userId,
    int recipeId,
    CancellationToken cancellationToken = default);

        Task<bool> RemoveFavoriteAsync(
            int userId,
            int recipeId,
            CancellationToken cancellationToken = default);
    }
}
