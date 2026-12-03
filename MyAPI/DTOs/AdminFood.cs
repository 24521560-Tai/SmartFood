using System.ComponentModel.DataAnnotations;

namespace MyAPI.DTOs
{
    public class AdminFood
    {
        [Required]
        [MaxLength(50)]
        public string Barcode { get; set; } = null!;

        [Required]
        [MaxLength(255)]
        public string Name { get; set; } = null!;

        [MaxLength(150)]
        public string? Brand { get; set; }

        [Required]
        public int CategoryId { get; set; }

        public string? ImageUrl { get; set; }

        [MaxLength(50)]
        public string? ImageSource { get; set; }
    }
}