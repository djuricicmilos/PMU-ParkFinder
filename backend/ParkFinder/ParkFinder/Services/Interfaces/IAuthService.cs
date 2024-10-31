using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.Models;

namespace ParkFinder.Services.Interfaces
{
    public interface IAuthService
    {
        Task<User> Login(string email, string password);
        Task<User> Register(RegisterRequest request);

    }
}
