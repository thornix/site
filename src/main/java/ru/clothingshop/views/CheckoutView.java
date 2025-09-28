package ru.clothingshop.views;

import ru.clothingshop.MainApp;
import ru.clothingshop.entities.*;
import ru.clothingshop.services.DatabaseService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Route(value = "checkout", layout = MainApp.class)
@PageTitle("Оформление заказа - Магазин одежды")
public class CheckoutView extends VerticalLayout {
    private final DatabaseService dbService;
    private User currentUser;
    private List<CartItem> cartItems;

    // Компоненты для данных доставки
    private TextField fullNameField;
    private EmailField emailField;
    private TextField phoneField;
    private TextField addressField;
    private TextField cityField;
    private TextField postalCodeField;

    // Компоненты для оплаты
    private ComboBox<String> paymentMethodComboBox;
    private TextField cardNumberField;
    private TextField cardHolderField;
    private IntegerField expiryMonthField;
    private IntegerField expiryYearField;
    private IntegerField cvvField;

    // Компоненты для отображения заказа
    private Grid<CartItem> orderSummaryGrid;
    private Span totalAmountSpan;
    private Span shippingCostSpan;
    private Span finalTotalSpan;

    private BigDecimal totalAmount = BigDecimal.ZERO;
    private BigDecimal shippingCost = BigDecimal.ZERO;

    // Флаги для валидации
    private boolean cardFieldsRequired = false;

    public CheckoutView() {
        dbService = DatabaseService.getInstance();
        currentUser = VaadinSession.getCurrent().getAttribute(User.class);

        if (currentUser == null) {
            add(new H2("Пожалуйста, войдите в систему для оформления заказа"));
            Button loginButton = new Button("Войти", e -> UI.getCurrent().navigate(LoginView.class));
            add(loginButton);
            return;
        }

        cartItems = dbService.getCartItems(currentUser);
        if (cartItems.isEmpty()) {
            add(new H2("Ваша корзина пуста"));
            Button shopButton = new Button("Перейти к покупкам", e -> UI.getCurrent().navigate(ProductsView.class));
            add(shopButton);
            return;
        }

        calculateTotals();
        initializeView();
    }

    private void calculateTotals() {
        totalAmount = cartItems.stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Базовая стоимость доставки
        shippingCost = totalAmount.compareTo(BigDecimal.valueOf(100)) > 0 ?
                BigDecimal.ZERO : BigDecimal.valueOf(10);
    }

    private void initializeView() {
        setSpacing(true);
        setPadding(true);
        setWidth("100%");

        H2 header = new H2("Оформление заказа");
        add(header);

        // Основной layout с двумя колонками
        HorizontalLayout mainLayout = new HorizontalLayout();
        mainLayout.setWidthFull();
        mainLayout.setSpacing(true);

        // Левая колонка - форма оформления
        VerticalLayout formLayout = createOrderForm();
        formLayout.setWidth("60%");

        // Правая колонка - сводка заказа
        VerticalLayout summaryLayout = createOrderSummary();
        summaryLayout.setWidth("40%");

        mainLayout.add(formLayout, summaryLayout);
        mainLayout.expand(formLayout);

        add(mainLayout);

        // Кнопки оформления заказа
        createActionButtons();
    }

