using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class UserCarRepository : IUserCarRepository
    {
        private readonly DataContext dbContext;

        public UserCarRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }

        public async Task<UserCar> AddUserCar(UserCar userCar)
        {
            dbContext.UserCar.Add(userCar);
            await dbContext.SaveChangesAsync();

            return userCar;
        }
    }
}
