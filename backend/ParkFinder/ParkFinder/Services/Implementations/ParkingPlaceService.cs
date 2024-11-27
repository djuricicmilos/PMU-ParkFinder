using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.DTOs.Responses.Reservation;
using ParkFinder.DTOs.Responses.User;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ParkingPlaceService : IParkingPlaceService
    {
        private readonly IParkingPlaceRepository parkingPlaceRepository;
        private readonly IParkingPlaceStatusRepository parkingPlaceStatusRepository;

        public ParkingPlaceService(IParkingPlaceRepository parkingPlaceRepository, IParkingPlaceStatusRepository parkingPlaceStatusRepository)
        {
            this.parkingPlaceRepository = parkingPlaceRepository;
            this.parkingPlaceStatusRepository = parkingPlaceStatusRepository;
        }

        public async Task<List<ParkingPlaceResponse>> GetDataAboutPlacesOnParking(long id)
        {
            var parkingPlaces = await parkingPlaceRepository.GetParkingPlacesById(id);

            if (parkingPlaces == null || !parkingPlaces.Any())
            {
                return new List<ParkingPlaceResponse>();
            }

            var response = parkingPlaces.Select(place => new ParkingPlaceResponse
            {
                Id = place.Id,
                Name = place.Name,
                FloorNumber = place.FloorNumber,
                Rate = place.Rate,
                Status = place.Status
            }).ToList();

            return response;
        }

        public async Task<BaseResponse<ParkingPlaceResponse>> GetParkingPlace(long id)
        {
            var parkingPlace = await parkingPlaceRepository.GetParkingPlace(id);

            if (parkingPlace == null)
            {
                return new BaseResponse<ParkingPlaceResponse>
                {
                    IsSuccess = false,
                    Message = "Parking mesto ne postoji.",
                    Data = []
                };
            }

            var status = await parkingPlaceStatusRepository.GetParkingPlaceStatusById(parkingPlace.StatusId);

            if(status == null)
            {
                return new BaseResponse<ParkingPlaceResponse>
                {
                    IsSuccess = false,
                    Message = "Status parking mesta ne postoji.",
                    Data = []
                };
            }

            var parkingPlaceResponse = new ParkingPlaceResponse
            {
                Id = parkingPlace.Id,
                Name = parkingPlace.Name,
                FloorNumber = parkingPlace.FloorNumber,
                Rate = parkingPlace.Rate,
                Status = status
            };

            return new BaseResponse<ParkingPlaceResponse>
            {
                IsSuccess = true,
                Message = "Uspešno pronađeno parking mesto.",
                Data = [parkingPlaceResponse]
            };
        }

        public async Task<BaseResponse<ParkingPlaceResponse>> UpdateParkingPlace(long id, ParkingPlaceStatus status)
        {
            var parkingPlace = await parkingPlaceRepository.GetParkingPlace(id);

            if (parkingPlace == null)
            {
                return new BaseResponse<ParkingPlaceResponse>
                {
                    IsSuccess = false,
                    Message = "Parking mesto ne postoji.",
                    Data = []
                };
            }

            parkingPlace.Status = status;

            await parkingPlaceRepository.UpdateParkingPlace(parkingPlace);

            return new BaseResponse<ParkingPlaceResponse>
            {
                IsSuccess = true,
                Message = "Uspešno izmenjeno parking mesto.",
                Data = []
            };
        }
    }
}
