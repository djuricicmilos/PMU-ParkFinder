using System.Xml.Linq;
using Org.BouncyCastle.Asn1.Ocsp;
using ParkFinder.DTOs.Requests.Car;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.DTOs.Responses.User;
using ParkFinder.Models;
using ParkFinder.Repositories.Implementations;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class CarService : ICarService
    {
        private readonly ICarRepository carRepository;
        private readonly IUserService userService;
        private readonly IImageService imageService;

        public CarService(ICarRepository carRepository, IUserService userService, IImageService imageService)
        {
            this.carRepository = carRepository;
            this.userService = userService;
            this.imageService = imageService;
        }

        public async Task<BaseResponse<GetCarResponse>> AddCar(AddCarRequest request)
        {
            var userResponse = await userService.GetUser(request.UserId);

            if (userResponse.IsSuccess == false)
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

            if (newCar != null)
            {

                var carResponse = new GetCarResponse
                {
                    Id= newCar.Id
                };
                return new BaseResponse<GetCarResponse>
                {
                    IsSuccess = true,
                    Message = "Uspešno dodato vozilo.",
                    Data = [carResponse]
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
        public async Task<BaseResponse<GetCarsByUserIdResponse>> GetCarsByUserId(GetCarsByUserIdRequest request)
        {
            var response = new BaseResponse<GetCarsByUserIdResponse>();
            try
            {
                // Fetch cars from the repository
                var cars = await carRepository.GetCarsByUserId(request.Id);

                var carResponses = cars.Select(car => new GetCarsByUserIdResponse
                {
                    Id = car.Id,
                    PlateNumber = car.PlateNumber,
                    Brand = car.Brand,
                    ImageUrl = car.ImageUrl,
                    UserId = car.UserId
                }).ToList();

                response.IsSuccess = true;
                response.Message = "Vracena su kola.";
                response.Data = carResponses;
            }

            catch (Exception ex)
            {
                response.IsSuccess = false;
                response.Message = $"Desila se greska";
                response.Data = null;
            }
            return response;
        }
        public async Task<BaseResponse<GetCarsByUserIdResponse>> DeleteCar(GetCarsByUserIdRequest request)
        {
            var car = await carRepository.GetCarById(request.Id);
            if (car == null)
            {
                return new BaseResponse<GetCarsByUserIdResponse>
                {
                    IsSuccess = false,
                    Message = "Kola ne postoje.",
                    Data = []
                };
            }
            else
            {
                await carRepository.DeleteCar(request.Id);

                var getCarsRequest = new GetCarsByUserIdRequest
                {
                    Id = car.UserId
                };

                var response = await GetCarsByUserId(getCarsRequest);

                return response;
            }
        }

        public async Task<BaseResponse<GetCarsByUserIdResponse>> GetCarById(GetCarsByUserIdRequest request)
        {
            var response = new BaseResponse<GetCarsByUserIdResponse>();
            try
            {
                // Fetch cars from the repository
                var car = await carRepository.GetCarById(request.Id);
                var carResponse = new GetCarsByUserIdResponse
                {
                    Id = car.Id,
                    PlateNumber = car.PlateNumber,
                    Brand = car.Brand,
                    ImageUrl = car.ImageUrl,
                    UserId = car.UserId
                };

                response.IsSuccess = true;
                response.Message = "Vracena su kola.";
                response.Data = [carResponse];
            }

            catch (Exception ex)
            {
                response.IsSuccess = false;
                response.Message = $"Desila se greska";
                response.Data = null;
            }
            return response;
        }

        public async Task<BaseResponse<GetCarResponse>> UpdateCar(AddCarRequest request)
        {
            var response = new BaseResponse<GetCarResponse>();
            try
            {
                var car = await carRepository.GetCarById(request.UserId);
                car.Brand = request.Brand;
                car.PlateNumber = request.PlateNumber;

                var car2 = await carRepository.UpdateCar(car);

                var carResponse = new GetCarResponse
                {
                    Id = car.Id,
                };

                response.Data = [carResponse];
                response.IsSuccess = true;
                response.Message = "Vracena su kola";
            }

            catch (Exception ex)
            {
                response.IsSuccess = false;
                response.Message = $"Desila se greska";
                response.Data = null;
            }
            return response;
        }

        public async Task<BaseResponse<GetCarResponse>> UpdateCarWithImage(AddCarRequest request, IFormFile file)
        {
            var response = new BaseResponse<GetCarResponse>();
            try
            {
                var car = await carRepository.GetCarById(request.UserId);
                car.Brand = request.Brand;
                car.PlateNumber = request.PlateNumber;

                var car2 = await carRepository.UpdateCar(car);

                var carResponse = new GetCarResponse
                {
                    Id = car.Id,
                };

                response.Data = [carResponse];

                var imageResponse = await imageService.UploadCarImage(file, request.UserId);

                if (imageResponse.IsSuccess)
                {
                    response.IsSuccess = true;
                    response.Message = "Vracena su kola sa slikom.";
                }
                else
                {
                    response.IsSuccess = false;
                    response.Message = "Greska pri cuvanju slike.";
                }
            }

            catch (Exception ex)
            {
                response.IsSuccess = false;
                response.Message = $"Desila se greska";
                response.Data = null;
            }
            return response;
        }
    }
}
