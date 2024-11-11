using ParkFinder.DTOs.Requests.Car;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class CarService : ICarService
    {
        private readonly ICarRepository carRepository;
        private readonly IUserService userService;

        public CarService(ICarRepository carRepository, IUserService userService)
        {
            this.carRepository = carRepository;
            this.userService = userService;
        }

        public async Task<BaseResponse<GetCarResponse>> AddCar(AddCarRequest request)
        {
            var userResponse = await userService.GetUser(request.UserId);

            if(userResponse.IsSuccess == false)
            {
                return new BaseResponse<GetCarResponse>
                {
                    IsSuccess = false,
                    Message = "Korisnik ne postoji.",
                    Data = []
                };
            }

            var car = new Car
            {
                Brand = request.Brand,
                PlateNumber = request.PlateNumber,
                ImageUrl = "",
                UserId = request.UserId,
            };

            var newCar = await carRepository.AddCar(car);

            if(newCar != null)
            {
                return new BaseResponse<GetCarResponse>
                {
                    IsSuccess = true,
                    Message = "Uspešno dodato vozilo.",
                    Data = []
                };
            }  
            else
            {
                return new BaseResponse<GetCarResponse>
                {
                    IsSuccess = false,
                    Message = "Neuspešno dodavanje vozila.",
                    Data = []
                };
            }
        }
    }
}
