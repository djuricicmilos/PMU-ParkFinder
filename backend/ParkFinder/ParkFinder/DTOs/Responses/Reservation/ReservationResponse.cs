namespace ParkFinder.DTOs.Responses.Reservation
{
    public class ReservationResponse
    {
        public long UserId { get; set; }
        public long ParkingPlaceId { get; set; }
        public DateTime StartTime { get; set; }
        public DateTime EndTime { get; set; }
        public bool IsActive { get; set; }
    }
}
