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
        private readonly IHubContext<NotificationHub, INotificationClient> hubContext;

        public NotificationService(INotificationRepository notificationRepository, IReservationRepository reservationRepository, IHubContext<NotificationHub, INotificationClient> hubContext)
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
                    UserId = newNotification.Reservation.User.Id,
                    CreatedAt = newNotification.CreatedAt
                };

                var baseNotificationResponse = new BaseResponse<NotificationResponse>
                {
                    IsSuccess = true,
                    Message = message,
                    Data = [notificationResponse]
                };

                if (NotificationHub.UserConnections.ContainsKey(newNotification.Reservation.User.Id))
                {
                    Console.WriteLine("newNotification.Reservation.User.Id");
                    Console.WriteLine(newNotification.Reservation.User.Id);
                    foreach (var connection in NotificationHub.UserConnections[newNotification.Reservation.User.Id])
                    {

                        await hubContext.Clients.Client(connection).send(baseNotificationResponse.Message);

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
    }
}
