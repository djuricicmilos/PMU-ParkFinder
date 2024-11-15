using Microsoft.EntityFrameworkCore;
using MySqlConnector;
using NetTopologySuite.Geometries;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class ParkingRepository : IParkingRepository
    {
        private readonly DataContext dbContext;

        public ParkingRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }

        public async Task<Parking> GetParking()
        {
            return await dbContext.Parking.FirstOrDefaultAsync(p => p.Name == "Јавна гаража");
        }

        public async Task<List<Parking>> GetNearestParkings(double latitude, double longitude, double maxDistance = 5000)
        {
            var currentLocation = new Point(longitude, latitude) { SRID = 4326 }; 

            var parkings = await dbContext.Parking
                .Where(parking => parking.ParkingGeometry != null &&
                                  parking.ParkingGeometry.Distance(currentLocation) <= maxDistance)
                .OrderBy(parking => parking.ParkingGeometry.Distance(currentLocation))
                .ToListAsync();

            return parkings;
        }
    }
}
