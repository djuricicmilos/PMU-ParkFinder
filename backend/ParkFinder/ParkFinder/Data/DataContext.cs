using System.Security.Cryptography;
using Microsoft.EntityFrameworkCore;
using ParkFinder.Models;

namespace ParkFinder.Data
{
    public class DataContext : DbContext
    {
        public DataContext(DbContextOptions<DataContext> options) : base(options) {}
        public DbSet<User> User { get; set; }
        public DbSet<Car> Car { get; set; }



        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            CreatePasswordHash("password", out byte[] passwordHash, out byte[] passwordSalt);

            modelBuilder.Entity<User>().HasData(
                new User { Id = 1, Email = "jana.b.2002@gmail.com",Name = "Jana", LastName="Brzakovic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, },
                new User { Id = 2, Email = "djuricicmilos6@gmail.com",Name = "Milos", LastName="Djuricic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, },
                new User { Id = 3, Email = "vuk@gmail.com",Name = "Vuk", LastName="Trajanovic", PhoneNumber="+381 66 323931" ,ImageUrl="", PasswordHash = passwordHash, PasswordSalt = passwordSalt, }

                );
        }
        private void CreatePasswordHash(string password, out byte[] passwordHash, out byte[] passwordSalt)
        {
            using (var hmac = new HMACSHA512())
            {
                passwordSalt = hmac.Key;
                passwordHash = hmac.ComputeHash(System.Text.Encoding.UTF8.GetBytes(password));
            }
        }

        private string CreateRandomToken()
        {
            return Convert.ToHexString(RandomNumberGenerator.GetBytes(64));
        }
    }
}
