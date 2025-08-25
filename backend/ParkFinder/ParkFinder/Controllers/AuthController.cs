using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses.User;
using ParkFinder.Models;
using ParkFinder.Services.Interfaces;
namespace ParkFinder.Controllers
{
    [Route("api/[Controller]")]
    [ApiController]
    public class AuthController : ControllerBase
    {
        private readonly IAuthService authService;

        public AuthController(IAuthService authService) 
        {
            this.authService = authService;
        }

        [HttpPost("login")]
        public async Task<BaseResponse<LoginResponse>> Login(LoginRequest request)
        {
            return await authService.Login(request.Email, request.Password);
        }

        [HttpPost("register")]
        public async Task<BaseResponse<RegisterResponse>> Register(RegisterRequest request)
        {
            return await authService.Register(request);
        }

        [HttpPost("verify-user")]
        public async Task<BaseResponse<UserResponse>> VerifyUser(VerifyUserRequest request)
        {
            return await authService.VerifyUser(request);
        }
    }
}
