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
    }
}
