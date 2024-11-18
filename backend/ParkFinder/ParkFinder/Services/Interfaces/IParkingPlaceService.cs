using ParkFinder.DTOs.Responses.ParkingPlace;

namespace ParkFinder.Services.Interfaces
{
    public interface IParkingPlaceService
    {
        Task<List<ParkingPlaceResponse>> GetDataAboutPlacesOnParking(long id);
    }
}
