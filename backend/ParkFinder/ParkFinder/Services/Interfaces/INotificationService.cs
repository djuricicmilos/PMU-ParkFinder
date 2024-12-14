using ParkFinder.DTOs.Responses;
using ParkFinder.DTOs.Responses.Notification;

namespace ParkFinder.Services.Interfaces
{
    public interface INotificationService
    {
        Task<BaseResponse<NotificationResponse>> addNotification(long reservationId, string message);
    }
}
