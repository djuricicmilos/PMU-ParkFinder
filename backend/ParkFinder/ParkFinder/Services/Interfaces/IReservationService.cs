using ParkFinder.DTOs.Requests.Reservation;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Reservation;

namespace ParkFinder.Services.Interfaces
{
    public interface IReservationService
    {
        Task<BaseResponse<ReservationResponse>> AddReservation(AddReservationRequest request);
    }
}
