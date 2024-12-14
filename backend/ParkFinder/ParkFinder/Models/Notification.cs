using System.ComponentModel.DataAnnotations;

namespace ParkFinder.Models
{
    public class Notification
    {
        [Key]
        public long Id { get; set; }
        public long ReservationId { get; set; }
        public Reservation Reservation { get; set; }
        public DateTime CreatedAt { get; set; }
    }
}
