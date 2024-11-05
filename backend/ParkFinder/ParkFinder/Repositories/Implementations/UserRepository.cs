using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.DTOs.Requests.Auth;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class UserRepository:IUserRepository
    {
        private readonly DataContext dbContext;

        public UserRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }

        public async Task<User> GetUserByEmail(string email)
        {
            return await dbContext.User.FirstOrDefaultAsync(x => x.Email == email);
        }

        public async Task<User> AddUser(User user)
        {
            dbContext.User.Add(user);
            await dbContext.SaveChangesAsync();

            return user;
        }
    }
}
