using ParkFinder.Models;

namespace ParkFinder.DTOs.Responses.ParkingPlace
{
    public class ParkingPlaceResponse
    {
        public string Name { get; set; }
        public int FloorNumber { get; set; }
        public double Rate { get; set; }
        public ParkingPlaceStatus Status { get; set; }
    }
}
