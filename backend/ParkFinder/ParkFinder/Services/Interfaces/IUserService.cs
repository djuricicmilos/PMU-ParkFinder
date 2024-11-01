using ParkFinder.Models;

namespace ParkFinder.Services.Interfaces
{
    public interface IUserService
    {
        Task<User> GetUser(string email);

    }
}
