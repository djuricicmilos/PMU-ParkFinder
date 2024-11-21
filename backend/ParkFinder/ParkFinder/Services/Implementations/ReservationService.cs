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
        private readonly IParkingRepository parkingRepository;

        public ReservationService(IReservationRepository reservationRepository, IParkingRepository parkingRepository)
        {
            this.reservationRepository = reservationRepository;
            this.parkingRepository = parkingRepository;
        }

        public async Task<BaseResponse<GetReservationsByUserIdResponse>> GetReservations(GetReservationsByUserIdRequest request)
        {
            var response = new BaseResponse<GetReservationsByUserIdResponse>();
            try
            {
                var reservations = await reservationRepository.GetReservationsByUserId(request.Id);

                // Initialize the list to hold the responses
                var resResponses = new List<GetReservationsByUserIdResponse>();

                foreach (var reservation in reservations)
                {
                    // Fetch parking details for each reservation's ParkingPlaceId
                    var parkingPlace = await parkingRepository.GetParkingPlaceById(reservation.ParkingPlaceId);
                    var parking = await parkingRepository.GetParkingById(parkingPlace.ParkingId);

                    // Add the response to the list
                    resResponses.Add(new GetReservationsByUserIdResponse
                    {
                        ReservationId = reservation.Id,

                        ParkingPlaceId = parkingPlace.Id,
                        ParkingPlaceName = parkingPlace.Name,
                        FloorNumber = parkingPlace.FloorNumber,
                        Rate = parkingPlace.Rate,
                        UserCarId = parkingPlace.UserCarId,

                        ParkingId = parking.Id,
                        ParkingAdress = parking.Adress,
                        ParkingName = parking.Name,
                        ImageUrl = parking.ImageUrl,
                    });
                }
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
