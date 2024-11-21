using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.ParkingPlace;

namespace ParkFinder.Services.Interfaces
{
    public interface IParkingPlaceService
    {
        Task<List<ParkingPlaceResponse>> GetDataAboutPlacesOnParking(long id);
        Task<BaseResponse<ParkingPlaceResponse>> GetParkingPlace(long id);
    }
}
