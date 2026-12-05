
namespace MyAPI.DTOs.AiRecipe
{
    public class AiRecipeHistoryResponse
    {
        public int Id { get; set; }

        public string RecipeName { get; set; } = null!;

        public string? Description { get; set; }

        public string Mode { get; set; } = null!;

        public int Servings { get; set; }
        public string Difficulty { get; set; } = null!;
        public int PreparationTime { get; set; }

        public int CookingTime { get; set; }

        public bool IsFavorite { get; set; }

        public DateTime CreatedAt { get; set; }
    }
}
