using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IUserRepository
    {
        Task<User> GetUserByEmail(string email);
        Task<User> AddUser(User user);
    }
}
