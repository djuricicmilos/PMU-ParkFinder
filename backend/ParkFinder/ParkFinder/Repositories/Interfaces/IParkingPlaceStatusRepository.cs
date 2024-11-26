using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IParkingPlaceStatusRepository
    {
        Task<ParkingPlaceStatus> GetParkingPlaceStatusById(long parkingId);
    }
}
