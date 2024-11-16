using ParkFinder.DTOs.Requests.Parking;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ParkingService : IParkingService
    {
        private readonly IParkingRepository parkingRepository;
        public ParkingService(IParkingRepository parkingRepository)
        {
            this.parkingRepository = parkingRepository;
        }

        public async Task<BaseResponse<ParkingResponse>> GetParking()
        {
            var parking = await parkingRepository.GetParking(); 

            if(parking != null)
            {
                var response = new ParkingResponse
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
                };

                return new BaseResponse<ParkingResponse>
                {
                    IsSuccess = true,
                    Message = "Uspesno nadjen parking.",
                    Data = [response]
                };
            }
            else
            {
                return new BaseResponse<ParkingResponse>
                {
                    IsSuccess = false,
                    Message = "Parking nije pronadjen.",
                    Data = []
                };
            }
        }

        public async Task<BaseResponse<ParkingResponse>> GetNearestParkings(GetNearestParkingsRequest req)
        {
            var parkings = await parkingRepository.GetNearestParkings(req.Latitude, req.Longitude, 500);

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
