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

        public async Task<User> GetUser(long id)
        {
            var user = await userRepository.GetUserById(id);
            if (user == null)
            {
                return null;
            }
            else
            {
                return user;
            }
        }

        public Task<User> UpdateUser(User user)
        {
            throw new NotImplementedException();
        }
    }
}
