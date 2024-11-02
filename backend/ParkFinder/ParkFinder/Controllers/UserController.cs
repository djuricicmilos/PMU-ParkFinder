using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.DTOs.Requests.User;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses.User;
using ParkFinder.Services.Interfaces;
namespace ParkFinder.Controllers
{
    [Route("api/[Controller]")]
    [ApiController]
    public class UserController : ControllerBase
    {
        private readonly IUserService userService;
        public UserController(IUserService userService)
        {
            this.userService = userService;

        }


        [HttpGet("GetUser")]
        public async Task<IActionResult> GetUser([FromQuery] GetUserRequest request)
        {
            var user = await userService.GetUser(request.Id);
            if (user == null)
            {
                return Unauthorized("Korisnik nije pronađen");
            }
            else
            {
                GetUserResponse response = new GetUserResponse();
                response.Id = user.Id;
                response.Message = "Nadjen korisnik";
                response.Email = user.Email;
                response.Name = user.Name;
                response.LastName = user.LastName;
                response.PhoneNumber = user.PhoneNumber;

                return Ok(response);
            }

        }
        [HttpPut("UpdateUser")]
        public async Task<IActionResult> UpdateUser(UpdateUserRequest request)
        {
            var user = await userService.GetUser(request.Id);
            if (user == null)
            {
                return Unauthorized("Korisnik nije pronađen");
            }
            else
            {
                UpdateUserResponse response = new UpdateUserResponse();
                response.Id = user.Id;
                response.Message = "Update-ovan korisnik";
                response.Email = user.Email;
                response.Name = user.Name;
                response.LastName = user.LastName;
                response.PhoneNumber = user.PhoneNumber;

                return Ok(response);
            }

        }
    }
}
