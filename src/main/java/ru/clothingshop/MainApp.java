package ru.clothingshop;

import ru.clothingshop.entities.User;
import ru.clothingshop.services.DatabaseService;
import ru.clothingshop.views.*;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.server.VaadinSession;

@Route("")
public class MainApp extends AppLayout implements RouterLayout {
    private final DatabaseService dbService;
    private H1 title;
    private Button loginButton;
    private Button registerButton;
    private Button logoutButton;
    private Button profileButton;
    private Button cartButton;

    public MainApp() {
        dbService = DatabaseService.getInstance();
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        DrawerToggle toggle = new DrawerToggle();
        title = new H1("Магазин одежды");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        // Кнопки авторизации
        loginButton = new Button("Войти", e -> UI.getCurrent().navigate(LoginView.class));
        registerButton = new Button("Регистрация", e -> UI.getCurrent().navigate(RegisterView.class));
        logoutButton = new Button("Выйти", e -> logout());
        profileButton = new Button("Личный кабинет", e -> UI.getCurrent().navigate(ProfileView.class));
        cartButton = new Button("Корзина", e -> UI.getCurrent().navigate(CartView.class));

        updateAuthButtons();

        HorizontalLayout header = new HorizontalLayout(toggle, title,
                new HorizontalLayout(cartButton, profileButton, loginButton, registerButton, logoutButton));
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidth("100%");
        header.expand(title);

        addToNavbar(header);
    }

    private void createDrawer() {
        VerticalLayout drawer = new VerticalLayout();
        drawer.add(new Span("Меню"));

        Button homeButton = new Button("Главная", e -> UI.getCurrent().navigate(HomeView.class));
        Button productsButton = new Button("Товары", e -> UI.getCurrent().navigate(ProductsView.class));

        drawer.add(homeButton, productsButton);
        addToDrawer(drawer);
    }

    private void updateAuthButtons() {
        User currentUser = VaadinSession.getCurrent().getAttribute(User.class);
        boolean isLoggedIn = currentUser != null;

        loginButton.setVisible(!isLoggedIn);
        registerButton.setVisible(!isLoggedIn);
        logoutButton.setVisible(isLoggedIn);
        profileButton.setVisible(isLoggedIn);
        cartButton.setVisible(isLoggedIn);
    }

    private void logout() {
        VaadinSession.getCurrent().setAttribute(User.class, null);
        VaadinSession.getCurrent().close();
        UI.getCurrent().getPage().setLocation("/");
    }

    @Override
    protected void afterNavigation() {
        super.afterNavigation();
        updateAuthButtons();
    }
}