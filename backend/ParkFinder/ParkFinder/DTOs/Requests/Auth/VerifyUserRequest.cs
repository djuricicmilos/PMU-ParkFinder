namespace ParkFinder.DTOs.Requests.Auth
{
    public class VerifyUserRequest
    {
        public string Email { get; set; }
        public string VerificationCode { get; set; }
    }
}
