using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.Services.Interfaces;
namespace ParkFinder.Controllers
{
    [Route("api/[Controller]")]
    [ApiController]
    public class AuthController:ControllerBase
    {
        private readonly IAuthService authService;
        private readonly ITokenService tokenService;
        public AuthController(IAuthService authService,ITokenService tokenService) 
        {
            this.authService = authService;
            this.tokenService = tokenService;
        }


        [HttpPost("login")]
        public async Task<IActionResult> Login(LoginRequest request)
        {
            var user = await authService.Login(request.Email, request.Password);
            if (user == null)
            {
                return Unauthorized("Korisnik nije pronađen");
            }
            else
            {
                LoginResponse response = new LoginResponse();
                response.Message = "Uspešno prijavljen korisnik.";
                response.Token = tokenService.generateToken(user.Email, user.Id);
                return Ok(response);
            }

        }
    }
}
