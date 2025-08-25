using ParkFinder.Repositories.Interfaces;
using System;
using System.Linq;
using System.Threading;
using System.Threading.Tasks;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using ParkFinder.Services.Interfaces;
using ParkFinder.Models;
namespace ParkFinder.Services.Implementations
{
public class ParkingPlaceUpdaterThreadService : BackgroundService
    {
        private readonly IServiceScopeFactory _serviceScopeFactory;
        private int counter = 0;
        public ParkingPlaceUpdaterThreadService(IServiceScopeFactory serviceScopeFactory)
        {
            _serviceScopeFactory = serviceScopeFactory;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            while (!stoppingToken.IsCancellationRequested)
            {
                using var scope = _serviceScopeFactory.CreateScope();
                var parkingPlaceRepository = scope.ServiceProvider.GetRequiredService<IParkingPlaceRepository>();
                var reservationRepository = scope.ServiceProvider.GetRequiredService<IReservationRepository>();
                var notificationService = scope.ServiceProvider.GetRequiredService<INotificationService>();

                var random = new Random();

                var allParkingPlaces = await parkingPlaceRepository.GetAllParkingPlaces();

                // Separate parking places by status
                var availableParkingPlacesForReserving = allParkingPlaces.Where(p => p.StatusId == 1 || p.StatusId == 2).ToList();
                var availableParkingPlacesForDeReserving = allParkingPlaces.Where(p => p.StatusId == 3).ToList();

                if (availableParkingPlacesForReserving.Count < 2)
                {
                    // Determine how many additional places need to be changed to StatusId = 1
                    int placesToConvert = availableParkingPlacesForDeReserving.Count / 2;

                    for (int i = 0; i < placesToConvert; i++)
                    {
                        // Randomly select a parking place
                        var parkingPlace = availableParkingPlacesForDeReserving[random.Next(availableParkingPlacesForDeReserving.Count)];

                        // Update its status
                        parkingPlace.StatusId = 1;
                        await parkingPlaceRepository.UpdateParkingPlace(parkingPlace);
                        availableParkingPlacesForDeReserving.Remove(parkingPlace); // Avoid selecting the same place
                        Console.WriteLine("Automatski odRezervisano na zahtev za balans");

                        await notificationService.UpdateParkingPlace(parkingPlace);
                        Console.WriteLine($"Notifikacija poslata za update parkinga {parkingPlace.ParkingId}");
                    }
                }
                if (availableParkingPlacesForReserving.Any())
                {
                    // Select a random parking place
                    var parkingPlace = availableParkingPlacesForReserving[random.Next(availableParkingPlacesForReserving.Count)];

                    if(parkingPlace.StatusId == 2) // rezervisano parking mesto
                    {
                        var reservation = await reservationRepository.GetActiveReservationByParkingPlaceId(parkingPlace.Id);

                        if (reservation != null)
                        {
                            Console.WriteLine("----------- REZERVACIJA -----------");
                            Console.WriteLine(reservation);

                            reservation.IsActive = false;
                            await reservationRepository.UpdateReservation(reservation);

                            // Notify user about the occupation of their reserved parking place
                            await notificationService.addNotification(reservation.Id, $"Parking mesto {parkingPlace.Name} koje ste rezervisali sada je zauzeto.");
                            Console.WriteLine($"Notifikacija poslata za parking mesto {parkingPlace.Name}, zauzeto tokom rezervacije.");
                        }
                    }

                    // Update its status
                    parkingPlace.StatusId = 3;
                    await parkingPlaceRepository.UpdateParkingPlace(parkingPlace);
                    Console.WriteLine("Automatski rezervisano");

                    await notificationService.UpdateParkingPlace(parkingPlace);
                    Console.WriteLine($"Notifikacija poslata za update parkinga {parkingPlace.ParkingId}");
                }
                if (availableParkingPlacesForDeReserving.Any() && (counter%2==0 || !availableParkingPlacesForReserving.Any()))
                {
                    var parkingPlace = availableParkingPlacesForDeReserving[random.Next(availableParkingPlacesForDeReserving.Count)];

                    // Update its status
                    parkingPlace.StatusId = 1;
                    await parkingPlaceRepository.UpdateParkingPlace(parkingPlace);
                    Console.WriteLine("Automatski odRezervisano");

                    await notificationService.UpdateParkingPlace(parkingPlace);
                    Console.WriteLine($"Notifikacija poslata za update parkinga {parkingPlace.ParkingId}");

                }
                counter++;

                await Task.Delay(TimeSpan.FromMinutes(1), stoppingToken);
            }
        }
    }

}
