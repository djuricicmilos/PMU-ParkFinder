using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Imgbb;

namespace ParkFinder.Services.Interfaces
{
    public interface IImageService
    {
        Task<BaseResponse<ImgbbResponse>> UploadProfileImage(IFormFile file, long id);
        Task<BaseResponse<ImgbbResponse>> UploadCarImage(IFormFile file, long id);
    }
}
