using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.DTOs.Responses.Parking;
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
    }
}
