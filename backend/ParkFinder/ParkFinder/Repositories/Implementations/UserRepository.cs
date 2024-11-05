using System.Security.Cryptography;
using System.Text;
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

        public async Task<User> GetUserById(long id)
        {
            return await dbContext.User.FirstOrDefaultAsync(x => x.Id == id);
        }

        public async Task<User> UpdateUser(User user)
        {
            dbContext.Update(user);
            await dbContext.SaveChangesAsync(); 
            return user;
        }

        public async Task<User> UploadProfileImage(long userId, string profileImageUrl)
        {
            var user = await this.dbContext.User.FindAsync(userId);
            if (user != null)
            {
                user.ImageUrl = profileImageUrl;

                await dbContext.SaveChangesAsync();

                return user;
            }

            return null;
        }
    }
}
