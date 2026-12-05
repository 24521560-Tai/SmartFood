using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace MyAPI.Migrations
{
    /// <inheritdoc />
    public partial class AddAiIngredientInventoryFields : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<decimal>(
                name: "AvailableQuantity",
                table: "AiRecipeIngredients",
                type: "decimal(10,2)",
                nullable: true);

            migrationBuilder.AddColumn<string>(
                name: "InventoryStatus",
                table: "AiRecipeIngredients",
                type: "nvarchar(100)",
                maxLength: 100,
                nullable: true);

            migrationBuilder.AddColumn<bool>(
                name: "IsFromInventory",
                table: "AiRecipeIngredients",
                type: "bit",
                nullable: false,
                defaultValue: false);

            migrationBuilder.AddColumn<decimal>(
                name: "MissingQuantity",
                table: "AiRecipeIngredients",
                type: "decimal(10,2)",
                nullable: true);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropColumn(
                name: "AvailableQuantity",
                table: "AiRecipeIngredients");

            migrationBuilder.DropColumn(
                name: "InventoryStatus",
                table: "AiRecipeIngredients");

            migrationBuilder.DropColumn(
                name: "IsFromInventory",
                table: "AiRecipeIngredients");

            migrationBuilder.DropColumn(
                name: "MissingQuantity",
                table: "AiRecipeIngredients");
        }
    }
}