    private VerticalLayout createOrderForm() {
        VerticalLayout layout = new VerticalLayout();
        layout.setSpacing(true);
        layout.setPadding(false);

        // Раздел информации о доставке
        H3 shippingHeader = new H3("Информация о доставке");
        layout.add(shippingHeader);

        FormLayout shippingForm = new FormLayout();
        shippingForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        fullNameField = new TextField("ФИО получателя *");
        fullNameField.setValue(currentUser.getFirstName() + " " + currentUser.getLastName());

        emailField = new EmailField("Email *");
        emailField.setValue(currentUser.getEmail());

        phoneField = new TextField("Телефон *");
        phoneField.setValue(currentUser.getPhone() != null ? currentUser.getPhone() : "");

        addressField = new TextField("Адрес доставки *");
        addressField.setValue(currentUser.getAddress() != null ? currentUser.getAddress() : "");

        cityField = new TextField("Город *");
        cityField.setValue("Москва");

        postalCodeField = new TextField("Почтовый индекс *");

        shippingForm.add(fullNameField, emailField, phoneField, addressField, cityField, postalCodeField);

        layout.add(shippingForm);

        // Раздел способа оплаты
        H3 paymentHeader = new H3("Способ оплаты");
        layout.add(paymentHeader);

        FormLayout paymentForm = new FormLayout();
        paymentForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        paymentMethodComboBox = new ComboBox<>("Способ оплаты");
        paymentMethodComboBox.setItems("Банковская карта", "PayPal", "Наличными при получении");
        paymentMethodComboBox.setValue("Банковская карта");
        paymentMethodComboBox.addValueChangeListener(e -> toggleCardFields(e.getValue()));

        cardNumberField = new TextField("Номер карты *");
        cardNumberField.setPlaceholder("1234 5678 9012 3456");
        cardNumberField.setVisible(true);

        cardHolderField = new TextField("Владелец карты *");
        cardHolderField.setPlaceholder("IVAN IVANOV");
        cardHolderField.setVisible(true);

        HorizontalLayout expiryLayout = new HorizontalLayout();
        expiryMonthField = new IntegerField("Месяц *");
        expiryMonthField.setMin(1);
        expiryMonthField.setMax(12);
        expiryMonthField.setPlaceholder("MM");
        expiryMonthField.setWidth("80px");

        expiryYearField = new IntegerField("Год *");
        expiryYearField.setMin(2024);
        expiryYearField.setMax(2030);
        expiryYearField.setPlaceholder("YYYY");
        expiryYearField.setWidth("100px");

        expiryLayout.add(expiryMonthField, expiryYearField);

        cvvField = new IntegerField("CVV *");
        cvvField.setMin(100);
        cvvField.setMax(999);
        cvvField.setPlaceholder("123");
        cvvField.setWidth("100px");

        paymentForm.add(paymentMethodComboBox, cardNumberField, cardHolderField);
        paymentForm.add(expiryLayout, 2);
        paymentForm.add(cvvField);

        layout.add(paymentForm);

        return layout;
    }

