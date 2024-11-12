using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IParkingRepository
    {
        Task<Parking> GetParking();
    }
}
