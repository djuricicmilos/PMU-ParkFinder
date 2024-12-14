using System.Security.Cryptography;
using System.Text.Json;
using Microsoft.EntityFrameworkCore;
using NetTopologySuite.Geometries;
using ParkFinder.Models;

namespace ParkFinder.Data
{
    public class DataContext : DbContext
    {
        public DataContext(DbContextOptions<DataContext> options) : base(options) {}
        public DbSet<User> User { get; set; }
        public DbSet<Car> Car { get; set; }
        public DbSet<Parking> Parking { get; set; }
        public DbSet<ParkingPlace> ParkingPlace { get; set; }
        public DbSet<ParkingPlaceStatus> ParkingPlaceStatus { get; set; }
        public DbSet<Reservation> Reservation { get; set; }
        public DbSet<Notification> Notification { get; set; }

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            modelBuilder.Entity<Car>()
                .HasOne(c => c.User)
                .WithMany(u => u.Cars)
                .HasForeignKey(c => c.UserId);

            modelBuilder.Entity<ParkingPlace>()
                .HasOne(p => p.Status)
                .WithMany()
                .HasForeignKey(p => p.StatusId);

            modelBuilder.Entity<ParkingPlace>()
                .HasOne(p => p.Parking)
                .WithMany(u => u.ParkingPlaces)
                .HasForeignKey(p => p.ParkingId);

            modelBuilder.Entity<Reservation>()
                .HasOne(r => r.User)
                .WithMany(u => u.Reservations)
                .HasForeignKey(r => r.UserId);

            modelBuilder.Entity<Reservation>()
                .HasOne(r => r.ParkingPlace)
                .WithMany(p => p.Reservations)
                .HasForeignKey(r => r.ParkingPlaceId);

            CreatePasswordHash("password", out byte[] passwordHash, out byte[] passwordSalt);

