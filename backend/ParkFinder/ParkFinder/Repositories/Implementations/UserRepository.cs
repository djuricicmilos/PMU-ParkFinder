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

        public async Task<User> UpdateUser(long id, string name, string password, string LastName, string PhoneNumber)
        {

            var user = await dbContext.User.FirstOrDefaultAsync(x => x.Id == id);


            if (user != null)
            {
                byte[] hash, salt;
                this.CreatePasswordHashSalt(password, out hash, out salt);

                user.Name = name;
                user.PhoneNumber = PhoneNumber;
                user.PasswordHash = hash;
                user.PasswordSalt = salt;
                user.LastName = LastName;
                await dbContext.SaveChangesAsync();
                return user;

            }
            else
            {
                return await dbContext.User.FirstOrDefaultAsync(x => x.Id == id);
            }
            
        }
        private void CreatePasswordHashSalt(string password, out byte[] passwordHash, out byte[] passwordSalt)
        {
            using (var hmac = new HMACSHA512())
            {
                // Generate a random salt
                passwordSalt = hmac.Key;

                // Compute the hash of the password using the salt
                passwordHash = hmac.ComputeHash(Encoding.UTF8.GetBytes(password));
            }
        }

    }
}
