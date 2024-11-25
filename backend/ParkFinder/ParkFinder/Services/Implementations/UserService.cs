using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using System.Security.Cryptography;
using System.Text;
using ParkFinder.DTOs.Responses.User;
using System.Runtime.InteropServices;
using Microsoft.AspNetCore.Hosting.Server;

namespace ParkFinder.Services.Implementations
{
    public class UserService:IUserService
    {
        private readonly IUserRepository userRepository;
        private readonly IAuthService authService;
        public UserService(IUserRepository userRepository, IAuthService authService)
        {
            this.userRepository = userRepository;
            this.authService = authService;
        }

        public async Task<BaseResponse<UserResponse>> GetUser(long id)
        {
            var user = await userRepository.GetUserById(id);
            
            if (user == null)
            {
                return new BaseResponse<UserResponse>
                {
                    IsSuccess = false,
                    Message = "Korisnik ne postoji.",
                    Data = []
                };
            }
            else
            {
                var userResponse = new UserResponse
                {
                    Name = user.Name,
                    LastName = user.LastName,
                    Email = user.Email,
                    PhoneNumber = user.PhoneNumber,
                    ImageUrl = user.ImageUrl
                };

                return new BaseResponse<UserResponse>
                {
                    IsSuccess = true,
                    Message = "Korisnik je pronadjen.",
                    Data = [userResponse]
                };
            }
        }

        public async Task<BaseResponse<UserResponse>> UpdateUser(long id, string name, string password, string lastName, string phoneNumber)
        {
            var user = await userRepository.GetUserById(id);

            if (user == null)
            {
                return new BaseResponse<UserResponse>
                {
                    IsSuccess = false,
                    Message = "Korisnik ne postoji.",
                    Data = []
                };
            }
            else
            {
                authService.CreatePasswordHash(password, out byte[] passwordHash, out byte[] passwordSalt);

                user.Name = name;
                user.LastName = lastName;
                user.PhoneNumber = phoneNumber;


                var updatedUser = await userRepository.UpdateUser(user);

                if (updatedUser == null)
                {
                    return new BaseResponse<UserResponse>
                    {
                        IsSuccess = false,
                        Message = "Neuspešna izmena podataka.",
                        Data = []
                    };
                }
                else
                {
                    var userResponse = new UserResponse
                    {
                        Name = updatedUser.Name,
                        LastName = updatedUser.LastName,
                        Email = updatedUser.Email,
                        PhoneNumber = updatedUser.PhoneNumber,
                        ImageUrl = updatedUser.ImageUrl
                    };

                    return new BaseResponse<UserResponse>
                    {
                        IsSuccess = true,
                        Message = "Uspešna izmena podataka.",
                        Data = [userResponse]
                    };
                }
            }
        }
        public async Task<BaseResponse<UserResponse>> UpdateUserPassword(long id, string password)
        {
            var user = await userRepository.GetUserById(id);

            if (user == null)
            {
                return new BaseResponse<UserResponse>
                {
                    IsSuccess = false,
                    Message = "Korisnik ne postoji.",
                    Data = []
                };
            }
            else
            {
                authService.CreatePasswordHash(password, out byte[] passwordHash, out byte[] passwordSalt);


                user.PasswordHash = passwordHash;
                user.PasswordSalt = passwordSalt;

                var updatedUser = await userRepository.UpdateUser(user);

                if (updatedUser == null)
                {
                    return new BaseResponse<UserResponse>
                    {
                        IsSuccess = false,
                        Message = "Neuspešna izmena lozinke.",
                        Data = []
                    };
                }
                else
                {
                    var userResponse = new UserResponse
                    {
                        Name = updatedUser.Name,
                        LastName = updatedUser.LastName,
                        Email = updatedUser.Email,
                        PhoneNumber = updatedUser.PhoneNumber,
                        ImageUrl = updatedUser.ImageUrl
                    };

                    return new BaseResponse<UserResponse>
                    {
                        IsSuccess = true,
                        Message = "Uspešna izmena lozinke.",
                        Data = [userResponse]
                    };
                }
            }
        }


        public async Task<BaseResponse<VerifyPasswordResponse>> VerifyPassword(long id, string password)
        {
            var user = await userRepository.GetUserById(id);
            if (user == null)
            {
                return new BaseResponse<VerifyPasswordResponse>
                {
                    IsSuccess = false,
                    Message = "Korisnik ne postoji.",
                    Data = []
                };
            }
            else
            {

                VerifyPasswordResponse response;
                if (authService.VerifyPasswordHash(password,user.PasswordHash,user.PasswordSalt))
                    response = new VerifyPasswordResponse
                    {
                        CorrectPassword = true
                    };
                else
                    response = new VerifyPasswordResponse
                    {
                        CorrectPassword = false
                    };

                return new BaseResponse<VerifyPasswordResponse>
                {
                    IsSuccess = true,
                    Message = "Vracena provera lozinke",
                    Data = [response]
                };

            }
        }

    }
}
