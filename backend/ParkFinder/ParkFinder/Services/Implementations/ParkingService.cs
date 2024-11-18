using ParkFinder.DTOs.Requests.Parking;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ParkingService : IParkingService
    {
        private readonly IParkingRepository parkingRepository;
        private readonly IParkingPlaceService parkingPlaceService;
        public ParkingService(IParkingRepository parkingRepository, IParkingPlaceService parkingPlaceService)
        {
            this.parkingRepository = parkingRepository;
            this.parkingPlaceService = parkingPlaceService;
        }

        public async Task<BaseResponse<ParkingFullResponse>> GetDataAboutParking(long id)
        {
            var parking = await parkingRepository.GetParkingById(id); 

            if(parking != null)
            {
                var parkingPlaces = await parkingPlaceService.GetDataAboutPlacesOnParking(id);

                var numberOfFreePlaces = parkingPlaces.Count(place => place.Status.Id == 1);

                var response = new ParkingFullResponse
                {
                    Name = parking.Name,
                    Address = parking.Adress,
                    ClosingTime = parking.ClosingTime,
                    ImageUrl = parking.ImageUrl,
                    NumberOfFloors = parking.NumberOfFloors,
                    OpeningTime = parking.OpeningTime,
                    Latitude = parking.ParkingGeometry.Coordinate.Y,
                    Longitude = parking.ParkingGeometry.Coordinate.X,
                    NumberOfFreePlaces = numberOfFreePlaces,
                    ParkingPlaces = parkingPlaces
                };

                return new BaseResponse<ParkingFullResponse>
                {
                    IsSuccess = true,
                    Message = "Uspesno nadjen parking.",
                    Data = [response]
                };
            }
            else
            {
                return new BaseResponse<ParkingFullResponse>
                {
                    IsSuccess = false,
                    Message = "Parking nije pronadjen.",
                    Data = []
                };
            }
        }

        public async Task<BaseResponse<ParkingResponse>> GetNearestParkings(double lat, double lng)
        {
            var parkings = await parkingRepository.GetNearestParkings(lat, lng, 500);

            if (parkings.Any())
            {
                var response = parkings.Select(parking => new ParkingResponse
                {
                    Id = parking.Id,
                    Name = parking.Name,
                    Adress = parking.Adress,
                    ClosingTime = parking.ClosingTime,
                    ImageUrl = parking.ImageUrl,
                    NumberOfFloors = parking.NumberOfFloors,
                    OpeningTime = parking.OpeningTime,
                    Latitude = parking.ParkingGeometry.Coordinate.Y,
                    Longitude = parking.ParkingGeometry.Coordinate.X
                }).ToList();

                return new BaseResponse<ParkingResponse>
                {
                    IsSuccess = true,
                    Message = "Uspešno pronađeni parkinzi.",
                    Data = response
                };
            }
            else
            {
                return new BaseResponse<ParkingResponse>
                {
                    IsSuccess = false,
                    Message = "Nema parkinga u blizini.",
                    Data = null
                };
            }
        }
    }
}
