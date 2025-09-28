package ru.clothingshop.views;

import ru.clothingshop.MainApp;
import ru.clothingshop.entities.User;
import ru.clothingshop.services.DatabaseService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.util.HashMap;
import java.util.Map;

@Route(value = "profile", layout = MainApp.class)
@PageTitle("Личный кабинет - Магазин одежды")
public class ProfileView extends VerticalLayout {
    private final DatabaseService dbService;
    private User currentUser;

    private TextField usernameField;
    private EmailField emailField;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField phoneField;
    private TextField addressField;

    private VerticalLayout personalInfoLayout;
    private VerticalLayout ordersLayout;
    private VerticalLayout securityLayout;

    public ProfileView() {
        dbService = DatabaseService.getInstance();
        currentUser = VaadinSession.getCurrent().getAttribute(User.class);

        if (currentUser == null) {
            add(new H2("Пожалуйста, войдите в систему"));
            Button loginButton = new Button("Войти", e -> UI.getCurrent().navigate(LoginView.class));
            add(loginButton);
            return;
        }

        setSizeFull();
        setSpacing(true);
        setPadding(true);

        createHeader();
        createTabs();
    }

    private void createHeader() {
        H2 header = new H2("Личный кабинет");
        header.getStyle().set("margin-bottom", "0");
        add(header);

        String welcomeText = "Добро пожаловать, " +
                (currentUser.getFirstName() != null ? currentUser.getFirstName() : currentUser.getUsername()) + "!";
        H3 welcome = new H3(welcomeText);
        welcome.getStyle()
                .set("color", "var(--lumo-secondary-text-color)")
                .set("margin-top", "0");
        add(welcome);
    }

    private void createTabs() {
        // Создаем вкладки
        Tab personalInfoTab = new Tab("Личная информация");
        Tab ordersTab = new Tab("Мои заказы");
        Tab securityTab = new Tab("Безопасность");

        Tabs tabs = new Tabs(personalInfoTab, ordersTab, securityTab);
        tabs.setWidthFull();

        // Создаем контент для каждой вкладки
        personalInfoLayout = createPersonalInfoTab();
        ordersLayout = createOrdersTab();
        securityLayout = createSecurityTab();

        // Скрываем все контенты кроме первого
        ordersLayout.setVisible(false);
        securityLayout.setVisible(false);

        // Добавляем обработчик изменения вкладок
        Map<Tab, VerticalLayout> tabToContent = new HashMap<>();
        tabToContent.put(personalInfoTab, personalInfoLayout);
        tabToContent.put(ordersTab, ordersLayout);
        tabToContent.put(securityTab, securityLayout);

        tabs.addSelectedChangeListener(event -> {
            tabToContent.values().forEach(layout -> layout.setVisible(false));
            tabToContent.get(tabs.getSelectedTab()).setVisible(true);
        });

        add(tabs, personalInfoLayout, ordersLayout, securityLayout);
    }

    private VerticalLayout createPersonalInfoTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.setSpacing(true);
        layout.setPadding(false);

        H3 sectionHeader = new H3("Личная информация");
        layout.add(sectionHeader);

        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        usernameField = new TextField("Имя пользователя");
        usernameField.setValue(currentUser.getUsername());
        usernameField.setReadOnly(true);

        emailField = new EmailField("Email");
        emailField.setValue(currentUser.getEmail() != null ? currentUser.getEmail() : "");

        firstNameField = new TextField("Имя");
        firstNameField.setValue(currentUser.getFirstName() != null ? currentUser.getFirstName() : "");

        lastNameField = new TextField("Фамилия");
        lastNameField.setValue(currentUser.getLastName() != null ? currentUser.getLastName() : "");

        phoneField = new TextField("Телефон");
        phoneField.setValue(currentUser.getPhone() != null ? currentUser.getPhone() : "");

        addressField = new TextField("Адрес");
        addressField.setValue(currentUser.getAddress() != null ? currentUser.getAddress() : "");
        addressField.setWidthFull();

        formLayout.add(usernameField, emailField, firstNameField, lastNameField, phoneField);
        formLayout.add(addressField, 2);

        HorizontalLayout buttonsLayout = new HorizontalLayout();
        Button saveButton = new Button("Сохранить изменения", e -> savePersonalInfo());
        Button cancelButton = new Button("Отмена", e -> resetPersonalInfo());

        buttonsLayout.add(saveButton, cancelButton);

