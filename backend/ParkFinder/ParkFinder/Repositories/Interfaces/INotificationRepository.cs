using ParkFinder.Models;

namespace ParkFinder.Repositories.Interfaces
{
    public interface INotificationRepository
    {
        Task<Notification> GetNotificationById(long id);
        Task<Notification> AddNotification(Notification notification);
    }
}
