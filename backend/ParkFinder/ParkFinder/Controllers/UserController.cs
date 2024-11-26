using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.DTOs.Requests.User;
using ParkFinder.DTOs.Responses;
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

        [Authorize]
        [HttpGet("getUser")]
        public async Task<BaseResponse<UserResponse>> GetUser([FromQuery] GetUserRequest request)
        {
            return await userService.GetUser(request.Id);
        }

        [Authorize]
        [HttpPut("updateUser")]
        public async Task<BaseResponse<UserResponse>> UpdateUser([FromBody] UpdateUserRequest request)
        {
            return await userService.UpdateUser(request.Id, request.Name, request.Password, request.LastName, request.PhoneNumber);
        }
        [Authorize]
        [HttpPut("updateUserPassword")]
        public async Task<BaseResponse<UserResponse>> UpdateUserPassword([FromBody] UpdateUserRequest request)
        {
            return await userService.UpdateUserPassword(request.Id, request.Password);
        }

        [Authorize]
        [HttpPost("verifyPassword")]
        public async Task<BaseResponse<VerifyPasswordResponse>> VerifyPassword([FromBody] VerifyPasswordRequest request)
        {
            return await userService.VerifyPassword(request.Id, request.Password);
        }
    }
}
