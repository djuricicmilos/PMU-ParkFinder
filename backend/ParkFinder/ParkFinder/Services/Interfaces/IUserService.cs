using ParkFinder.Models;

namespace ParkFinder.Services.Interfaces
{
    public interface IUserService
    {
        Task<User> GetUser(long id);

        Task<User> UpdateUser(User user);

    }
}
