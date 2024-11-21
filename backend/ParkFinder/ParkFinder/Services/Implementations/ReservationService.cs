using ParkFinder.DTOs.Requests.Reservation;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.DTOs.Responses.Reservation;
using ParkFinder.Repositories.Implementations;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ReservationService: IReservationService
    {
        private readonly IReservationRepository reservationRepository;


        public ReservationService(IReservationRepository reservationRepository)
        {
            this.reservationRepository = reservationRepository;
        }

        public async Task<BaseResponse<GetReservationsByUserIdResponse>> GetReservations(GetReservationsByUserIdRequest request)
        {
            var response = new BaseResponse<GetReservationsByUserIdResponse>();
            try
            {
                // Fetch cars from the repository
                var reservations = await reservationRepository.GetReservationsByUserId(request.Id);

                var resResponses = reservations.Select(reservations => new GetReservationsByUserIdResponse
                {
                    ReservationId = reservations.Id,
                    ParkingId=reservations.ParkingPlaceId,
                    NumberOfFloors = 1,
                    Adress = "reservations.",
                    OpeningTime = 1,
                    ClosingTime = 1,
                    Name = "reservations.",
                    ImageUrl = "reservations.",
                    Latitude = 8,
                    Longitude = 0,
                }).ToList();

                response.IsSuccess = true;
                response.Message = "Vracene su rezervacije.";
                response.Data = resResponses;
            }

            catch (Exception ex)
            {
                response.IsSuccess = false;
                response.Message = $"Desila se greska";
                response.Data = null;
            }
            return response;
        }
    }
}
