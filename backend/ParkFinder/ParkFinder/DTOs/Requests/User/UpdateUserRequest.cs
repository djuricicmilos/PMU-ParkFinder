namespace ParkFinder.DTOs.Requests.User
{
    public class UpdateUserRequest
    {
        public long Id { get; set; }
        public string Name { get; set; }
        public string LastName { get; set; }
        public string Password { get; set; }
        public string PhoneNumber { get; set; }
        
    }
}
