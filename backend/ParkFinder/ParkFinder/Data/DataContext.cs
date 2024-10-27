using Microsoft.EntityFrameworkCore;
using ParkFinder.Models;

namespace ParkFinder.Data
{
    public class DataContext : DbContext
    {
        public DataContext(DbContextOptions<DataContext> options) : base(options) {}

        public DbSet<User> User { get; set; }
    }
}
