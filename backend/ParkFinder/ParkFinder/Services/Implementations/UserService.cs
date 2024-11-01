using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using System.Security.Cryptography;

namespace ParkFinder.Services.Implementations
{
    public class UserService:IUserService
    {
        private readonly IUserRepository userRepository;
        public UserService(IUserRepository userRepository)
        {
            this.userRepository = userRepository;
        }

        public async Task<User> GetUser(string email)
        {
            var user = await userRepository.GetUserByEmail(email);
            if (user == null)
            {
                return null;
            }
            else
            {
                return user;
            }
        }

    }
}
