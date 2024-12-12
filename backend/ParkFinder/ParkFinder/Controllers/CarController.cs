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
        public async Task<BaseResponse<GetCarResponse>> AddCar([FromBody] AddCarRequest request)
        {
            return await carService.AddCar(request);
        }

        [Authorize]
        [HttpGet("GetCarsByUserId")]
        public async Task<BaseResponse<GetCarsByUserIdResponse>> GetCarsByUserId([FromQuery] GetCarsByUserIdRequest request)
        {
            return await carService.GetCarsByUserId(request);
        }

        [Authorize]
        [HttpGet("GetCarById")]
        public async Task<BaseResponse<GetCarsByUserIdResponse>> GetCarById([FromQuery] GetCarsByUserIdRequest request)
        {
            return await carService.GetCarById(request);
        }

        [Authorize]
        [HttpDelete("DeleteCarById")]
        public async Task<BaseResponse<GetCarsByUserIdResponse>> DeleteCarById([FromQuery] GetCarsByUserIdRequest request)
        {
            return await carService.DeleteCar(request);
        }

        [Authorize]
        [HttpPut("UpdateCar")]
        public async Task<BaseResponse<GetCarResponse>> UpdateCar([FromBody] AddCarRequest request)
        {
            return await carService.UpdateCar(request);
        }

        [Authorize]
        [HttpPut("UpdateCar/{carId}/{plateNumber}/{brand}")]
        public async Task<BaseResponse<GetCarResponse>> UpdateCarWithImage(long carId, string plateNumber, string brand, IFormFile file)
        {
            var request = new AddCarRequest
            {
                UserId = carId,
                Brand = brand,
                ImageUrl = "",
                PlateNumber = plateNumber
            };

            return await carService.UpdateCarWithImage(request, file);
        }

    }
}
