namespace ParkFinder.DTOs.Responses.Reservation
{
    public class GetReservationByIdResponse
    {
        public long UserId { get; set; }
        public long ParkingPlaceId { get; set; }
        public long ParkingId { get; set; }
        public DateTime StartTime { get; set; }
        public DateTime EndTime { get; set; }
        public bool IsActive { get; set; }
    }
}
