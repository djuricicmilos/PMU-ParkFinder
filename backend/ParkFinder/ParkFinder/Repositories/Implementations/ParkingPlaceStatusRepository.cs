using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class ParkingPlaceStatusRepository : IParkingPlaceStatusRepository
    {
        private readonly DataContext dbContext;

        public ParkingPlaceStatusRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }
        public async Task<List<ParkingPlaceStatus>> GetStatusesByIds(IEnumerable<long> ids)
        {
            return await dbContext.ParkingPlaceStatus
                    .Where(p => ids.Contains(p.Id))
                    .ToListAsync();
        }
    }
}
