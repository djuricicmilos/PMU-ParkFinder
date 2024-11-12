using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Parking;

namespace ParkFinder.Services.Interfaces
{
    public interface IParkingService
    {
        Task<BaseResponse<ParkingResponse>> GetParking();
    }
}
