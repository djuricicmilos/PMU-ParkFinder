namespace ParkFinder.DTOs.Requests.User
{
    public class UpdateUserRequest
    {
        public string Name { get; set; }
        public string LastName { get; set; }
        public string PhoneNumber { get; set; }
        public string PasswordHash { get; set; }
        public string PasswordSalt { get; set; }
    }
}
