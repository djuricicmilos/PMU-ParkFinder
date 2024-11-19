using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.Models;

namespace ParkFinder.DTOs.Responses.Parking
{
    public class ParkingFullResponse
    {
        public int NumberOfFloors { get; set; }
        public string Address { get; set; }
        public DateOnly OpeningTime { get; set; }
        public DateOnly ClosingTime { get; set; }
        public string Name { get; set; }
        public string ImageUrl { get; set; }
        public double Latitude { get; set; }
        public double Longitude { get; set; }
        public int NumberOfFreePlaces { get; set; }
        public List<ParkingPlaceResponse> ParkingPlaces { get; set; }
    }
}
