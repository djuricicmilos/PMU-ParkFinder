using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IUserRepository
    {
        Task<User> GetUserByEmail(string email);

        Task<User> UploadProfileImage(long userId, string profileImageUrl);
    }
}
