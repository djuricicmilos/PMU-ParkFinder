
namespace ParkFinder.DTOs.Responses.Car
{
    public class GetCarsByUserIdResponse
    {
        public long Id { get; set; }
        public string PlateNumber { get; set; }
        public string Brand { get; set; }
        public string ImageUrl { get; set; }
        public long UserId { get; set; }

        public static implicit operator List<object>(GetCarsByUserIdResponse v)
        {
            throw new NotImplementedException();
        }
    }
}
