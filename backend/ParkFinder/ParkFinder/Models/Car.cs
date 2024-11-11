namespace ParkFinder.Models
{
    public class Car
    {
        public long Id { get; set; }
        public string PlateNumber { get; set; }
        public string Brand { get; set; }
        public string ImageUrl { get; set; }
        public long UserId { get; set; }

        public User User { get; set; }
    }
}
