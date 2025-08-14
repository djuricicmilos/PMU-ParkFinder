using ParkFinder.DTOs.Requests.Parking;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Parking;

namespace ParkFinder.Services.Interfaces
{
    public interface IParkingService
    {
        Task<BaseResponse<ParkingFullResponse>> GetDataAboutParking(long id);
        Task<BaseResponse<ParkingResponse>> GetNearestParkings(double lat, double lng);
        Task<BaseResponse<List<FrequentlyVisitedParkingsResponse>>> GetFrequentlyVisitedParkings(long userId);
    }
}
