package ru.clothingshop.views;

import ru.clothingshop.MainApp;
import ru.clothingshop.entities.User;
import ru.clothingshop.services.DatabaseService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Route(value = "login", layout = MainApp.class)
@PageTitle("Вход - Магазин одежды")
public class RegisterView extends FormLayout {

    public void LoginView() {
        DatabaseService dbService = DatabaseService.getInstance();

        H2 header = new H2("Вход в систему");

        TextField usernameField = new TextField("Имя пользователя");
        PasswordField passwordField = new PasswordField("Пароль");

        Button loginButton = new Button("Войти", e -> {
            try {
                User user = dbService.authenticateUser(
                        usernameField.getValue(),
                        passwordField.getValue()
                );

                if (user != null) {
                    VaadinSession.getCurrent().setAttribute(User.class, user);
                    Notification.show("Добро пожаловать, " + user.getUsername() + "!");
                    UI.getCurrent().navigate(HomeView.class);
                } else {
                    Notification.show("Неверное имя пользователя или пароль");
                }
            } catch (Exception ex) {
                Notification.show("Ошибка входа: " + ex.getMessage());
            }
        });

        setResponsiveSteps(new ResponsiveStep("0", 1));
        add(header, usernameField, passwordField, loginButton);
        setMaxWidth("400px");
    }
}