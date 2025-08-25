using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.SignalR;
using ParkFinder.Services.Interfaces;
using System.Collections.Concurrent;
using System.Diagnostics;

namespace ParkFinder.Services.Implementations
{
    [Authorize(AuthenticationSchemes = JwtBearerDefaults.AuthenticationScheme)]
    public class NotificationHub : Hub<INotificationClient>
    {
        public static ConcurrentDictionary<long, List<string>> UserConnections = new ConcurrentDictionary<long, List<string>>();

        public override async Task OnConnectedAsync()
        {
            Trace.TraceInformation("MapHub started. ID: {0}", Context.ConnectionId);
            var httpContext = Context.GetHttpContext();
            var _tokenService = (IAuthService)httpContext.RequestServices.GetService(typeof(IAuthService));
            var token = httpContext.Request.Headers["Authorization"].FirstOrDefault()?.Split(" ").Last();
            var userID = _tokenService.GetUserIdFromToken(token);
            Console.WriteLine(userID + "ONCOnnectedAsync metoda u NotificationHub-u");

            if (userID != null)
            {
                // Try to get a List of existing user connections from the cache
                List<string> existingUserConnectionIds;

                // Try to get a List of existing user connections from the cache
                if (!UserConnections.TryGetValue(userID, out existingUserConnectionIds))
                {
                    // If the user is not found, create a new list for their connections
                    existingUserConnectionIds = new List<string>();

                    // Add the new list to the dictionary
                    UserConnections.TryAdd(userID, existingUserConnectionIds);
                }

                // Add the connection ID to the user's list of connections
                existingUserConnectionIds.Add(Context.ConnectionId);


                // Add to the global dictionary of connected users
                //await Clients.Client(Context.ConnectionId).send($"Connected users: {string.Join(", ", UserConnections.Keys)}");

            }
            else
            {
                // Handle the case where the username couldn't be extracted from the token
                // This might happen if the token is invalid or missing
                // You can log an error or handle it in any other appropriate way
                Console.WriteLine("Failed to extract username from JWT token.");
            }

            await base.OnConnectedAsync();
        }

        public override async Task OnDisconnectedAsync(Exception exception)
        {
            var httpContext = Context.GetHttpContext();
            var token = httpContext.Request.Headers["Authorization"].FirstOrDefault()?.Split(" ").Last();

            var _tokenService = (IAuthService)httpContext.RequestServices.GetService(typeof(IAuthService));
            var userID = _tokenService.GetUserIdFromToken(token);

            List<string> existingUserConnectionIds;
            UserConnections.TryGetValue(userID, out existingUserConnectionIds);

            // remove the connection id from the List 
            existingUserConnectionIds.Remove(Context.ConnectionId);

            // If there are no connection ids in the List, delete the user from the global cache (ConnectedUsers).
            if (existingUserConnectionIds.Count == 0)
            {
                // if there are no connections for the user,
                // just delete the userName key from the ConnectedUsers concurent dictionary
                List<string> garbage; // to be collected by the Garbage Collector
                UserConnections.TryRemove(userID, out garbage);
            }
            Console.WriteLine("gasim----------------------------------------------------------------ds---sd-sd-sd-sd-s-d");
            await base.OnDisconnectedAsync(exception);
        }

        public async Task JoinParkingGroup(long parkingId)
        {
            await Groups.AddToGroupAsync(Context.ConnectionId, $"parking_{parkingId}");
            Console.WriteLine($"Korisnik {Context.ConnectionId} se priključio grupi parking_{parkingId}");
        }

        public async Task LeaveParkingGroup(long parkingId)
        {
            await Groups.RemoveFromGroupAsync(Context.ConnectionId, $"parking_{parkingId}");
            Console.WriteLine($"Korisnik {Context.ConnectionId} je napustio grupu parking_{parkingId}");
        }

        public async Task JoinParkingPlaceGroup(long parkingPlaceId)
        {
            await Groups.AddToGroupAsync(Context.ConnectionId, $"parkingPlace_{parkingPlaceId}");
            Console.WriteLine($"Korisnik {Context.ConnectionId} se priključio grupi parkingPlace_{parkingPlaceId}");
        }

        public async Task LeaveParkingPlaceGroup(long parkingPlaceId)
        {
            await Groups.RemoveFromGroupAsync(Context.ConnectionId, $"parkingPlace_{parkingPlaceId}");
            Console.WriteLine($"Korisnik {Context.ConnectionId} je napustio grupu parkingPlace_{parkingPlaceId}");
        }

        public async Task JoinParkingSearchGroup(long parkingId)
        {
            await Groups.AddToGroupAsync(Context.ConnectionId, $"parkingSearch_{parkingId}");
            Console.WriteLine($"Korisnik {Context.ConnectionId} se priključio grupi parkingSearch_{parkingId}");
        }

        public async Task LeaveParkingSearchGroup(long parkingId)
        {
            await Groups.RemoveFromGroupAsync(Context.ConnectionId, $"parkingSearch_{parkingId}");
            Console.WriteLine($"Korisnik {Context.ConnectionId} je napustio grupu parkingSearch_{parkingId}");
        }
    }
}
