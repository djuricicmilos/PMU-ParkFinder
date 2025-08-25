using NetTopologySuite.Geometries;

namespace ParkFinder.Models
{
    public class Parking
    {
        public long Id { get; set; }
        public int NumberOfFloors { get; set; }
        public string Address { get; set; }
        public DateOnly OpeningTime { get; set; }
        public DateOnly ClosingTime { get; set; }
        public string Name { get; set; }
        public string ImageUrl { get; set; }

        public Geometry? ParkingGeometry { get; set; }
        public ICollection<ParkingPlace> ParkingPlaces { get; set; }
        public DateTime StartDate => OpeningTime.ToDateTime(new TimeOnly(8, 0));
        public DateTime EndDate => ClosingTime.ToDateTime(new TimeOnly(19, 0));
    }
}
