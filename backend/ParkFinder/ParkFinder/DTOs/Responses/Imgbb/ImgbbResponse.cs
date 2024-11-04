using ParkFinder.Controllers;

namespace ParkFinder.DTOs.Responses.Imgbb
{
    public class ImgbbResponse
    {
        public ImgbbData data { get; set; }
    }

    public class ImgbbData
    {
        public string display_url { get; set; }
    }
}
