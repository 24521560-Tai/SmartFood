namespace MyAPI.DTO
{
    public class AdminUserListDto
    {
        public int Id { get; set; }
        public string? Username { get; set; }
        public string Email { get; set; } = null!;
        public string Role { get; set; } = null!;
        public string? Avatar { get; set; }
        public DateTime CreatedAt { get; set; }

        public int FoodItemCount { get; set; }
    }
}