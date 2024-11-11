using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Cors.Infrastructure;
using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.User;
using ParkFinder.DTOs.Responses.User;
using ParkFinder.DTOs.Responses;
using ParkFinder.Services.Implementations;
using ParkFinder.Services.Interfaces;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.DTOs.Requests.Car;

namespace ParkFinder.Controllers
{
    [Route("api/[Controller]")]
    [ApiController]
    public class CarController : ControllerBase
    {
        private readonly ICarService carService;
        public CarController(ICarService carService)
        {
            this.carService = carService;

        }

        [Authorize]
        [HttpPost("addCar")]
        public async Task<BaseResponse<GetCarResponse>> AddCar([FromQuery] AddCarRequest request)
        {
            return await carService.AddCar(request);
        }
    }
}
