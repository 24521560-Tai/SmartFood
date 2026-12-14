namespace MyAPI.DTOs.AiRecipe
{
    public class AiRecipeResponse
    {
        public int Id { get; set; }
        public bool IsFavorite { get; set; }
        public string RecipeName { get; set; } = null!;
        public string Description { get; set; } = null!;
        public int Servings { get; set; }
        public string Difficulty { get; set; } = null!;
        public int PreparationTime { get; set; }
        public int CookingTime { get; set; }
        public bool Success { get; set; } = true;
        public string? Message { get; set; }
        public List<AiRecipeIngredientResponse> Ingredients { get; set; } = new();
        public List<AiRecipeStepResponse> Steps { get; set; } = new();
    }

    public class AiRecipeIngredientResponse
    {
        public int? FoodItemId { get; set; }

        public string FoodName { get; set; } = null!;
        public decimal Quantity { get; set; }
        public string Unit { get; set; } = null!;
        public string IngredientType { get; set; } = null!;

        // Có lấy từ kho thực phẩm người dùng hay không
        public bool IsFromInventory { get; set; }

        // Số lượng hiện có trong kho
        public decimal? AvailableQuantity { get; set; }

        // Số lượng còn thiếu nếu kho không đủ
        public decimal? MissingQuantity { get; set; }

        // Trạng thái đối chiếu kho
        public string? InventoryStatus { get; set; }
    }

    public class AiRecipeStepResponse
    {
        public int StepNumber { get; set; }
        public string Instruction { get; set; } = null!;
    }
}