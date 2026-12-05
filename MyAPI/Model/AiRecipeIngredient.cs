
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace MyAPI.Model
{
    public class AiRecipeIngredient
    {
        public int Id { get; set; }

        public int RecipeId { get; set; }

        // Liên kết với thực phẩm trong kho nếu có
        public int? FoodItemId { get; set; }

        [Required]
        [MaxLength(255)]
        public string FoodName { get; set; } = null!;

        [Column(TypeName = "decimal(10,2)")]
        public decimal Quantity { get; set; }

        [Required]
        [MaxLength(50)]
        public string Unit { get; set; } = null!;

        public AiIngredientType IngredientType { get; set; }

        // Nguyên liệu có được đối chiếu với kho hay không
        public bool IsFromInventory { get; set; }

        // Số lượng có sẵn tại thời điểm tạo công thức
        [Column(TypeName = "decimal(10,2)")]
        public decimal? AvailableQuantity { get; set; }

        // Số lượng còn thiếu
        [Column(TypeName = "decimal(10,2)")]
        public decimal? MissingQuantity { get; set; }

        // Trạng thái đối chiếu kho
        [MaxLength(100)]
        public string? InventoryStatus { get; set; }
        // Navigation Properties
        public AiRecipe Recipe { get; set; } = null!;
    }
}
