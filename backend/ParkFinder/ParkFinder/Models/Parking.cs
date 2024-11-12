using NetTopologySuite.Geometries;

namespace ParkFinder.Models
{
    public class Parking
    {
        public long Id { get; set; }
        public int NumberOfFloors { get; set; }
        public string Adress { get; set; }
        public int OpeningTime { get; set; }
        public int ClosingTime { get; set; }
        public string Name { get; set; }
        public string ImageUrl { get; set; }

        public Geometry? ParkingGeometry { get; set; }

    }
}
