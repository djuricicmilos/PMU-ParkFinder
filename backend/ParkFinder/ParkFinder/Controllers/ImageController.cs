using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Imgbb;
using ParkFinder.Services.Interfaces;
using System.Text.Json;

namespace ParkFinder.Controllers
{
    public class ImageController : ControllerBase
    {
        private readonly IImageService imageService;

        public ImageController(IImageService imageService)
        {
            this.imageService = imageService;
        }

        [Authorize]
        [HttpPost("upload-profile-image/{id}")]
        public async Task<BaseResponse<ImgbbResponse>> UploadProfileImage(IFormFile file, long id)
        {
            return await imageService.UploadProfileImage(file, id);
        }

        [Authorize]
        [HttpPost("upload-car-image/{id}")]
        public async Task<BaseResponse<ImgbbResponse>> UploadCarImage(IFormFile file, long id)
        {
            return await imageService.UploadCarImage(file, id);
        }

        [Authorize]
        [HttpPost("api/upload-profile-image/{id}")]
        public async Task<BaseResponse<ImgbbResponse>> UploadApiProfileImage(IFormFile file, long id)
        {
            return await imageService.UploadProfileImage(file, id);
        }
    }

}
