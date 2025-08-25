using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Notification;
using ParkFinder.Models;

namespace ParkFinder.Services.Interfaces
{
    public interface INotificationService
    {
        Task<BaseResponse<NotificationResponse>> addNotification(long reservationId, string message);
        Task UpdateParkingPlace(ParkingPlace parkingPlace);
    }
}
