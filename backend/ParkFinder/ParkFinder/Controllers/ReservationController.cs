using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using ParkFinder.DTOs.Requests.Car;
using ParkFinder.DTOs.Responses.Car;
using ParkFinder.DTOs.Responses;
using ParkFinder.Services.Implementations;
using ParkFinder.Services.Interfaces;
using ParkFinder.DTOs.Requests.Reservation;
using ParkFinder.DTOs.Responses.Reservation;

namespace ParkFinder.Controllers
{
    [Route("api/[Controller]")]
    [ApiController]
    public class ReservationController : Controller
    {
        private readonly IReservationService reservationService;

        public ReservationController(IReservationService reservationService)
        {
            this.reservationService = reservationService;
        }

        [Authorize]
        [HttpPost("addReservation")]
        public async Task<BaseResponse<ReservationResponse>> AddReservation([FromBody] AddReservationRequest request)
        {
            return await reservationService.AddReservation(request);
        }


        [Authorize]
        [HttpGet("GetReservationsByUserId")]
        public async Task<BaseResponse<GetReservationsByUserIdResponse>> GetReservationsByUserId([FromQuery] GetReservationsByUserIdRequest request)
        {
           return await reservationService.GetReservations(request);
        }
        [Authorize]
        [HttpDelete("DeleteReservationsByUserId")]
        public async Task<BaseResponse<ReservationResponse>> ReservationsByUserId([FromQuery] GetReservationsByUserIdRequest request)
        {
            return await reservationService.DeleteReservation(request);
        }

        [Authorize]
        [HttpGet("GetReservationById")]
        public async Task<BaseResponse<GetReservationByIdResponse>> GetReservationById([FromQuery] GetReservationByIdRequest request)
        {
            return await reservationService.GetReservationById(request.Id);
        }

    }
}
