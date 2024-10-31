using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.DTOs.Requests.Email;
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
        private readonly IEmailService emailService;
        public AuthController(IAuthService authService,ITokenService tokenService, IEmailService emailService) 
        {
            this.authService = authService;
            this.tokenService = tokenService;
            this.emailService = emailService;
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

        [HttpPost("register")]
        public async Task<IActionResult> Register(RegisterRequest request)
        {
            var user = await authService.Register(request);

            EmailRequest emailRequest = new EmailRequest
            {
                To = request.Email,
                Subject = "Park App Account Verification",
                Body = $"Thank you for registering. Verify your account by clicking the link: http://softeng.pmf.kg.ac.rs:10218/api/User/verify?token={user.VerificationToken}"
            };

            //emailService.SendEmail(emailRequest);

            return Ok();
        }
    }
}
