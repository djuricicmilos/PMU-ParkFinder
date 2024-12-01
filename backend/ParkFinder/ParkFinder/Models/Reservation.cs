namespace ParkFinder.Models
{
    public class Reservation
    {
        public long Id { get; set; }
        public long UserId { get; set; }
        public long ParkingPlaceId { get; set; }
        public DateTime StartTime { get; set; }
        public DateTime EndTime { get; set; }
        public bool IsActive { get; set; }
        public User User { get; set; }
        public ParkingPlace ParkingPlace { get; set; }
    }
}
