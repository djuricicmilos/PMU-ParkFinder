using MailKit.Net.Smtp;
using MimeKit;
using ParkFinder.DTOs.Requests.Email;
using ParkFinder.Services.Interfaces;

namespace ParkFinder.Services.Implementations
{
    public class EmailService : IEmailService
    {
        private readonly IConfiguration AppSettings;

        public EmailService(IConfiguration appSettings)
        {
            AppSettings = appSettings;
        }

        public void SendEmail(EmailRequest request)
        {
            var email = new MimeMessage();
            email.From.Add(MailboxAddress.Parse(AppSettings.GetSection("EmailUsername").Value));
            email.To.Add(MailboxAddress.Parse(request.To));
            email.Subject = request.Subject;
            email.Body = new TextPart(MimeKit.Text.TextFormat.Html) { Text = request.Body };

            using var smtp = new SmtpClient();
            try
            {
                smtp.Connect(AppSettings.GetSection("EmailHost").Value, 587, MailKit.Security.SecureSocketOptions.StartTls);
                smtp.Authenticate(AppSettings.GetSection("EmailUsername").Value, AppSettings.GetSection("EmailPassword").Value);
                smtp.Send(email);
            }
            catch (MailKit.Net.Smtp.SmtpCommandException ex)
            {
                Console.WriteLine($"SMTP Command Exception: {ex.StatusCode} - {ex.Message}");
                throw;
            }
            catch (MailKit.Security.AuthenticationException ex)
            {
                Console.WriteLine($"Authentication Exception: {ex.Message}");
                throw;
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Exception: {ex.Message}");
                throw;
            }
            finally
            {
                smtp.Disconnect(true);
            }
        }

    }
}
