using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Auth;
using ParkFinder.DTOs.Responses.User;
using ParkFinder.Models;

namespace ParkFinder.Services.Interfaces
{
    public interface IAuthService
    {
        Task<BaseResponse<LoginResponse>> Login(string email, string password);
        Task<BaseResponse<RegisterResponse>> Register(RegisterRequest request);
        Task<BaseResponse<UserResponse>> VerifyUser(VerifyUserRequest request);
        void CreatePasswordHash(string password, out byte[] passwordHash, out byte[] passwordSalt);
        bool VerifyPasswordHash(string password, byte[] passwordHash, byte[] passwordSalt);
        public long GetUserIdFromToken(string token);
    }
}
