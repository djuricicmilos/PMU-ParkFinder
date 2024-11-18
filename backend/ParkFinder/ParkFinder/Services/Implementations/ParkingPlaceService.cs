using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using ParkFinder.Repositories.Implementations;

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

            if (parkingPlaces != null && parkingPlaces.Any())
            {
                var statusIds = parkingPlaces.Select(p => p.StatusId).Distinct();
                var statuses = await parkingPlaceStatusRepository.GetStatusesByIds(statusIds);

                // Mapiranje odgovora
                var response = parkingPlaces.Select(place => new ParkingPlaceResponse
                {
                    Name = place.Name,
                    FloorNumber = place.FloorNumber,
                    Rate = place.Rate,
                    Status = statuses.FirstOrDefault(s => place.StatusId == s.Id)
                }).ToList();

                return response;
            }
            else
            {
                return new List<ParkingPlaceResponse>();
            }
        }
    }
}
