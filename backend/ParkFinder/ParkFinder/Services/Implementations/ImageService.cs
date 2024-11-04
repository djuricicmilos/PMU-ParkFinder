using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Responses.Imgbb;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using System.Text.Json;

namespace ParkFinder.Services.Implementations
{
    public class ImageService : IImageService
    {
        private readonly IUserRepository userRepository;
        public ImageService(IUserRepository userRepository)
        {
            this.userRepository = userRepository;
        }

        public async Task<ImgbbResponse> UploadProfileImage(IFormFile file, long id)
        {
            using (var client = new HttpClient())
            {
                var formData = new MultipartFormDataContent();
                formData.Add(new StreamContent(file.OpenReadStream()), "image", file.FileName);

                var response = await client.PostAsync("https://api.imgbb.com/1/upload?key=afcd7f5aeb0c470c90f01fd06eebf619", formData);

                if (response.IsSuccessStatusCode)
                {
                    var json = await response.Content.ReadAsStringAsync();
                    var result = JsonSerializer.Deserialize<ImgbbResponse>(json);

                    var user = await userRepository.UploadProfileImage(id, result.data.display_url);
                    if (user != null)
                    {
                        {
                            return result;
                        }
                    }
                }
                else
                {
                    return null;
                }
            }

            return null;
        }
    }
}