        layout.add(formLayout, buttonsLayout);
        return layout;
    }

    private VerticalLayout createOrdersTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.setSpacing(true);
        layout.setPadding(false);

        H3 sectionHeader = new H3("История заказов");
        layout.add(sectionHeader);

        // Здесь будет компонент для отображения заказов
        // В реальном приложении здесь должен быть Grid с заказами пользователя

        // Заглушка
        layout.add(new com.vaadin.flow.component.html.Span("Здесь будет отображаться история ваших заказов"));
        layout.add(new com.vaadin.flow.component.html.Span("Функционал находится в разработке"));

        Button viewOrdersButton = new Button("Посмотреть все заказы", e -> {
            Notification.show("Переход к списку заказов");
            // UI.getCurrent().navigate(OrdersView.class);
        });
        layout.add(viewOrdersButton);

        return layout;
    }

    private VerticalLayout createSecurityTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.setSpacing(true);
        layout.setPadding(false);

        H3 sectionHeader = new H3("Безопасность");
        layout.add(sectionHeader);

        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        com.vaadin.flow.component.textfield.PasswordField currentPasswordField =
                new com.vaadin.flow.component.textfield.PasswordField("Текущий пароль");

        com.vaadin.flow.component.textfield.PasswordField newPasswordField =
                new com.vaadin.flow.component.textfield.PasswordField("Новый пароль");

        com.vaadin.flow.component.textfield.PasswordField confirmPasswordField =
                new com.vaadin.flow.component.textfield.PasswordField("Подтвердите новый пароль");

        formLayout.add(currentPasswordField, newPasswordField, confirmPasswordField);

        Button changePasswordButton = new Button("Изменить пароль", e -> {
            changePassword(currentPasswordField.getValue(),
                    newPasswordField.getValue(),
                    confirmPasswordField.getValue());

            // Очищаем поля после попытки смены пароля
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
        });

        layout.add(formLayout, changePasswordButton);

        // Раздел для управления аккаунтом
        H3 accountSection = new H3("Управление аккаунтом");
        layout.add(accountSection);

        Button deleteAccountButton = new Button("Удалить аккаунт", e -> {
            showDeleteAccountConfirmation();
        });
        deleteAccountButton.getStyle().set("color", "red");

        layout.add(deleteAccountButton);

        return layout;
    }

    private void savePersonalInfo() {
        try {
            // Обновляем данные пользователя
            currentUser.setEmail(emailField.getValue());
            currentUser.setFirstName(firstNameField.getValue());
            currentUser.setLastName(lastNameField.getValue());
            currentUser.setPhone(phoneField.getValue());
            currentUser.setAddress(addressField.getValue());

            // Сохраняем в базу данных
            dbService.updateUser(currentUser);

            // Обновляем пользователя в сессии
            VaadinSession.getCurrent().setAttribute(User.class, currentUser);

            Notification.show("Данные успешно сохранены!");

        } catch (Exception e) {
            Notification.show("Ошибка при сохранении данных: " + e.getMessage());
        }
    }

    private void resetPersonalInfo() {
        // Восстанавливаем оригинальные значения
        emailField.setValue(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        firstNameField.setValue(currentUser.getFirstName() != null ? currentUser.getFirstName() : "");
        lastNameField.setValue(currentUser.getLastName() != null ? currentUser.getLastName() : "");
        phoneField.setValue(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        addressField.setValue(currentUser.getAddress() != null ? currentUser.getAddress() : "");

        Notification.show("Изменения отменены");
    }

    private void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Notification.show("Заполните все поля");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Notification.show("Новые пароли не совпадают");
            return;
        }

        if (newPassword.length() < 6) {
            Notification.show("Пароль должен содержать минимум 6 символов");
            return;
        }

        try {
            boolean success = dbService.changePassword(currentUser, currentPassword, newPassword);
            if (success) {
                Notification.show("Пароль успешно изменен!");
            } else {
                Notification.show("Неверный текущий пароль");
            }
        } catch (Exception e) {
            Notification.show("Ошибка при изменении пароля: " + e.getMessage());
        }
    }

    private void showDeleteAccountConfirmation() {
        com.vaadin.flow.component.dialog.Dialog dialog = new com.vaadin.flow.component.dialog.Dialog();

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setSpacing(true);
        dialogLayout.setPadding(true);

        H3 confirmHeader = new H3("Подтверждение удаления аккаунта");
        com.vaadin.flow.component.html.Span warningText = new com.vaadin.flow.component.html.Span(
                "Вы уверены, что хотите удалить свой аккаунт? Это действие невозможно отменить. " +
                        "Все ваши данные, включая заказы и историю покупок, будут безвозвратно удалены."
        );
        warningText.getStyle().set("color", "red");

        com.vaadin.flow.component.textfield.PasswordField passwordField =
                new com.vaadin.flow.component.textfield.PasswordField("Введите ваш пароль для подтверждения");

        HorizontalLayout buttonsLayout = new HorizontalLayout();
        Button confirmDeleteButton = new Button("Удалить аккаунт", e -> {
            if (dbService.authenticateUser(currentUser.getUsername(), passwordField.getValue()) != null) {
                dbService.deleteUser(currentUser);
                Notification.show("Аккаунт успешно удален");
                dialog.close();
                // Выход из системы и перенаправление на главную
                VaadinSession.getCurrent().setAttribute(User.class, null);
                UI.getCurrent().navigate(HomeView.class);
            } else {
                Notification.show("Неверный пароль");
            }
        });
        confirmDeleteButton.getStyle().set("color", "red");

        Button cancelButton = new Button("Отмена", e -> dialog.close());

        buttonsLayout.add(confirmDeleteButton, cancelButton);

        dialogLayout.add(confirmHeader, warningText, passwordField, buttonsLayout);
        dialog.add(dialogLayout);
        dialog.open();
    }
}
