using ParkFinder.DTOs.Responses.User;
using ParkFinder.DTOs.Responses;
using ParkFinder.Models;

namespace ParkFinder.Services.Interfaces
{
    public interface IUserService
    {
        Task<BaseResponse<UserResponse>> GetUser(long id);
        Task<BaseResponse<UserResponse>> UpdateUser(long id, string name, string password, string LastName, string PhoneNumber);
    }
}
