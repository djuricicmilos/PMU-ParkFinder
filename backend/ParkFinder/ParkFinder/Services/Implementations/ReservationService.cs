using Org.BouncyCastle.Asn1.Ocsp;
using ParkFinder.DTOs.Requests.Car;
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
        private readonly IParkingRepository parkingRepository;
        private readonly IParkingPlaceStatusRepository parkingPlaceStatusRepository;
        private readonly IParkingPlaceRepository parkingPlaceRepository;
        private readonly INotificationService notificationService;

        public ReservationService(
            IReservationRepository reservationRepository, 
            IUserService userService, 
            IParkingPlaceService parkingPlaceService, 
            IParkingPlaceStatusRepository parkingPlaceStatusRepository, 
            IParkingRepository parkingRepository,
            IParkingPlaceRepository parkingPlaceRepository,
            INotificationService notificationService
        ){
            this.reservationRepository = reservationRepository;
            this.userService = userService;
            this.parkingPlaceService = parkingPlaceService;
            this.parkingPlaceStatusRepository = parkingPlaceStatusRepository;
            this.parkingRepository = parkingRepository;
            this.parkingPlaceRepository = parkingPlaceRepository;
            this.notificationService = notificationService;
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
                ParkingPlaceId = request.ParkingPlaceId,
                StartTime = DateTime.UtcNow,
                EndTime = DateTime.UtcNow.AddMinutes(request.Minutes),
                IsActive = true
            };

            var newReservation = await reservationRepository.AddReservation(reservation);
            await notificationService.addNotification(newReservation.Id, "Notifikacija je dodata");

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

                    var numOfFree = await parkingPlaceRepository.CountParkingPlacesByStatus(parking.Id);
                    resResponses.Add(new GetReservationsByUserIdResponse
                    {
                        ReservationId = reservation.Id,

                        ParkingPlaceId = parkingPlace.Id,
                        ParkingPlaceName = parkingPlace.Name,
                        FloorNumber = parkingPlace.FloorNumber,
                        Rate = parkingPlace.Rate,
                        //UserCarId = parkingPlace.UserCarId,

                        ParkingId = parking.Id,
                        ParkingAdress = parking.Address,
                        ParkingName = parking.Name,
                        ImageUrl = parking.ImageUrl,
                        StartTime = reservation.StartTime,
                        EndTime = reservation.EndTime,
                        IsActive = reservation.IsActive,
                        numOfFreePlaces = numOfFree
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
        public async Task<BaseResponse<ReservationResponse>> DeleteReservation(GetReservationsByUserIdRequest request)
        {

            var reservation = await reservationRepository.GetReservationById(request.Id);
            if (reservation == null)
            {
                return new BaseResponse<ReservationResponse>
                {
                    IsSuccess = false,
                    Message = "Reservacija ne postoji.",
                    Data = []
                };
            }
            else
            {
                await reservationRepository.DeleteCar(request.Id);
                var carResponse = new ReservationResponse
                {

                };

                return new BaseResponse<ReservationResponse>
                {
                    IsSuccess = true,
                    Message = "Reservacija je uspešno izbrisana.",
                    Data = []
                };
            }
        }

        public async Task<BaseResponse<GetReservationByIdResponse>> GetReservationById(long id)
        {
            var reservation = await reservationRepository.GetReservationById(id);
            
            if (reservation == null)
            {
                return new BaseResponse<GetReservationByIdResponse>
                {
                    IsSuccess = false,
                    Message = "Reservacija ne postoji.",
                    Data = []
                };
            }
            else
            {
                var parkingPlace = await parkingRepository.GetParkingPlaceById(reservation.ParkingPlaceId);

                var reservationResponse = new GetReservationByIdResponse
                {
                    UserId = reservation.UserId,
                    ParkingPlaceId = reservation.ParkingPlaceId,
                    ParkingId = parkingPlace.ParkingId,
                    StartTime = reservation.StartTime,
                    EndTime = reservation.EndTime,
                    IsActive = reservation.IsActive,
                };

                return new BaseResponse<GetReservationByIdResponse>
                {
                    IsSuccess = true,
                    Message = "Reservacija je uspešno pronadjena.",
                    Data = [reservationResponse]
                };
            }
        }
    }
}
