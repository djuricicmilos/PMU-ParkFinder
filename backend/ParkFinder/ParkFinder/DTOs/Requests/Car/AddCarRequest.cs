namespace ParkFinder.DTOs.Requests.Car
{
    public class AddCarRequest
    {
        public long UserId { get; set; }
        public string PlateNumber { get; set; }
        public string Brand { get; set; }
        //public string ImageUrl { get; set; }
    }
}
