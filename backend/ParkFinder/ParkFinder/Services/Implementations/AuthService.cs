using System.IdentityModel.Tokens.Jwt;
using System.Security.Cryptography;
using Microsoft.IdentityModel.Tokens;
using System.Text;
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
        private readonly IConfiguration configuration;

        public AuthService(IUserRepository userRepository, ITokenService tokenService, IEmailService emailService, IConfiguration configuration)
        {
            this.userRepository = userRepository;
            this.tokenService = tokenService;
            this.emailService = emailService;
            this.configuration = configuration;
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
                        Token = tokenService.generateToken(user.Id)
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
        public bool VerifyPasswordHash(string password, byte[] passwordHash, byte[] passwordSalt)
        {
            using (var hmac = new HMACSHA512(passwordSalt))
            {
                var computedHash = hmac.ComputeHash(System.Text.Encoding.UTF8.GetBytes(password));
                return computedHash.SequenceEqual(passwordHash);
            }
        }

        public async Task<BaseResponse<RegisterResponse>> Register(RegisterRequest request)
        {
            CreatePasswordHash(request.Password, out byte[] passwordHash, out byte[] passwordSalt);
            var verificationCode = new Random().Next(1000, 9999).ToString();

            var user = new User
            {
                Name = request.Name,
                LastName = request.LastName,
                Email = request.Email,
                PhoneNumber = request.PhoneNumber,
                PasswordHash = passwordHash,
                PasswordSalt = passwordSalt,
                VerificationCode = verificationCode
            };

            var userCheck = await userRepository.GetUserByEmail(user.Email);

            if(userCheck != null)
            {
                return new BaseResponse<RegisterResponse> { 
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
                    Body = $"Hvala što ste se registrovali!. Vaš verifikacioni kod: {user.VerificationCode}"
                };

                emailService.SendEmail(emailRequest);

                var registerResponse = new RegisterResponse
                {
                    Email = newUser.Email
                };

                return new BaseResponse<RegisterResponse>
                {
                    IsSuccess = true,
                    Message = "Uspešno registrovan korisnik.",
                    Data = [registerResponse]
                };
            }
            else
            {
                return new BaseResponse<RegisterResponse>
                {
                    IsSuccess = false,
                    Message = "Neuspešna registracija korisnika.",
                    Data = []
                };
            }
        }

        public async Task<BaseResponse<UserResponse>> VerifyUser(VerifyUserRequest request)
        {
            var user = await userRepository.GetUserByEmail(request.Email);

            if (user == null)
            {
                return new BaseResponse<UserResponse>
                {
                    IsSuccess = false,
                    Message = "Ne postoji korisnik sa datom e-mail adresom.",
                    Data = []
                };
            }
            else
            {
                if (!user.VerificationCode.Equals(request.VerificationCode))
                {
                    return new BaseResponse<UserResponse>
                    {
                        IsSuccess = false,
                        Message = "Pogrešili ste kod. Pokušajte ponovo.",
                        Data = []
                    };
                }
                else
                {

                    return new BaseResponse<UserResponse>
                    {
                        IsSuccess = true,
                        Message = "Uspešno ste verifikovali Vaš nalog.",
                        Data = []
                    };
                }
            }
        }

        public long GetUserIdFromToken(string token)
        {
            Console.WriteLine("TOKEN AVAVAV ");
            Console.WriteLine(token);
            var tokenHandler = new JwtSecurityTokenHandler();
            var key = Encoding.UTF8.GetBytes(configuration["JwtSettings:Key"]);

            try
            {
                tokenHandler.ValidateToken(token, new TokenValidationParameters
                {
                    ValidateIssuerSigningKey = true,
                    IssuerSigningKey = new SymmetricSecurityKey(key),
                    ValidateIssuer = false,
                    ValidateAudience = false,
                    ValidateLifetime = false,
                    ClockSkew = TimeSpan.Zero
                }, out SecurityToken validatedToken);

                var jwtToken = (JwtSecurityToken)validatedToken;
                var userId = long.Parse(jwtToken.Claims.First(claim => claim.Type == "nameid").Value);

                return userId;
            }
            catch
            {
                // Validation failed
                throw new Exception("Greska! Id korisnika ne moze da se dobije iz tokena");
            }
        }



        public void CreatePasswordHash(string password, out byte[] passwordHash, out byte[] passwordSalt)
        {
            using (var hmac = new HMACSHA512())
            {
                passwordSalt = hmac.Key;
                passwordHash = hmac.ComputeHash(System.Text.Encoding.UTF8.GetBytes(password));
            }
        }
    }
}
