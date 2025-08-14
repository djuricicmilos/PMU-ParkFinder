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

        Task<Reservation> GetReservationById(long id);

        Task<Reservation> DeleteCar(long id);

        Task<Reservation> GetActiveReservationByParkingPlaceId(long id);

        Task<Reservation> UpdateReservation(Reservation reservation);

        Task<List<Reservation>> GetAllReservationsByParkingPlaceId(long parkingPlaceId);
    }
}
