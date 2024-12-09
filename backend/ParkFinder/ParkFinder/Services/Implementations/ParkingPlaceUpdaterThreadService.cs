using ParkFinder.Repositories.Interfaces;
using System;
using System.Linq;
using System.Threading;
using System.Threading.Tasks;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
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
                var random = new Random();

                // Fetch all parking places with StatusId = 1
                var availableParkingPlacesForReserving = await parkingPlaceRepository.GetParkingPlacesByStatusId(1);
                var availableParkingPlacesForDeReserving = await parkingPlaceRepository.GetParkingPlacesByStatusId(4);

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
                    }
                }
                if (availableParkingPlacesForReserving.Any())
                {
                    // Select a random parking place
                    var parkingPlace = availableParkingPlacesForReserving[random.Next(availableParkingPlacesForReserving.Count)];

                    // Update its status
                    parkingPlace.StatusId = 4;
                    await parkingPlaceRepository.UpdateParkingPlace(parkingPlace);
                    Console.WriteLine("Automatski rezervisano");

                }
                if (availableParkingPlacesForDeReserving.Any() && (counter%2==0 || !availableParkingPlacesForReserving.Any()))
                {
                    var parkingPlace = availableParkingPlacesForDeReserving[random.Next(availableParkingPlacesForDeReserving.Count)];

                    // Update its status
                    parkingPlace.StatusId = 1;
                    await parkingPlaceRepository.UpdateParkingPlace(parkingPlace);
                    Console.WriteLine("Automatski odRezervisano");

                }
                counter++;

                await Task.Delay(TimeSpan.FromMinutes(1), stoppingToken);
            }
        }
    }

}