            modelBuilder.Entity<User>().HasData(
                new User { Id = 1, Email = "jana.b.2002@gmail.com",Name = "Jana", LastName="Brzakovic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, VerificationCode = "0000" },
                new User { Id = 2, Email = "djuricicmilos6@gmail.com",Name = "Milos", LastName="Djuricic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, VerificationCode = "0000" },
                new User { Id = 3, Email = "vuk@gmail.com",Name = "Vuk", LastName="Trajanovic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, VerificationCode = "0000" }

            );

            modelBuilder.Entity<Car>().HasData(
                new Car { Id = 1, PlateNumber = "KG123HK", Brand = "Fiat", ImageUrl = "https://i.ibb.co/GtR0c3G/14.jpg", UserId = 1 },
                new Car { Id = 2, PlateNumber = "KG456JK", Brand = "BMW", ImageUrl = "https://i.ibb.co/GtR0c3G/14.jpg",  UserId = 2 },
                new Car { Id = 3, PlateNumber = "KG345FS", Brand = "Audi", ImageUrl = "https://i.ibb.co/GtR0c3G/14.jpg", UserId = 3 }
            );

            modelBuilder.Entity<ParkingPlace>().HasData(
                new ParkingPlace { Id = 1, Name = "A1", FloorNumber = 0, Rate = 2, ParkingId = 1, StatusId = 1 },
                new ParkingPlace { Id = 2, Name = "A2", FloorNumber = 0, Rate = 3, ParkingId = 1, StatusId = 2 },
                new ParkingPlace { Id = 3, Name = "A3", FloorNumber = 0, Rate = 4, ParkingId = 1, StatusId = 2 },
                new ParkingPlace { Id = 4, Name = "A4", FloorNumber = 0, Rate = 5, ParkingId = 1, StatusId = 1 },
                new ParkingPlace { Id = 5, Name = "A5", FloorNumber = 0, Rate = 1, ParkingId = 1, StatusId = 3 },
                new ParkingPlace { Id = 6, Name = "A6", FloorNumber = 0, Rate = 2, ParkingId = 1, StatusId = 2 },
                new ParkingPlace { Id = 7, Name = "A7", FloorNumber = 0, Rate = 3, ParkingId = 1, StatusId = 4 },
                new ParkingPlace { Id = 8, Name = "A8", FloorNumber = 0, Rate = 4, ParkingId = 1, StatusId = 2 },
                new ParkingPlace { Id = 9, Name = "A9", FloorNumber = 0, Rate = 5, ParkingId = 1, StatusId = 3 },
                new ParkingPlace { Id = 10, Name = "A10", FloorNumber = 0, Rate = 5, ParkingId = 1, StatusId = 4 }
            );

            modelBuilder.Entity<ParkingPlaceStatus>().HasData(
                new ParkingPlace { Id = 1, Name = "FREE" },
                new ParkingPlace { Id = 2, Name = "RESERVED" },
                new ParkingPlace { Id = 3, Name = "TAKEN" },
                new ParkingPlace { Id = 4, Name = "REPAIR" }
            );

            modelBuilder.Entity<Reservation>().HasData(
                new Reservation { Id = 1, ParkingPlaceId = 2, UserId = 1, StartTime = DateTime.Now, EndTime = DateTime.Now.AddMinutes(34), IsActive = true },
                new Reservation { Id = 2, ParkingPlaceId = 3, UserId = 2, StartTime = DateTime.Now, EndTime = DateTime.Now.AddMinutes(34), IsActive = true },
                new Reservation { Id = 3, ParkingPlaceId = 8, UserId = 1, StartTime = DateTime.Now, EndTime = DateTime.Now.AddMinutes(34), IsActive = true },
                new Reservation { Id = 4, ParkingPlaceId = 6, UserId = 3, StartTime = DateTime.Now, EndTime = DateTime.Now.AddMinutes(34), IsActive = true }
            );

            //Parking data

            var geoJson = File.ReadAllText("Data/ParkingData/Parking.geojson");

            var opts = new JsonSerializerOptions
            {
                Converters = { new NetTopologySuite.IO.Converters.GeoJsonConverterFactory() }
            };

            var geoJsonDoc = JsonDocument.Parse(geoJson).RootElement;
            var features = geoJsonDoc.GetProperty("features");

            // Create a list to hold seed data
            var seedData = new List<Parking>();

            int index = 1;
            foreach (var feature in features.EnumerateArray())
            {
                // Deserialize the geometry
                var geometry = JsonSerializer.Deserialize<Geometry>(
                    feature.GetProperty("geometry").GetRawText(),
                    opts
                );

                
                // Get properties
                var properties = feature.GetProperty("properties");
                /*var osmId = properties.GetProperty("osm_id").GetInt64();
                var osmType = properties.GetProperty("osm_type").GetString();
                var surface = properties.GetProperty("surface").GetString();
                var amenity = properties.GetProperty("amenity").GetString();
                var parkingType = properties.GetProperty("parking").GetString();*/
                var name = properties.GetProperty("name").GetString();
                

                // Create a new ParkingFeature object
                var parkingFeature = new Parking
                {
                    Id = index,
                    Name = name != null ? name : "Parking " + index,
                    Address = "Kralja Petra I",
                    NumberOfFloors = 0,
                    ImageUrl = "https://i.ibb.co/m8WjwQn/parking.png",
                    ParkingGeometry = geometry
                };

                seedData.Add(parkingFeature);
                index++;
            }

            // Seed the data
            modelBuilder.Entity<Parking>().HasData(seedData);

        }
        private void CreatePasswordHash(string password, out byte[] passwordHash, out byte[] passwordSalt)
        {
            using (var hmac = new HMACSHA512())
            {
                passwordSalt = hmac.Key;
                passwordHash = hmac.ComputeHash(System.Text.Encoding.UTF8.GetBytes(password));
            }
        }
    }
}
