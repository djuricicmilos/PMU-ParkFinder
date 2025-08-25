using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.DTOs.Requests.Car;

namespace ParkFinder.Services.Interfaces
{
    public interface ICarService
    {
        Task<BaseResponse<GetCarResponse>> AddCar(AddCarRequest request);

        Task<BaseResponse<GetCarsByUserIdResponse>> GetCarsByUserId(GetCarsByUserIdRequest request);

        Task<BaseResponse<GetCarsByUserIdResponse>> DeleteCar(GetCarsByUserIdRequest request);
        Task<BaseResponse<GetCarsByUserIdResponse>> GetCarById(GetCarsByUserIdRequest request);
        Task<BaseResponse<GetCarResponse>> UpdateCar(AddCarRequest request);
        Task<BaseResponse<GetCarResponse>> UpdateCarWithImage(AddCarRequest request, IFormFile file);

    }
}
