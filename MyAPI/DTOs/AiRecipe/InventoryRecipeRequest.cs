
using System.ComponentModel.DataAnnotations;

namespace MyAPI.DTOs.AiRecipe
{
    public class InventoryRecipeRequest
    {
        [Required]
        [MinLength(1, ErrorMessage = "Vui lòng chọn ít nhất một thực phẩm.")]
        public List<int> FoodItemIds { get; set; } = new();
    }
}
