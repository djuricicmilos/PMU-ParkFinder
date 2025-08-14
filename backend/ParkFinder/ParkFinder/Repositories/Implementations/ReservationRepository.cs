using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class ReservationRepository : IReservationRepository
    {
        private readonly DataContext dbContext;

        public ReservationRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }

        public async Task<Reservation> AddReservation(Reservation reservation)
        {
            dbContext.Reservation.Add(reservation);
            await dbContext.SaveChangesAsync();

            return reservation;
        }
        public async Task<List<Reservation>> GetReservationsByUserId(long Id)
        {
            return await dbContext.Reservation.Where(x => x.UserId == Id).ToListAsync();
        }

        public async Task<Reservation> DeleteCar(long Id)
        {
            var reservation = await dbContext.Reservation.FirstOrDefaultAsync(x => x.Id == Id);
            if (reservation == null)
                return null;
            dbContext.Reservation.Remove(reservation);
            await dbContext.SaveChangesAsync();

            return reservation;
        }

        public async Task<Reservation> GetReservationById(long id)
        {
            return await dbContext.Reservation.FirstOrDefaultAsync(x => x.Id == id);
        }

        public async Task<Reservation> GetActiveReservationByParkingPlaceId(long id)
        {
            return await dbContext.Reservation
                .Where(reservation => reservation.ParkingPlaceId == id &&
                                      reservation.IsActive == true &&
                                      DateTime.UtcNow >= reservation.StartTime &&
                                      DateTime.UtcNow <= reservation.EndTime)
                .FirstOrDefaultAsync();
        }

        public async Task<Reservation> UpdateReservation(Reservation reservation)
        {
            dbContext.Update(reservation);
            await dbContext.SaveChangesAsync();
            return reservation;
        }

        public async Task<List<Reservation>> GetAllReservationsByParkingPlaceId(long parkingPlaceId)
        {
            return await dbContext.Reservation.Where(x => x.ParkingPlaceId == parkingPlaceId).ToListAsync();
        }
    }
}
