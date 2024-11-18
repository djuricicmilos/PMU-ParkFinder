using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IParkingPlaceStatusRepository
    {
        Task<List<ParkingPlaceStatus>> GetStatusesByIds(IEnumerable<long> ids);
    }
}
