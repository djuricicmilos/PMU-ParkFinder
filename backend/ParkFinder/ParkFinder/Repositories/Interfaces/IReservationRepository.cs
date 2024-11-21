using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IReservationRepository
    {
        Task<List<Reservation>> GetReservationsByUserId(long Id);

    }
}
