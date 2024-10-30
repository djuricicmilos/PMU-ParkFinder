namespace ParkFinder.Models
{
    public class User
    {
        public long Id { get; set; }
        public String Name { get; set; }
        public String LastName { get; set; }
        public String Email { get; set; }
        public byte[] PasswordHash { get; set; } = new byte[32];
        public byte[] PasswordSalt { get; set; } = new byte[32];
        public String PhoneNumber { get; set; }
        public String ImageUrl { get; set; }
    }
}
