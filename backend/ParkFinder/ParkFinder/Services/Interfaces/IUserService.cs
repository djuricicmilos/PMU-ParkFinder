using ParkFinder.DTOs.Responses.User;
using ParkFinder.DTOs.Responses;
using ParkFinder.Models;
using Org.BouncyCastle.Asn1.Ocsp;

namespace ParkFinder.Services.Interfaces
{
    public interface IUserService
    {
        Task<BaseResponse<UserResponse>> GetUser(long id);
        Task<BaseResponse<UserResponse>> UpdateUser(long id, string name, string password, string LastName, string PhoneNumber);
        Task<BaseResponse<UserResponse>> UpdateUserPassword(long id, string password);
        Task<BaseResponse<VerifyPasswordResponse>> VerifyPassword(long id, string password);

    }
}
