using MailKit;
using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Imgbb;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using System.Text.Json;
using ParkFinder.Models;
using System.Net.Http;

namespace ParkFinder.Services.Implementations
{
    public class ImageService : IImageService
    {
        private readonly IUserRepository userRepository;
        private readonly ICarRepository carRepository;
        private readonly HttpClient httpClient;

        public ImageService(IUserRepository userRepository, ICarRepository carRepository, IHttpClientFactory httpClientFactory)
        {
            this.userRepository = userRepository;
            this.carRepository = carRepository;
            httpClient = httpClientFactory.CreateClient();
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

            var formData = new MultipartFormDataContent();
            formData.Add(new StreamContent(file.OpenReadStream()), "image", file.FileName);

            var response = await httpClient.PostAsync("https://api.imgbb.com/1/upload?key=afcd7f5aeb0c470c90f01fd06eebf619", formData);

            if (response.IsSuccessStatusCode)
            {
                var json = await response.Content.ReadAsStringAsync();
                var result = JsonSerializer.Deserialize<ImgbbResponse>(json);

                var user = await userRepository.GetUserById(id);
                if (user != null)
                {
                    user.ImageUrl = result.data.display_url;
                    var updatedUser = await userRepository.UpdateUser(user);

                    if (updatedUser != null)
                    {
                        return new BaseResponse<ImgbbResponse>
                        {
                            IsSuccess = true,
                            Message = "Uspešno ste dodali sliku.",
                            Data = [result]
                        };
                    }
                    else
                    {
                        return new BaseResponse<ImgbbResponse>
                        {
                            IsSuccess = false,
                            Message = "Ažuriranje korisnika nije uspelo.",
                            Data = []
                        };
                    }
                }
                else
                {
                    return new BaseResponse<ImgbbResponse>
                    {
                        IsSuccess = false,
                        Message = "Traženi korisnik nije pronađen.",
                        Data = []
                    };
                }
            }
            else
            {
                return new BaseResponse<ImgbbResponse>
                {
                    IsSuccess = false,
                    Message = "Server je obradio Vaš zahtev i odbio Vas.",
                    Data = []
                };
            }
        }

        public async Task<BaseResponse<ImgbbResponse>> UploadCarImage(IFormFile file, long id)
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

            var formData = new MultipartFormDataContent();
            formData.Add(new StreamContent(file.OpenReadStream()), "image", file.FileName);

            var response = await httpClient.PostAsync("https://api.imgbb.com/1/upload?key=afcd7f5aeb0c470c90f01fd06eebf619", formData);

            if (response.IsSuccessStatusCode)
            {
                var json = await response.Content.ReadAsStringAsync();
                var result = JsonSerializer.Deserialize<ImgbbResponse>(json);

                var car = await carRepository.GetCarById(id);
                if (car != null)
                {
                    car.ImageUrl = result.data.display_url;
                    var updatedCar = await carRepository.UpdateCar(car);

                    if (updatedCar != null)
                    {
                        return new BaseResponse<ImgbbResponse>
                        {
                            IsSuccess = true,
                            Message = "Uspešno ste dodali sliku.",
                            Data = [result]
                        };
                    }
                    else
                    {
                        return new BaseResponse<ImgbbResponse>
                        {
                            IsSuccess = false,
                            Message = "Ažuriranje automobila nije uspelo.",
                            Data = []
                        };
                    }
                }
                else
                {
                    return new BaseResponse<ImgbbResponse>
                    {
                        IsSuccess = false,
                        Message = "Traženi automobil nije pronađen.",
                        Data = []
                    };
                }
            }
            else
            {
                return new BaseResponse<ImgbbResponse>
                {
                    IsSuccess = false,
                    Message = "Server je obradio Vaš zahtev i odbio Vas.",
                    Data = []
                };
            }
        }
    }
}
