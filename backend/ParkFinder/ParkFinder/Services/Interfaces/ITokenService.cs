namespace ParkFinder.Services.Interfaces
{
    public interface ITokenService
    {
        String generateToken(long userId = 0);
        bool validateToken(string token);
    }
}
