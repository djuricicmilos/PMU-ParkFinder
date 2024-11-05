using System.Security.Cryptography;
using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.DTOs.Requests.Email;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses.User;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class AuthService : IAuthService
    {
        private readonly IUserRepository userRepository;
        private readonly ITokenService tokenService;
        private readonly IEmailService emailService;

        public AuthService(IUserRepository userRepository, ITokenService tokenService, IEmailService emailService)
        {
            this.userRepository = userRepository;
            this.tokenService = tokenService;
            this.emailService = emailService;
        }

        public async Task<BaseResponse<LoginResponse>> Login(string email, string password)
        {
            var user = await userRepository.GetUserByEmail(email);

            if (user == null)
            { 
                return new BaseResponse<LoginResponse>
                {
                    IsSuccess = false,
                    Message = "Korisnik ne postoji.",
                    Data = []
                };
            }
            else
            {
                if (!VerifyPasswordHash(password, user.PasswordHash, user.PasswordSalt))
                {
                    return new BaseResponse<LoginResponse>
                    {
                        IsSuccess = false,
                        Message = "Pogrešna šifra.",
                        Data = []
                    };
                }
                else
                {
                    var loginResponse = new LoginResponse
                    {
                        Token = tokenService.generateToken(user.Email, user.Id)
                    };

                    return new BaseResponse<LoginResponse>
                    {
                        IsSuccess = true,
                        Message = "Uspešno ulogovan korisnik.",
                        Data = [loginResponse]
                    };
                }
            }
        }
        private bool VerifyPasswordHash(string password, byte[] passwordHash, byte[] passwordSalt)
        {
            using (var hmac = new HMACSHA512(passwordSalt))
            {
                var computedHash = hmac.ComputeHash(System.Text.Encoding.UTF8.GetBytes(password));
                return computedHash.SequenceEqual(passwordHash);
            }
        }

        public async Task<BaseResponse<UserResponse>> Register(RegisterRequest request)
        {
            CreatePasswordHash(request.Password, out byte[] passwordHash, out byte[] passwordSalt);

            var user = new User
            {
                Name = request.Name,
                LastName = request.LastName,
                Email = request.Email,
                PhoneNumber = request.PhoneNumber,
                PasswordHash = passwordHash,
                PasswordSalt = passwordSalt
            };

            var userCheck = await userRepository.GetUserByEmail(user.Email);

            if(userCheck != null)
            {
                return new BaseResponse<UserResponse> { 
                    IsSuccess = false,
                    Message = "Korisnik već postoji.",
                    Data = []
                };
            }

            var newUser =  await userRepository.AddUser(user);

            if (newUser != null)
            {
                EmailRequest emailRequest = new EmailRequest
                {
                    To = request.Email,
                    Subject = "Park App verifikacija naloga",
                    Body = $"Hvala što ste se registrovali!. Vaš verifikacioni kod: {user.VerificationToken}"
                };

                emailService.SendEmail(emailRequest);

                return new BaseResponse<UserResponse>
                {
                    IsSuccess = true,
                    Message = "Uspešno registrovan korisnik.",
                    Data = []
                };
            }
            else
            {
                return new BaseResponse<UserResponse>
                {
                    IsSuccess = false,
                    Message = "Neuspešna registracija korisnika.",
                    Data = []
                };
            }
        }

        private void CreatePasswordHash(string password, out byte[] passwordHash, out byte[] passwordSalt)
        {
            using (var hmac = new HMACSHA512())
            {
                passwordSalt = hmac.Key;
                passwordHash = hmac.ComputeHash(System.Text.Encoding.UTF8.GetBytes(password));
            }
        }

        private string CreateRandomToken()
        {
            return Convert.ToHexString(RandomNumberGenerator.GetBytes(64));
        }
    }
}
