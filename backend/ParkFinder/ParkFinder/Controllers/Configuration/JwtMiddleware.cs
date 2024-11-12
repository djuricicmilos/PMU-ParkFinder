using ParkFinder.Services.Interfaces;

namespace ParkFinder.Controllers.Configuration
{
    public class JwtMiddleware
    {
        private readonly RequestDelegate _next;

        public JwtMiddleware(RequestDelegate next)
        {
            _next = next;
        }

        public async Task Invoke(HttpContext context, ITokenService tokenService)
        {
            String? token = context.Request.Headers["Authorization"].FirstOrDefault()?.Split(" ").Last();

            if (token == null)
            {
                if (isEnabledUnauthorizedRoute(context))
                {
                    await _next(context);
                }
                else
                {

                    context.Response.StatusCode = StatusCodes.Status403Forbidden;
                    context.Response.ContentType = "application/json";
                    var errorResponse = new
                    {
                        Message = "Unauthorized - Invalid token"
                    };

                    await context.Response.WriteAsJsonAsync(errorResponse);

                    return;
                }
            }
            else
            {

                var validatedToken = tokenService.validateToken(token);
                if (validatedToken)
                {
                    await _next(context);
                }
                else
                {
                    context.Response.StatusCode = StatusCodes.Status403Forbidden;
                    context.Response.ContentType = "application/json";
                    var errorResponse = new
                    {
                        Message = "Unauthorized - Invalid token"
                    };

                    await context.Response.WriteAsJsonAsync(errorResponse);

                    return;
                }
            }
        }

        public bool isEnabledUnauthorizedRoute(HttpContext context)
        {
            List<string> enabledRoutes = new List<string>
            {
                "/api/Auth/login",
                "/api/Auth/register",
                "/api/Auth/verify-user",
                "/api/Parking/getParking"
                //navesti neautorizovane rute
            };

            bool isEnableUnauthorizeRoute = false;

            if (context.Request.Path.Value is not null)
            {
                isEnableUnauthorizeRoute = enabledRoutes.Contains(context.Request.Path.Value);
            }

            return isEnableUnauthorizeRoute;
        }



    }
    public static class JwtMiddlewareExtensions
    {
        public static IApplicationBuilder UseJwtMiddleware(this IApplicationBuilder builder)
        {
            return builder.UseMiddleware<JwtMiddleware>();
        }
    }
}
