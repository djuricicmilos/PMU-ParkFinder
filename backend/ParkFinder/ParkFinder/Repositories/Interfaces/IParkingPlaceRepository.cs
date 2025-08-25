using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IParkingPlaceRepository
    {
        Task<List<ParkingPlace>> GetParkingPlacesById(long parkingId);
        Task<ParkingPlace> GetParkingPlace(long id);
        Task<ParkingPlace> UpdateParkingPlace(ParkingPlace parkingPlace);
        Task<long> CountParkingPlacesByStatus(long parkingId);
        Task<List<ParkingPlace>> GetParkingPlacesByStatusId(int statusId);
        Task<List<ParkingPlace>> GetAllParkingPlaces();
    }
}
