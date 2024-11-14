using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface ICarRepository
    {
        Task<Car> UpdateCar(Car car);
        Task<Car> GetCarById(long id);
        Task<Car> AddCar(Car car);
        Task<List<Car>> GetCarsByUserId(long Id);
        Task<Car> DeleteCar(long Id);


    }
}
