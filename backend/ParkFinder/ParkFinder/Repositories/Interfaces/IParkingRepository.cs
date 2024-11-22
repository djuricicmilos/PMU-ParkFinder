using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IParkingRepository
    {
        Task<Parking> GetParkingById(long id);
        Task<List<Parking>> GetNearestParkings(double latitude, double longitude, double maxDistance = 5000);
        Task<ParkingPlace> GetParkingPlaceById(long id);
        Task<List<Reservation>> GetReservationsByUserId(long Id);
    }
}
