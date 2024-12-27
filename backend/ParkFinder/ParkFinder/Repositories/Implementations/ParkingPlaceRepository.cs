using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class ParkingPlaceRepository : IParkingPlaceRepository
    {
        private readonly DataContext dbContext;

        public ParkingPlaceRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }

        public async Task<ParkingPlace> GetParkingPlace(long id)
        {
            return await dbContext.ParkingPlace.FirstOrDefaultAsync(p => p.Id == id);
        }

        public async Task<List<ParkingPlace>> GetParkingPlacesById(long parkingId)
        {
            return await dbContext.ParkingPlace
                    .Include(p => p.Status)
                    .Where(p => p.ParkingId == parkingId)
                    .ToListAsync();
        }

        public async Task<ParkingPlace> UpdateParkingPlace(ParkingPlace parkingPlace)
        {
            dbContext.Update(parkingPlace);
            await dbContext.SaveChangesAsync();
            return parkingPlace;
        }

        public async Task<long> CountParkingPlacesByStatus(long parkingId)
        {
            return await dbContext.ParkingPlace
                .Where(p => p.ParkingId == parkingId && p.StatusId == 1)
                .CountAsync();
        }

        public async Task<List<ParkingPlace>> GetParkingPlacesByStatusId(int statusId)
        {
            return await dbContext.ParkingPlace
                .Where(p => p.StatusId == statusId)
                .ToListAsync();
        }

        public async Task<List<ParkingPlace>> GetAllParkingPlaces()
        {
            return await dbContext.ParkingPlace.ToListAsync();
        }
    }
}
