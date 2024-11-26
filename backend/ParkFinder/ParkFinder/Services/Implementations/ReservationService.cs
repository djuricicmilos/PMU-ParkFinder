using ParkFinder.DTOs.Requests.Reservation;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.DTOs.Responses.Reservation;
using ParkFinder.Models;
using ParkFinder.Repositories.Implementations;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ReservationService : IReservationService
    {
        private readonly IReservationRepository reservationRepository;
        private readonly IUserService userService;
        private readonly IParkingPlaceService parkingPlaceService;
        private readonly IParkingPlaceStatusRepository parkingPlaceStatusRepository;

        public ReservationService(IReservationRepository reservationRepository, IUserService userService, IParkingPlaceService parkingPlaceService, IParkingPlaceStatusRepository parkingPlaceStatusRepository)
        {
            this.reservationRepository = reservationRepository;
            this.userService = userService;
            this.parkingPlaceService = parkingPlaceService;
            this.parkingPlaceStatusRepository = parkingPlaceStatusRepository;
        }

        public async Task<BaseResponse<ReservationResponse>> AddReservation(AddReservationRequest request)
        {
            var userResponse = await userService.GetUser(request.UserId);

            if (userResponse.IsSuccess == false)
            {
                return new BaseResponse<ReservationResponse>
                {
                    IsSuccess = false,
                    Message = "Korisnik ne postoji.",
                    Data = []
                };
            }

            var parkingPlaceResponse = await parkingPlaceService.GetParkingPlace(request.ParkingPlaceId);

            if (parkingPlaceResponse.IsSuccess == false)
            {
                return new BaseResponse<ReservationResponse>
                {
                    IsSuccess = false,
                    Message = "Parking mesto ne postoji.",
                    Data = []
                };
            }

            var reservation = new Reservation
            {
                UserId = request.UserId,
                ParkingPlaceId = request.ParkingPlaceId
            };

            var newReservation = await reservationRepository.AddReservation(reservation);

            if (newReservation != null)
            {
                var parkingPlaceStatus = await parkingPlaceStatusRepository.GetParkingPlaceStatusById(2);

                if (parkingPlaceStatus == null)
                {
                    return new BaseResponse<ReservationResponse>
                    {
                        IsSuccess = false,
                        Message = "Ne postoji trazeni status.",
                        Data = []
                    };
                }

                var response = await parkingPlaceService.UpdateParkingPlace(newReservation.ParkingPlaceId, parkingPlaceStatus);

                if (response.IsSuccess == false)
                {
                    return new BaseResponse<ReservationResponse>
                    {
                        IsSuccess = false,
                        Message = "Status nije promenjen.",
                        Data = []
                    };
                }

                return new BaseResponse<ReservationResponse>
                {
                    IsSuccess = true,
                    Message = "Uspešno dodata rezervacija.",
                    Data = []
                };
            }
            else
            {
                return new BaseResponse<ReservationResponse>
                {
                    IsSuccess = false,
                    Message = "Neuspešno dodavanje rezervacije.",
                    Data = []
                };
            }
        }
    }
}
