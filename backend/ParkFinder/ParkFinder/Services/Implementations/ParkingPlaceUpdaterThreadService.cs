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
                System.Console.WriteLine("DA");
                var random = new Random();

                // Fetch all parking places with StatusId = 1
                var availableParkingPlaces = await parkingPlaceRepository.GetParkingPlacesByStatusId(1);

                if (availableParkingPlaces.Any())
                {
                    // Select a random parking place
                    var parkingPlace = availableParkingPlaces[random.Next(availableParkingPlaces.Count)];

                    // Update its status
                    parkingPlace.StatusId = 2;
                    await parkingPlaceRepository.UpdateParkingPlace(parkingPlace);
                }

                // Wait for 1 minute
                await Task.Delay(TimeSpan.FromMinutes(1), stoppingToken);
            }
        }
    }

}
