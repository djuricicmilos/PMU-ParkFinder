namespace ParkFinder.Models
{
    public class ParkingPlace
    {
        public long Id { get; set; }
        public string Name { get; set; }
        public int FloorNumber { get; set; }
        public double Rate { get; set; }
        public long ParkingId { get; set; }
        public long StatusId { get; set; }
        public Parking Parking { get; set; }
        public ParkingPlaceStatus Status { get; set; }
        public ICollection<Reservation> Reservations { get; set; }
    }
}
