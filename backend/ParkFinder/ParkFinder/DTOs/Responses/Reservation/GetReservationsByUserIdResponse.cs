namespace ParkFinder.DTOs.Responses.Reservation
{
    public class GetReservationsByUserIdResponse
    {
        public long ReservationId { get; set; }
        public long ParkingId { get; set; }
        public int NumberOfFloors { get; set; }
        public string Adress { get; set; }
        public int OpeningTime { get; set; }
        public int ClosingTime { get; set; }
        public string Name { get; set; }
        public string ImageUrl { get; set; }
        public double Latitude { get; set; }
        public double Longitude { get; set; }
    }
}
