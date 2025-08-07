using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using System.Globalization;

namespace ParkFinder.Repositories.Implementations
{
    public class ParkingRepository : IParkingRepository
    {
        private readonly DataContext dbContext;

        public ParkingRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }

        public async Task<Parking> GetParkingById(long id)
        {
            return await dbContext.Parking.FirstOrDefaultAsync(p => p.Id == id);
        }
        public async Task<List<Parking>> GetNearestParkings(double latitude, double longitude, double maxDistance)
        {
            if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180)
            {
                throw new ArgumentException("Invalid latitude or longitude values.");
            }

            // Kreiraj WKT format za tačku (longitude, latitude umesto latitude, longitude)
            //var pointWKT = $"POINT({latitude} {longitude})";
            var pointWKT = $"POINT({latitude.ToString(CultureInfo.InvariantCulture)} {longitude.ToString(CultureInfo.InvariantCulture)})";
            Console.WriteLine("VIDI OVDE ! ! ! ! ! " + pointWKT);
            // Koristi raw SQL upit sa pravilnim prosleđivanjem parametara
            var parkings = await dbContext.Parking
                .FromSqlInterpolated($@"
                SELECT * FROM Parking
                WHERE ST_Distance(ParkingGeometry, ST_PointFromText({pointWKT}, 4326)) <= {maxDistance}
                ORDER BY ST_Distance(ParkingGeometry, ST_PointFromText({pointWKT}, 4326))")
                            .ToListAsync();

            return parkings;
        }
        public async Task<ParkingPlace> GetParkingPlaceById(long id)
        {
            return await dbContext.ParkingPlace.FirstOrDefaultAsync(x => x.Id == id);
        }
        public async Task<List<Reservation>> GetReservationsByUserId(long Id)
        {
            return await dbContext.Reservation.Where(x => x.UserId == Id).ToListAsync();
        }
    }
}
