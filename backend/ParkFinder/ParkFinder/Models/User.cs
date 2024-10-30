namespace ParkFinder.Models
{
    public class User
    {
        public long Id { get; set; }
        public String Name { get; set; }
        public String LastName { get; set; }
        public String Email { get; set; }
        public String PasswordHash { get; set; }
        public String PasswordSalt { get; set; }
        public String PhoneNumber { get; set; }
        public String ImageUrl { get; set; }
    }
}
