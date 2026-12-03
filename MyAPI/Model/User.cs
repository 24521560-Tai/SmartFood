using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace MyAPI.Model
{
    [Table("User")]
    public class User
    {
        public int Id { get; set; }

        public string? Username { get; set; }

        public string Email { get; set; }

        public string PasswordHash { get; set; }

        public string? Avatar { get; set; }

        public string Role { get; set; } = "User";
        public DateTime CreatedAt { get; set; } = DateTime.Now;

        public ICollection<FoodItem> FoodItems { get; set; }
    = new List<FoodItem>();
    }
}