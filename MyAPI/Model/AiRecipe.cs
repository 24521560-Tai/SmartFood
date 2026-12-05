
using System.ComponentModel.DataAnnotations;

namespace MyAPI.Model
{
    public class AiRecipe
    {
        public int Id { get; set; }

        public int UserId { get; set; }

        [Required]
        [MaxLength(255)]
        public string RecipeName { get; set; } = null!;

        [MaxLength(1000)]
        public string? Description { get; set; }

        public AiRecipeMode Mode { get; set; }

        public string? UserPrompt { get; set; }

        public int Servings { get; set; }
        public RecipeDifficulty Difficulty { get; set; }

        public int PreparationTime { get; set; }

        public int CookingTime { get; set; }

        public bool IsFavorite { get; set; } = false;

        public DateTime? FavoritedAt { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.Now;

        // Navigation Properties
        public User User { get; set; } = null!;

        public ICollection<AiRecipeIngredient> Ingredients { get; set; }
            = new List<AiRecipeIngredient>();

        public ICollection<AiRecipeStep> Steps { get; set; }
            = new List<AiRecipeStep>();

        public ICollection<AiRecipeSelectedFood> SelectedFoods { get; set; }
            = new List<AiRecipeSelectedFood>();
    }
}
