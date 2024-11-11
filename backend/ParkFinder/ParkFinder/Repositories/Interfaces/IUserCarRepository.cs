using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IUserCarRepository
    {
        Task<UserCar> AddUserCar(UserCar userCar);
    }
}