    private VerticalLayout createOrderSummary() {
        VerticalLayout layout = new VerticalLayout();
        layout.setSpacing(true);
        layout.setPadding(true);
        layout.getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        layout.getStyle().set("border-radius", "var(--lumo-border-radius)");

        H3 summaryHeader = new H3("Ваш заказ");
        layout.add(summaryHeader);

        // Таблица товаров
        orderSummaryGrid = new Grid<>(CartItem.class);
        orderSummaryGrid.setHeight("300px");
        orderSummaryGrid.removeAllColumns();

        orderSummaryGrid.addColumn(new ComponentRenderer<>(item -> {
            Span name = new Span(item.getProduct().getName());
            name.getStyle().set("font-weight", "bold");
            return name;
        })).setHeader("Товар");

        orderSummaryGrid.addColumn(item -> item.getProduct().getPrice() + " руб.")
                .setHeader("Цена");

        orderSummaryGrid.addColumn(CartItem::getQuantity)
                .setHeader("Кол-во");

        orderSummaryGrid.addColumn(item ->
                        item.getProduct().getPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity())) + " руб.")
                .setHeader("Сумма");

        orderSummaryGrid.setItems(cartItems);
        layout.add(orderSummaryGrid);

        // Итоговая стоимость
        VerticalLayout totalsLayout = new VerticalLayout();
        totalsLayout.setSpacing(true);
        totalsLayout.setPadding(true);
        totalsLayout.getStyle().set("background-color", "var(--lumo-base-color)");
        totalsLayout.getStyle().set("border-radius", "var(--lumo-border-radius)");

        HorizontalLayout subtotalLayout = new HorizontalLayout();
        subtotalLayout.setWidthFull();
        subtotalLayout.setJustifyContentMode(JustifyContentMode.BETWEEN);
        subtotalLayout.add(new Span("Подытог:"), new Span(totalAmount + " руб."));

        HorizontalLayout shippingLayout = new HorizontalLayout();
        shippingLayout.setWidthFull();
        shippingLayout.setJustifyContentMode(JustifyContentMode.BETWEEN);
        shippingCostSpan = new Span(shippingCost + " руб.");
        shippingLayout.add(new Span("Доставка:"), shippingCostSpan);

        HorizontalLayout totalLayout = new HorizontalLayout();
        totalLayout.setWidthFull();
        totalLayout.setJustifyContentMode(JustifyContentMode.BETWEEN);
        totalLayout.getStyle().set("font-weight", "bold");
        totalLayout.getStyle().set("font-size", "var(--lumo-font-size-l)");

        BigDecimal finalTotal = totalAmount.add(shippingCost);
        finalTotalSpan = new Span(finalTotal + " руб.");
        totalLayout.add(new Span("Итого:"), finalTotalSpan);

        totalsLayout.add(subtotalLayout, shippingLayout, totalLayout);
        layout.add(totalsLayout);

        return layout;
    }

    private void createActionButtons() {
        HorizontalLayout buttonsLayout = new HorizontalLayout();
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.BETWEEN);

        Button backButton = new Button("← Назад к корзине", e -> {
            UI.getCurrent().navigate(CartView.class);
        });

        Button placeOrderButton = new Button("Оформить заказ", e -> {
            if (validateForm()) {
                processOrder();
            }
        });
        placeOrderButton.getStyle().set("background-color", "var(--lumo-primary-color)");
        placeOrderButton.getStyle().set("color", "white");

        buttonsLayout.add(backButton, placeOrderButton);
        add(buttonsLayout);
    }

    private void toggleCardFields(String paymentMethod) {
        boolean showCardFields = "Банковская карта".equals(paymentMethod);

        cardNumberField.setVisible(showCardFields);
        cardHolderField.setVisible(showCardFields);
        expiryMonthField.setVisible(showCardFields);
        expiryYearField.setVisible(showCardFields);
        cvvField.setVisible(showCardFields);

        // Обновляем флаг для валидации
        cardFieldsRequired = showCardFields;

        // Обновляем placeholder с *
        if (showCardFields) {
            cardNumberField.setLabel("Номер карты *");
            cardHolderField.setLabel("Владелец карты *");
            expiryMonthField.setLabel("Месяц *");
            expiryYearField.setLabel("Год *");
            cvvField.setLabel("CVV *");
        } else {
            cardNumberField.setLabel("Номер карты");
            cardHolderField.setLabel("Владелец карты");
            expiryMonthField.setLabel("Месяц");
            expiryYearField.setLabel("Год");
            cvvField.setLabel("CVV");
        }
    }

    private boolean validateForm() {
        // Проверка обязательных полей доставки
        if (isFieldEmpty(fullNameField) || isFieldEmpty(emailField) ||
                isFieldEmpty(phoneField) || isFieldEmpty(addressField) ||
                isFieldEmpty(cityField) || isFieldEmpty(postalCodeField)) {
            Notification.show("Заполните все обязательные поля доставки (помечены *)");
            return false;
        }

        // Валидация email
        if (!emailField.getValue().contains("@")) {
            Notification.show("Введите корректный email адрес");
            emailField.focus();
            return false;
        }

        // Валидация способа оплаты
        if (cardFieldsRequired) {
            if (isFieldEmpty(cardNumberField) || isFieldEmpty(cardHolderField) ||
                    isFieldEmpty(expiryMonthField) || isFieldEmpty(expiryYearField) ||
                    isFieldEmpty(cvvField)) {
                Notification.show("Заполните все данные банковской карты");
                return false;
            }

            // Простая валидация номера карты
            String cardNumber = cardNumberField.getValue().replace(" ", "");
            if (cardNumber.length() != 16 || !cardNumber.matches("\\d+")) {
                Notification.show("Номер карты должен содержать 16 цифр");
                cardNumberField.focus();
                return false;
            }

            // Валидация месяца
            if (expiryMonthField.getValue() < 1 || expiryMonthField.getValue() > 12) {
                Notification.show("Месяц должен быть от 1 до 12");
                expiryMonthField.focus();
                return false;
            }

            // Валидация CVV
            if (cvvField.getValue() < 100 || cvvField.getValue() > 999) {
                Notification.show("CVV код должен содержать 3 цифры");
                cvvField.focus();
                return false;
            }
        }

        return true;
    }

    private boolean isFieldEmpty(TextField field) {
        return field.getValue() == null || field.getValue().trim().isEmpty();
    }

    private boolean isFieldEmpty(EmailField field) {
        return field.getValue() == null || field.getValue().trim().isEmpty();
    }

    private boolean isFieldEmpty(IntegerField field) {
        return field.getValue() == null;
    }

    private void processOrder() {
        try {
            // Создание заказа
            Order order = new Order();
            order.setUser(currentUser);
            order.setOrderDate(LocalDateTime.now());
            order.setTotalAmount(totalAmount.add(shippingCost));
            order.setStatus(OrderStatus.PENDING);
            order.setShippingAddress(buildShippingAddress());
            order.setPaymentMethod(paymentMethodComboBox.getValue());

            // Создание элементов заказа
            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProduct(cartItem.getProduct());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPrice(cartItem.getProduct().getPrice());
                order.getOrderItems().add(orderItem);
            }

            // Сохранение заказа в базу данных
            dbService.saveOrder(order);

            // Очистка корзины
            dbService.clearCart(currentUser);

            // Показ подтверждения
            showOrderConfirmation(order);

        } catch (Exception e) {
            Notification.show("Ошибка при оформлении заказа: " + e.getMessage());
        }
    }

    private String buildShippingAddress() {
        return String.format("%s, %s, %s, %s, %s",
                fullNameField.getValue(),
                addressField.getValue(),
                cityField.getValue(),
                postalCodeField.getValue(),
                phoneField.getValue());
    }

    private void showOrderConfirmation(Order order) {
        // Диалог подтверждения заказа
        com.vaadin.flow.component.dialog.Dialog confirmationDialog = new com.vaadin.flow.component.dialog.Dialog();
        confirmationDialog.setWidth("500px");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setSpacing(true);
        dialogLayout.setPadding(true);

        H2 thankYouHeader = new H2("Спасибо за ваш заказ!");
        thankYouHeader.getStyle().set("color", "var(--lumo-success-color)");

        Span orderNumber = new Span("Номер вашего заказа: #" + order.getId());
        orderNumber.getStyle().set("font-weight", "bold");

        Span orderDetails = new Span(String.format(
                "Сумма заказа: %s руб.\nСпособ оплаты: %s\nАдрес доставки: %s",
                order.getTotalAmount(),
                order.getPaymentMethod(),
                order.getShippingAddress()
        ));

        Span deliveryInfo = new Span(
                "Мы отправим вам email с подтверждением заказа и информацией об отслеживании доставки."
        );

        HorizontalLayout buttonsLayout = new HorizontalLayout();
        Button continueShoppingButton = new Button("Продолжить покупки", e -> {
            confirmationDialog.close();
            UI.getCurrent().navigate(ProductsView.class);
        });

        Button viewOrdersButton = new Button("Мои заказы", e -> {
            confirmationDialog.close();
            UI.getCurrent().navigate(ProfileView.class);
        });

        buttonsLayout.add(continueShoppingButton, viewOrdersButton);

        dialogLayout.add(thankYouHeader, orderNumber, orderDetails, deliveryInfo, buttonsLayout);
        confirmationDialog.add(dialogLayout);
        confirmationDialog.open();
    }
}
