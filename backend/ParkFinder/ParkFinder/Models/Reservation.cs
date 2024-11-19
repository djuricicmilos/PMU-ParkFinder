namespace ParkFinder.Models
{
    public class Reservation
    {
        public long Id { get; set; }
        public long UserId { get; set; }
        public long ParkingPlaceId { get; set; }
        public User User { get; set; }
        public ParkingPlace ParkingPlace { get; set; }
    }
}
