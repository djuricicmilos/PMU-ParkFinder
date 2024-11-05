namespace ParkFinder.DTOs.Responses.User
{
    public class UserResponse
    {
        public string Name { get; set; }
        public string LastName { get; set; }
        public string Email { get; set; }
        public string PhoneNumber { get; set; }
        public string ImageUrl { get; set; } = string.Empty;
    }
}
