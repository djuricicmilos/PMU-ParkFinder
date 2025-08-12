using ParkFinder.DTOs.Requests.Reservation;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Reservation;
using ParkFinder.Models;

namespace ParkFinder.Services.Interfaces
{
    public interface IReservationService
    {
        Task<BaseResponse<ReservationResponse>> AddReservation(AddReservationRequest request);

        Task<BaseResponse<GetReservationsByUserIdResponse>> GetReservations(GetReservationsByUserIdRequest request);

        Task<BaseResponse<ReservationResponse>> DeleteReservation(GetReservationsByUserIdRequest request);

        Task<BaseResponse<GetReservationByIdResponse>> GetReservationById(long id);
    }
}
