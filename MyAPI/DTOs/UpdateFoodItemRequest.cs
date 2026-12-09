
using System.ComponentModel.DataAnnotations;

namespace MyAPI.DTO
{
    public class UpdateFoodItemRequest
    {
        // Chỉ sử dụng khi thực phẩm được thêm thủ công
        public string? Name { get; set; }

        public int? CategoryId { get; set; }

        [Range(typeof(decimal), "0.01", "99999999")]
        public decimal Quantity { get; set; }

        [Required]
        [MaxLength(50)]
        public string Unit { get; set; } = null!;

        public DateTime ExpiryDate { get; set; }

        [MaxLength(500)]
        public string? Note { get; set; }
    }
}
