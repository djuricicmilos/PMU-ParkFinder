using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.DTOs.Responses;
using ParkFinder.Services.Interfaces;
using ParkFinder.DTOs.Responses.ParkingPlace;
using Microsoft.AspNetCore.Authorization;
using ParkFinder.DTOs.Requests.ParkingPlace;

namespace ParkFinder.Controllers
{
    [Route("api/[Controller]")]
    [ApiController]
    public class ParkingPlaceController : ControllerBase
    {
        private readonly IParkingPlaceService parkingPlaceService;
        public ParkingPlaceController(IParkingPlaceService parkingPlaceService)
        {
            this.parkingPlaceService = parkingPlaceService;
        }

        [Authorize]
        [HttpGet("getParkingPlace")]
        public async Task<BaseResponse<ParkingPlaceResponse>> GetParking([FromQuery] long id)
        {
            return await parkingPlaceService.GetParkingPlace(id);
        }

        [Authorize]
        [HttpPost("updateRateParkingPlace")]
        public async Task<BaseResponse<ParkingPlaceResponse>> UpdateRateParkingPlace([FromBody] ParkingPlaceRequest request)
        {
            return await parkingPlaceService.UpdateRateParkingPlace(request);
        }
    }
}
