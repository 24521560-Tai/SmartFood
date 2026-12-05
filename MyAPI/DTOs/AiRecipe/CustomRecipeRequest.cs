
using System.ComponentModel.DataAnnotations;

namespace MyAPI.DTOs.AiRecipe
{
    public class CustomRecipeRequest
    {
        [Required(ErrorMessage = "Vui lòng nhập yêu cầu món ăn.")]
        [MaxLength(1000, ErrorMessage = "Yêu cầu không được vượt quá 1000 ký tự.")]
        public string Prompt { get; set; } = null!;
    }
}
