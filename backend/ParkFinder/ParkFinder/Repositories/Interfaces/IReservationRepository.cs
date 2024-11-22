using ParkFinder.DTOs.Requests.Reservation;
using ParkFinder.DTOs.Responses.Reservation;
using ParkFinder.DTOs.Responses;
using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface IReservationRepository
    {
        Task<Reservation> AddReservation(Reservation reservation);

        Task<List<Reservation>> GetReservationsByUserId(long Id);

    }
}
