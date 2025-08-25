using Microsoft.AspNetCore.Authentication.JwtBearer;
using System.Text;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using ParkFinder.Controllers.Configuration;
using ParkFinder.Data;
using ParkFinder.Repositories.Implementations;
using ParkFinder.Repositories.Interfaces;
using ParkFinder.Services.Implementations;
using ParkFinder.Services.Interfaces;
using Microsoft.OpenApi.Models;
using System.Text.Json;
using Microsoft.AspNetCore.SignalR;

namespace ParkFinder
{
    public class Program
    {
        public static void Main(string[] args)
        {
            var builder = WebApplication.CreateBuilder(args);

            //Autentification
            builder.Services.AddAuthentication(options =>
            {
                options.DefaultAuthenticateScheme = JwtBearerDefaults.AuthenticationScheme;
                options.DefaultChallengeScheme = JwtBearerDefaults.AuthenticationScheme;
                options.DefaultScheme = JwtBearerDefaults.AuthenticationScheme;

            }).AddJwtBearer(x =>
            {
                x.TokenValidationParameters = new TokenValidationParameters
                {
                    ValidIssuer = builder.Configuration["JwtSettings:Issuer"],
                    ValidAudience = builder.Configuration["JwtSettings:Audience"],
                    IssuerSigningKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(builder.Configuration["JwtSettings:Key"])),
                    ValidateIssuer = true,
                    ValidateAudience = true,
                    ValidateLifetime = true,
                    ValidateIssuerSigningKey = true,
                    ClockSkew = TimeSpan.Zero
                };
            });

            // Add services to the container.
            builder.Services.AddControllers();
            
            //Repository
            builder.Services.AddScoped<IUserRepository, UserRepository>();
            builder.Services.AddScoped<ICarRepository, CarRepository>();
            builder.Services.AddScoped<IParkingRepository, ParkingRepository>();
            builder.Services.AddScoped<IParkingPlaceRepository, ParkingPlaceRepository>();
            builder.Services.AddScoped<IReservationRepository, ReservationRepository>();
            builder.Services.AddScoped<IParkingPlaceStatusRepository, ParkingPlaceStatusRepository>();
            builder.Services.AddScoped<INotificationRepository, NotificationRepository>();

            //services
            builder.Services.AddHttpClient(); //mozda ce da pravi problem sa socket-ima

            builder.Services.AddScoped<IAuthService, AuthService>();
            builder.Services.AddScoped<ITokenService, TokenService>();
            builder.Services.AddScoped<IUserService, UserService>();
            builder.Services.AddScoped<IImageService, ImageService>();
            builder.Services.AddScoped<IEmailService, EmailService>();
            builder.Services.AddScoped<ICarService, CarService>();
            builder.Services.AddScoped<IParkingService, ParkingService>();
            builder.Services.AddScoped<IParkingPlaceService, ParkingPlaceService>();
            builder.Services.AddScoped<IReservationService, ReservationService>();
            builder.Services.AddScoped<INotificationService, NotificationService>();
            
            builder.Services.AddHostedService<ParkingPlaceUpdaterThreadService>();            
            builder.Services.AddHostedService<ReservationExpirationService>();


            // Learn more about configuring Swagger/OpenAPI at https://aka.ms/aspnetcore/swashbuckle
            builder.Services.AddEndpointsApiExplorer();
            object value = builder.Services.AddSwaggerGen();


            builder.Services.AddSwaggerGen(c =>
            {
                c.SwaggerDoc("v1", new OpenApiInfo { Title = "Project API", Version = "v1" });

                c.AddSecurityDefinition("Bearer", new OpenApiSecurityScheme
                {
                    Description = "JWT Authorization header using the Bearer scheme. Example: \"Authorization: Bearer { token }\"",
                    Name = "Authorization",
                    In = ParameterLocation.Header,
                    Type = SecuritySchemeType.ApiKey,
                    Scheme = "Bearer"
                });

                c.AddSecurityRequirement(new OpenApiSecurityRequirement()
                {
                    {
                        new OpenApiSecurityScheme
                        {
                            Reference = new OpenApiReference
                            {
                                Type = ReferenceType.SecurityScheme,
                                Id = "Bearer"
                            },
                            Scheme = "oauth2",
                            Name = "Bearer",
                            In = ParameterLocation.Header,

                        },
                        new List<string>()
                    }
                });
            });
            builder.Services.AddDbContext<DataContext>(options =>
            {
                string connString = builder.Configuration.GetConnectionString("DbConnection");
                options.UseMySql(connString, ServerVersion.AutoDetect(connString), opt => opt.UseNetTopologySuite());
            });

            builder.Services.AddCors(cors => cors.AddPolicy("MyPolicy", builder =>
            {
                builder.AllowAnyOrigin().AllowAnyMethod().AllowAnyHeader();
            }));

            // SignalR
            builder.Services.AddSignalR();

            var app = builder.Build();
            
            app.UseCors("MyPolicy");
            
            // Configure the HTTP request pipeline.
            if (app.Environment.IsDevelopment())
            {
                app.UseSwagger();
                app.UseSwaggerUI();
            }

            app.UseRouting();

            app.UseJwtMiddleware();

            app.UseHttpsRedirection();

            app.UseAuthorization();

            app.MapControllers();

            app.MapHub<NotificationHub>("/notifikacija");

            app.Run();

        }

        public static void AddGeometryData()
        {
            // Set up JSON serializer options for GeoJSON
            var opts = new JsonSerializerOptions
            {
                Converters = { new NetTopologySuite.IO.Converters.GeoJsonConverterFactory() }
            };

            // Read the GeoJSON file
            var json = File.ReadAllText("C:\\Users\\janab\\Documents\\JANA\\JANA\\fax\\cetvrtagodina\\pmu\\Parking.geojson");
            var geoJsonDoc = JsonDocument.Parse(json).RootElement;

            // Get the 'features' array
            var features = geoJsonDoc.GetProperty("features");

            // Iterate through each feature
            foreach (var feature in features.EnumerateArray())
            {
                // Deserialize the entire feature, not just the geometry
                var geometry = JsonSerializer.Deserialize<NetTopologySuite.Geometries.Geometry>(
                    feature.GetProperty("geometry").GetRawText(),
                    opts
                );

                // Display the geometry data
                Console.WriteLine(geometry.ToString());
            }

            Console.WriteLine("ADD GEOMETRY DATA");
        }
    }
}