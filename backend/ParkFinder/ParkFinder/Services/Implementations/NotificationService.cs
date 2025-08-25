using Microsoft.EntityFrameworkCore;
using ParkFinder.DTOs.Responses.Notification;
using ParkFinder.DTOs.Responses;
using ParkFinder.Repositories.Implementations;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Interfaces;
using Org.BouncyCastle.Asn1.Ocsp;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.Models;
using Microsoft.AspNetCore.SignalR;

namespace ParkFinder.Services.Implementations
{
    public class NotificationService : INotificationService
    {
        private readonly INotificationRepository notificationRepository;
        private readonly IReservationRepository reservationRepository;
        private readonly IHubContext<NotificationHub> hubContext;

        public NotificationService(INotificationRepository notificationRepository, IReservationRepository reservationRepository, IHubContext<NotificationHub> hubContext)
        {
            this.notificationRepository = notificationRepository;
            this.reservationRepository = reservationRepository;
            this.hubContext = hubContext;
        }
        
        public async Task<BaseResponse<NotificationResponse>> addNotification(long reservationId, string message)
        {
            var reservation = await reservationRepository.GetReservationById(reservationId);

            if (reservation == null)
            {
                return new BaseResponse<NotificationResponse>
                {
                    IsSuccess = false,
                    Message = "Rezervacija ne postoji.",
                    Data = []
                };
            }

            var notification = new Notification
            {
                ReservationId = reservationId,
                CreatedAt = DateTime.Now
            };

            var newNotification = await notificationRepository.AddNotification(notification);

            if (newNotification != null)
            {
                var notificationResponse = new NotificationResponse
                {
                    ParkingPlaceId = newNotification.Reservation.ParkingPlaceId,
                    UserId = newNotification.Reservation.UserId,
                    CreatedAt = newNotification.CreatedAt
                };

                var baseNotificationResponse = new BaseResponse<NotificationResponse>
                {
                    IsSuccess = true,
                    Message = message,
                    Data = [notificationResponse]
                };

                if (NotificationHub.UserConnections.ContainsKey(newNotification.Reservation.UserId))
                {
                    Console.WriteLine("newNotification.Reservation.User.Id");
                    Console.WriteLine(newNotification.Reservation.UserId);
                    foreach (var connection in NotificationHub.UserConnections[newNotification.Reservation.UserId])
                    {

                        await hubContext.Clients.Client(connection).SendAsync("send", baseNotificationResponse.Message);

                    }
                }

                return baseNotificationResponse;
            }
            else
            {
                return new BaseResponse<NotificationResponse>
                {
                    IsSuccess = false,
                    Message = "Neuspešno dodavanje notifikacije.",
                    Data = []
                };
            }
        }

        public async Task UpdateParkingPlace(ParkingPlace parkingPlace)
        {
            // Logika za ažuriranje statusa parking mesta u bazi (primer)
            Console.WriteLine($"Status parking mesta {parkingPlace.Name} na parkingu {parkingPlace.ParkingId} je promenjen");

            // Slanje obaveštenja korisnicima u odgovarajućoj grupi
            await hubContext.Clients.Group($"parking_{parkingPlace.ParkingId}")
                                     .SendAsync("updateParkingPlace", parkingPlace);

            await hubContext.Clients.Group($"parkingPlace_{parkingPlace.Id}")
                                    .SendAsync("updateStatusParkingPlace", parkingPlace);

            await hubContext.Clients.Group($"parkingSearch_{parkingPlace.ParkingId}")
                                    .SendAsync("updateParkingSearch", parkingPlace);

            Console.WriteLine($"Obaveštenje poslato za parking_{parkingPlace.ParkingId}");
        }
    }
}
