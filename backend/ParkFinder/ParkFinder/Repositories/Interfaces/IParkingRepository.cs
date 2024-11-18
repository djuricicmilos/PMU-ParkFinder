using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IParkingRepository
    {
        Task<Parking> GetParkingById(long id);
        Task<List<Parking>> GetNearestParkings(double latitude, double longitude, double maxDistance = 5000);
    }
}
