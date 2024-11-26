using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class CarRepository: ICarRepository
    {
        private readonly DataContext dbContext;

        public CarRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }
        public async Task<Car> UpdateCar(Car car)
        {
            dbContext.Update(car);
            await dbContext.SaveChangesAsync();
            return car;
        }

        public async Task<Car> GetCarById(long id)
        {
            return await dbContext.Car.FirstOrDefaultAsync(x => x.Id == id);
        }

        public async Task<Car> AddCar(Car car)
        {
            dbContext.Car.Add(car);
            await dbContext.SaveChangesAsync();

            return car;
        }
        
        public async Task<List<Car>> GetCarsByUserId(long Id)
        {
            return await dbContext.Car.Where(x => x.UserId == Id).ToListAsync();
        }

        public async Task<Car> DeleteCar(long Id)
        {
            var car = await dbContext.Car.FirstOrDefaultAsync(x => x.Id == Id);
            if (car == null)
                return null;
            dbContext.Car.Remove(car);
            await dbContext.SaveChangesAsync();

            return car;
        }
    }
}
