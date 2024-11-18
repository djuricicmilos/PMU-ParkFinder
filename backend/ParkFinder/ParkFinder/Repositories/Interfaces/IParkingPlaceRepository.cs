using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IParkingPlaceRepository
    {
        Task<List<ParkingPlace>> GetParkingPlacesById(long parkingId);
    }
}
