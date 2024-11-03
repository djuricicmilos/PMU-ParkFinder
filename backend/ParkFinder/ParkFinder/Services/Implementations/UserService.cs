using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using System.Security.Cryptography;
using System.Text;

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

        public async Task<User> UpdateUser(long id,string name, string password, string LastName, string PhoneNumber)
        {
            var userVar = await userRepository.UpdateUser(id, name, password,  LastName,  PhoneNumber);
            if (userVar == null)
            {
                return null;
            }
            else
            {
                return userVar;
            }
        }
    }
}
