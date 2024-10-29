namespace ParkFinder.Models
{
    public class Parking
    {
        public long Id { get; set; }
        public int NumberOfFloors { get; set; }
        public String Adress { get; set; }
        public int OpeningTime { get; set; }
        public int ClosingTime { get; set; }
        public String Name { get; set; }
        public String ImageUrl { get; set; }

    }
}
