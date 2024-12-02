namespace ParkFinder.DTOs.Responses.Reservation
{
    public class GetReservationsByUserIdResponse
    {
        public long ReservationId { get; set; }

        public long ParkingPlaceId { get; set; }
        public string ParkingPlaceName { get; set; }
        public int FloorNumber { get; set; }
        public double Rate { get; set; }
        public long UserCarId { get; set; }


        public long ParkingId { get; set; }
        public string ParkingAdress { get; set; }
        public DateTime StartTime { get; set; }
        public DateTime EndTime { get; set; }
        public string ParkingName { get; set; }
        public string ImageUrl { get; set; }

        public long numOfFreePlaces {  get; set; }

        public bool IsActive { get; set; }
    }
}
