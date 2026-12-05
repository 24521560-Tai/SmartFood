
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace MyAPI.Model
{
    public class AiRecipeSelectedFood
    {
        public int Id { get; set; }

        public int RecipeId { get; set; }

        // ID thực phẩm trong kho tại thời điểm tạo công thức
        public int FoodItemId { get; set; }

        // Lưu tên thực phẩm để bảo toàn lịch sử
        [Required]
        [MaxLength(255)]
        public string FoodNameSnapshot { get; set; } = null!;

        [Column(TypeName = "decimal(10,2)")]
        public decimal SelectedQuantity { get; set; }

        [Required]
        [MaxLength(50)]
        public string SelectedUnit { get; set; } = null!;

        // Navigation Property
        public AiRecipe Recipe { get; set; } = null!;
    }
}
