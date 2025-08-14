using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.Models;
using ParkFinder.Repositories.Implementations;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ParkingService : IParkingService
    {
        private readonly IParkingRepository parkingRepository;
        private readonly IParkingPlaceService parkingPlaceService;
        private object reservation;

        public ParkingService(IParkingRepository parkingRepository, IParkingPlaceService parkingPlaceService)
        {
            this.parkingRepository = parkingRepository;
            this.parkingPlaceService = parkingPlaceService;
        }

        public async Task<BaseResponse<ParkingFullResponse>> GetDataAboutParking(long parkingId)
        {
            var parking = await parkingRepository.GetParkingById(parkingId); 

            if(parking != null)
            {
                var parkingPlaces = await parkingPlaceService.GetDataAboutPlacesOnParking(parkingId);

                var numberOfFreePlaces = parkingPlaces.Count(place => place.Status.Id == 1);

                var response = new ParkingFullResponse
                {
                    Name = parking.Name,
                    Address = parking.Address,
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

        public async Task<BaseResponse<List<FrequentlyVisitedParkingsResponse>>> GetFrequentlyVisitedParkings(long userId)
        {
            var reservations = await parkingRepository.GetReservationsByUserId(userId);
            var parkings = new List<Parking>();

            if (reservations != null)
            {
                var parkingPlaceIds = reservations
                .Select(r => r.ParkingPlaceId)
                .ToList();
                foreach (var placeId in parkingPlaceIds)
                {
                    var parkingPlace = await parkingRepository.GetParkingPlaceById(placeId);
                    if (parkingPlace != null)
                    {
                        var parkingId = parkingPlace.ParkingId;
                        var parking = await parkingRepository.GetParkingById(parkingId);
                        if(parking != null)
                            parkings.Add(parking);
                    }
                }
            }

            if (parkings != null)
            {
                var parkingCounts = parkings
                .GroupBy(p => p.Id)
                .Select(g => new
                {
                    Count = g.Count(),
                    Parking = g.First()
                })
                .OrderByDescending(g => g.Count)
                .ToList();

                var response = parkingCounts
                .Select(g => new FrequentlyVisitedParkingsResponse
                {
                    Count = g.Count,
                    Parking = new ParkingResponse
                    {
                        Id = g.Parking.Id,
                        Name = g.Parking.Name,
                        NumberOfFloors = g.Parking.NumberOfFloors,
                        Address = g.Parking.Address,
                        OpeningTime = g.Parking.OpeningTime,
                        ClosingTime = g.Parking.ClosingTime,
                        ImageUrl = g.Parking.ImageUrl
                    }
                })
                .ToList();

                return new BaseResponse<List<FrequentlyVisitedParkingsResponse>>
                {
                    IsSuccess = true,
                    Message = "Uspesno nadjen parking.",
                    Data = [response]
                };
            }
            else
            {
                return new BaseResponse<List<FrequentlyVisitedParkingsResponse>>
                {
                    IsSuccess = false,
                    Message = "Parkinzi nisu pronadjeni. ParkingService->GetDataAboutPlacesOnParking",
                    Data = []
                };
            }
        }

        public async Task<BaseResponse<ParkingResponse>> GetNearestParkings(double lat, double lng)
        {
            var parkings = await parkingRepository.GetNearestParkings(lat, lng, 500);

            if (parkings.Any())
            {
                var response = new List<ParkingResponse>();

                foreach (var parking in parkings)
                {
                    var parkingPlaces = await parkingPlaceService.GetDataAboutPlacesOnParking(parking.Id);
                    var numberOfFreePlaces = parkingPlaces.Count(place => place.Status.Id == 1);

                    response.Add(new ParkingResponse
                    {
                        Id = parking.Id,
                        Name = parking.Name,
                        Address = parking.Address,
                        ClosingTime = parking.ClosingTime,
                        ImageUrl = parking.ImageUrl,
                        NumberOfFloors = parking.NumberOfFloors,
                        OpeningTime = parking.OpeningTime,
                        Latitude = parking.ParkingGeometry.Coordinate.Y,
                        Longitude = parking.ParkingGeometry.Coordinate.X,
                        NumOfFreeParkingPlaces = numberOfFreePlaces
                    });
                }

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
