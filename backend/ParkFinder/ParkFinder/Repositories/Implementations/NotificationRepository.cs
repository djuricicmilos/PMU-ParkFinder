using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Repositories.Interfaces;

namespace ParkFinder.Repositories.Implementations
{
    public class NotificationRepository : INotificationRepository
    {
        private readonly DataContext dbContext;

        public NotificationRepository(DataContext dbContext)
        {
            this.dbContext = dbContext;
        }

        public async Task<Notification> GetNotificationById(long id)
        {
            return await dbContext.Notification.FirstOrDefaultAsync(p => p.Id == id);
        }

        public async Task<Notification> AddNotification(Notification notification)
        {
            dbContext.Notification.Add(notification);
            await dbContext.SaveChangesAsync();

            return notification;
        }
    }
}
