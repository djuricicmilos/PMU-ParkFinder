using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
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

        public async Task<User> GetUserById(long id)
        {
            return await dbContext.User.FirstOrDefaultAsync(x => x.Id == id);
        }

        public async Task<User> UpdateUser(long id, string name, string LastName, string PhoneNumber)
        {
            // Retrieve the user with the specified ID
            var user = await dbContext.User.FirstOrDefaultAsync(x => x.Id == id);

            // Check if the user exists
            if (user != null)
            {
                // Update the name
                user.Name = name;
                user.PhoneNumber = PhoneNumber;
                user.LastName = LastName;
                // Save changes to the database
                await dbContext.SaveChangesAsync();
                return user;

            }
            else
            {
                return await dbContext.User.FirstOrDefaultAsync(x => x.Id == id);
            }
            
        }
    }
}
