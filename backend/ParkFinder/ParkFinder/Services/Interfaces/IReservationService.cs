using ParkFinder.DTOs.Requests.Car;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Requests.Reservation;
using ParkFinder.DTOs.Responses.Reservation;

namespace ParkFinder.Services.Interfaces
{
    public interface IReservationService
    {
        Task<BaseResponse<GetReservationsByUserIdResponse>> GetReservations(GetReservationsByUserIdRequest request);
        
    }
}
