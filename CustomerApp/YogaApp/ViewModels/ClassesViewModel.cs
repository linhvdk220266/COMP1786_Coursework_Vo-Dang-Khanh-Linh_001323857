using System.Collections.ObjectModel;
using System.ComponentModel;
using System.Runtime.CompilerServices;
using YogaApp.Models;
using YogaApp.Services;

namespace YogaApp.ViewModels
{
    public class ClassesViewModel : INotifyPropertyChanged
    {
        private readonly FirebaseService _firebaseService;
        private string _searchText;

        public ObservableCollection<ClassModel> Classes { get; set; }
        public ObservableCollection<ClassModel> FilteredClasses { get; set; }

        public string SearchText
        {
            get => _searchText;
            set
            {
                if (_searchText != value)
                {
                    _searchText = value;
                    OnPropertyChanged();
                    ApplyFilter();
                }
            }
        }

        public ClassesViewModel()
        {
            Classes = new ObservableCollection<ClassModel>();
            FilteredClasses = new ObservableCollection<ClassModel>();
            _firebaseService = new FirebaseService();
        }

        public async Task LoadClassesAsync()
        {
            var classes = await _firebaseService.GetAllClassesAsync();
            Classes.Clear();
            foreach (var cls in classes)
            {
                Classes.Add(cls);
            }
            ApplyFilter();
        }

        public void ApplyFilter()
        {
            FilteredClasses.Clear();
            var query = string.IsNullOrWhiteSpace(SearchText)
                ? Classes
                : Classes.Where(c =>
                      (!string.IsNullOrEmpty(c.TeacherName) && c.TeacherName.Contains(SearchText, StringComparison.OrdinalIgnoreCase)) ||
                      (!string.IsNullOrEmpty(c.Date) && c.Date.Contains(SearchText, StringComparison.OrdinalIgnoreCase)));

            foreach (var cls in query)
            {
                FilteredClasses.Add(cls);
            }
        }

        public event PropertyChangedEventHandler PropertyChanged;
        protected void OnPropertyChanged([CallerMemberName] string propertyName = null)
        {
            PropertyChanged?.Invoke(this, new PropertyChangedEventArgs(propertyName));
        }
    }
}
