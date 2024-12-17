using Microsoft.AspNetCore.SignalR;
using Microsoft.EntityFrameworkCore;
using ParkFinder.Data;
using ParkFinder.Models;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class ReservationExpirationService : BackgroundService
    {
        private readonly IServiceProvider _serviceProvider;

        public ReservationExpirationService(IServiceProvider serviceProvider)
        {
            _serviceProvider = serviceProvider;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            while (!stoppingToken.IsCancellationRequested)
            {
                using (var scope = _serviceProvider.CreateScope())
                {
                    var dbContext = scope.ServiceProvider.GetRequiredService<DataContext>();
                    var notificationService = scope.ServiceProvider.GetRequiredService<INotificationService>();
                    var now = DateTime.UtcNow; /////// mozda bude pravilo problem na serveru

                    Console.WriteLine($"Current time used in query: {now}");

                    Console.WriteLine($"UTC time: {DateTime.UtcNow}");


                    var expiredReservations = await dbContext.Reservation
                        .Include(r => r.ParkingPlace)
                        .ThenInclude(p => p.Status)
                        .Where(r => r.EndTime <= now && r.IsActive == true)
                        .ToListAsync();

                    Console.WriteLine($"Found {expiredReservations.Count} expired reservations.");

                    foreach (var reservation in expiredReservations)
                    {
                        reservation.IsActive = false;
                        //ako mesto nije taken da stavi da bude free
                        if(reservation.ParkingPlace.Status.Id != 3)
                        {
                            var freeStatus = await dbContext.ParkingPlaceStatus.FirstOrDefaultAsync(p => p.Id == 1);

                            if (freeStatus == null)
                            {
                                Console.WriteLine("Free status not found in ParkingPlaceStatus table.");
                            }
                            else
                            {
                                reservation.ParkingPlace.Status = freeStatus;

                                await notificationService.addNotification(reservation.Id, "Vasa rezervacija je istekla.");

                                if(reservation.ParkingPlace != null)
                                {
                                    await notificationService.UpdateParkingPlace(reservation.ParkingPlace);
                                    Console.WriteLine($"Notifikacija poslata za update parkinga {reservation.ParkingPlace.ParkingId}");
                                }
                            }

                        }
                    }

                    try
                    {
                        await dbContext.SaveChangesAsync();
                        Console.WriteLine("Changes saved successfully.");
                    }
                    catch (Exception ex)
                    {
                        Console.WriteLine($"Error saving changes: {ex.Message}");
                    }

                }

                await Task.Delay(TimeSpan.FromMinutes(1), stoppingToken);
            }
        }

    }
}
