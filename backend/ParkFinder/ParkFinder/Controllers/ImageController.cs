using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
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
        public async Task<IActionResult> UploadProfileImage(IFormFile file, long id)
        {
            try
            {
                if (file == null || file.Length == 0)
                {
                    return BadRequest("File not selected.");
                }
                if (file.Length > (3 * 1024 * 1024))
                {
                    return BadRequest("File is too large. Maximum allowed size is 3MB.");
                }
                if (!file.ContentType.StartsWith("image"))
                {
                    return BadRequest("File is not an image.");
                }

                var result = await imageService.UploadProfileImage(file, id);
                if(result != null)
                {
                    return Ok(result);
                }
                else
                {
                    return BadRequest("Error uploading image.");
                }
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error uploading image: {ex.Message}");
            }
        }
    }

}
