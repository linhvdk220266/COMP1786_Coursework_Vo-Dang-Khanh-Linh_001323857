using YogaApp.ViewModels;

namespace YogaApp;

public partial class MainPage : ContentPage
{
    private ClassesViewModel VM;

    public MainPage()
    {
        InitializeComponent();
        VM = BindingContext as ClassesViewModel;
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        await VM.LoadClassesAsync();
    }
    private void OnSearchTextChanged(object sender, TextChangedEventArgs e)
    {
        var vm = BindingContext as ClassesViewModel;
        vm?.ApplyFilter();
    }

}
