using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace YogaApp.Models
{
    public class CourseModel
    {
        public int Id { get; set; }
        public string DayOfWeek { get; set; }
        public string Description { get; set; }
        public string Duration { get; set; }
        public int Capacity { get; set; }
        public double Price { get; set; }
        public string Time { get; set; }
        public string Type { get; set; }
        public Dictionary<string, ClassModel> Classes { get; set; }
    }
}

