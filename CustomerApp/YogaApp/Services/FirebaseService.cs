using Firebase.Database;
using YogaApp.Models;
using System.Text.Json;
using System.Diagnostics;

namespace YogaApp.Services
{
    public class FirebaseService
    {
        private readonly FirebaseClient _firebaseClient;

        public FirebaseService()
        {
            _firebaseClient = new FirebaseClient("https://yogaappadmin-l1nhv0-default-rtdb.firebaseio.com/");
        }

        public async Task<List<ClassModel>> GetAllClassesAsync()
        {
            var rawJson = await _firebaseClient.Child("courses").OnceAsJsonAsync();
            Debug.WriteLine($"RAW JSON: {rawJson}");

            if (string.IsNullOrEmpty(rawJson))
                return new List<ClassModel>();

            var jsonArray = JsonDocument.Parse(rawJson).RootElement;
            List<ClassModel> allClasses = new();

            foreach (var element in jsonArray.EnumerateArray())
            {
                if (element.ValueKind == JsonValueKind.Null)
                    continue;

                if (element.TryGetProperty("classes", out var classes))
                {
                    var options = new JsonSerializerOptions { PropertyNameCaseInsensitive = true };

                    // Handle dictionary (object) format
                    if (classes.ValueKind == JsonValueKind.Object)
                    {
                        foreach (var cls in classes.EnumerateObject())
                        {
                            var clsModel = JsonSerializer.Deserialize<ClassModel>(cls.Value.GetRawText(), options);
                            if (clsModel != null)
                            {
                                Debug.WriteLine($"CLASS FOUND -> Name:{clsModel.ClassName}, Teacher:{clsModel.TeacherName}, Date:{clsModel.Date}, Comments:{clsModel.Comments}");
                                allClasses.Add(clsModel);
                            }
                        }
                    }
                    // Handle array format
                    else if (classes.ValueKind == JsonValueKind.Array)
                    {
                        foreach (var cls in classes.EnumerateArray())
                        {
                            if (cls.ValueKind == JsonValueKind.Null) continue;
                            var clsModel = JsonSerializer.Deserialize<ClassModel>(cls.GetRawText(), options);
                            if (clsModel != null)
                            {
                                Debug.WriteLine($"CLASS FOUND -> Name:{clsModel.ClassName}, Teacher:{clsModel.TeacherName}, Date:{clsModel.Date}, Comments:{clsModel.Comments}");
                                allClasses.Add(clsModel);
                            }
                        }
                    }
                }
            }
            Debug.WriteLine($"TOTAL CLASSES FETCHED: {allClasses.Count}");
            return allClasses;
        }
    }
}
