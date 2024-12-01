namespace ParkFinder.DTOs.Requests.Reservation
{
    public class AddReservationRequest
    {
        public long UserId { get; set; }
        public long ParkingPlaceId { get; set; }
        public long Minutes { get; set; }
    }
}
