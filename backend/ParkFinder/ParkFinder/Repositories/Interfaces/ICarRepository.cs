using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface ICarRepository
    {
        Task<Car> UpdateCar(Car car);
        Task<Car> GetCarById(long id);
        Task<Car> AddCar(Car car);
    }
}
