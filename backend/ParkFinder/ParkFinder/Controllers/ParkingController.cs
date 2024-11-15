using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.User;
using ParkFinder.DTOs.Responses;
using ParkFinder.Services.Interfaces;
using ParkFinder.DTOs.Responses.Parking;
using ParkFinder.DTOs.Requests.Parking;

namespace ParkFinder.Controllers
{
    [Route("api/[Controller]")]
    [ApiController]
    public class ParkingController : Controller
    {
        private readonly IParkingService parkingService;
        public ParkingController(IParkingService parkingService)
        {
            this.parkingService = parkingService;
        }

        [HttpGet("getParking")]
        public async Task<BaseResponse<ParkingResponse>> GetParking([FromQuery] long id)
        {
            return await parkingService.GetParking();
        }

        [HttpGet("getNearestParking")]
        public async Task<BaseResponse<ParkingResponse>> GetNearestParkings([FromQuery] GetNearestParkingsRequest req)
        {
            return await parkingService.GetNearestParkings(req);
        }
    }
}
