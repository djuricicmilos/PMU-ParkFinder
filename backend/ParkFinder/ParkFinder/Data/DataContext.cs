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

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            modelBuilder.Entity<Car>()
                .HasOne(c => c.User)
                .WithMany(u => u.Cars)
                .HasForeignKey(c => c.UserId);

            CreatePasswordHash("password", out byte[] passwordHash, out byte[] passwordSalt);

            modelBuilder.Entity<User>().HasData(
                new User { Id = 1, Email = "jana.b.2002@gmail.com",Name = "Jana", LastName="Brzakovic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, VerificationCode = "0000" },
                new User { Id = 2, Email = "djuricicmilos6@gmail.com",Name = "Milos", LastName="Djuricic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, VerificationCode = "0000" },
                new User { Id = 3, Email = "vuk@gmail.com",Name = "Vuk", LastName="Trajanovic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, VerificationCode = "0000" }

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
                    Adress = "Ulica",
                    NumberOfFloors = 1,
                    OpeningTime = 800,
                    ClosingTime = 1900,
                    ImageUrl = "",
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
