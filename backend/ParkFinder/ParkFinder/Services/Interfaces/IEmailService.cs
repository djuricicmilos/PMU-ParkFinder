using ParkFinder.DTOs.Requests.Email;

namespace ParkFinder.Services.Interfaces
{
    public interface IEmailService
    {
        void SendEmail(EmailRequest request);
    }
}
