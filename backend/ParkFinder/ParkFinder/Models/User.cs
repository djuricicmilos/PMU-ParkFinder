namespace ParkFinder.Models
{
    public class User
    {
        public long Id { get; set; }
        public string Name { get; set; }
        public string LastName { get; set; }
        public string Email { get; set; }
        public byte[] PasswordHash { get; set; } = new byte[32];
        public byte[] PasswordSalt { get; set; } = new byte[32];
        public string PhoneNumber { get; set; }
        public string ImageUrl { get; set; } = string.Empty;
        public string VerificationCode { get; set; }

        public ICollection<Car> Cars { get; set; }
        public ICollection<Reservation> Reservations { get; set; }
    }
}
