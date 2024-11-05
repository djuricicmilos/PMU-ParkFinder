using MailKit;
using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Imgbb;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using System.Text.Json;
using ParkFinder.Models;

namespace ParkFinder.Services.Implementations
{
    public class ImageService : IImageService
    {
        private readonly IUserRepository userRepository;
        public ImageService(IUserRepository userRepository)
        {
            this.userRepository = userRepository;
        }

        public async Task<BaseResponse<ImgbbResponse>> UploadProfileImage(IFormFile file, long id)
        {

            if (file == null || file.Length == 0)
            {
                return new BaseResponse<ImgbbResponse>
                {
                    IsSuccess = false,
                    Message = "Fajl nije selektovan.",
                    Data = []
                };
            }

            if (file.Length > (3 * 1024 * 1024))
            {
                return new BaseResponse<ImgbbResponse>
                {
                    IsSuccess = false,
                    Message = "Veličina fajla prevazilazi dozvoljenu veličinu od 3MB.",
                    Data = []
                };
            }

            if (!file.ContentType.StartsWith("image"))
            {
                return new BaseResponse<ImgbbResponse>
                {
                    IsSuccess = false,
                    Message = "Izabrani fajl nije slika.",
                    Data = []
                };
            }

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
                        return new BaseResponse<ImgbbResponse>
                        {
                            IsSuccess = true,
                            Message = "Uspešno ste dodali sliku.",
                            Data = [result]
                        };
                    }
                }
                else
                {
                    return new BaseResponse<ImgbbResponse>
                    {
                        IsSuccess = false,
                        Message = "Server je prihvatio Vašu sliku, ali trenutno nije u mogućnosti da je sačuva.",
                        Data = []
                    };
                }
            }

            return new BaseResponse<ImgbbResponse>
            {
                IsSuccess = false,
                Message = "Nažalost server ne može da prihvati Vašu sliku trenutno.",
                Data = []
            };
        }
    }
}
