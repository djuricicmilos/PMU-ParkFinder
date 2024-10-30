namespace ParkFinder.Services.Interfaces
{
    public interface ITokenService
    {
        String generateToken(string email = "", long userId = 0, bool tip = false);
        public bool validateToken(string token);

    }
}
