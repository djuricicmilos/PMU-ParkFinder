using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Responses.Imgbb;

namespace ParkFinder.Services.Interfaces
{
    public interface IImageService
    {
        Task<ImgbbResponse> UploadProfileImage(IFormFile file, long id);
    }
}
