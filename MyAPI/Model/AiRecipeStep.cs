
using System.ComponentModel.DataAnnotations;

namespace MyAPI.Model
{
    public class AiRecipeStep
    {
        public int Id { get; set; }

        public int RecipeId { get; set; }

        public int StepNumber { get; set; }

        [Required]
        [MaxLength(2000)]
        public string Instruction { get; set; } = null!;

        // Navigation Property
        public AiRecipe Recipe { get; set; } = null!;
    }
}
