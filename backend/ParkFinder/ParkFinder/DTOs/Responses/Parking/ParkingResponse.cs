namespace ParkFinder.DTOs.Responses.Parking
{
    public class ParkingResponse
    {
        public long Id { get; set; }
        public int NumberOfFloors { get; set; }
        public string Adress { get; set; }
        public DateOnly OpeningTime { get; set; }
        public DateOnly ClosingTime { get; set; }
        public string Name { get; set; }
        public string ImageUrl { get; set; }
        public double Latitude { get; set; }
        public double Longitude { get; set; }
    }
}
