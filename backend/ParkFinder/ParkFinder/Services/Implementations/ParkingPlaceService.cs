using ParkFinder.DTOs.Responses.ParkingPlace;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ParkingPlaceService : IParkingPlaceService
    {
        private readonly IParkingPlaceRepository parkingPlaceRepository;
        public ParkingPlaceService(IParkingPlaceRepository parkingPlaceRepository)
        {
            this.parkingPlaceRepository = parkingPlaceRepository;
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
                Name = place.Name,
                FloorNumber = place.FloorNumber,
                Rate = place.Rate,
                Status = place.Status
            }).ToList();

            return response;
        }
    }
}
