package ru.clothingshop.views;

import ru.clothingshop.MainApp;
import ru.clothingshop.entities.CartItem;
import ru.clothingshop.entities.User;
import ru.clothingshop.services.DatabaseService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.math.BigDecimal;
import java.util.List;

@Route(value = "cart", layout = MainApp.class)
@PageTitle("Корзина - Магазин одежды")
public class CartView extends VerticalLayout {
    private final DatabaseService dbService;
    private Grid<CartItem> grid;
    private Span totalAmount;

    public CartView() {
        dbService = DatabaseService.getInstance();

        User currentUser = VaadinSession.getCurrent().getAttribute(User.class);
        if (currentUser == null) {
            add(new Span("Пожалуйста, войдите в систему чтобы просмотреть корзину"));
            return;
        }

        setSizeFull();

        H2 header = new H2("Корзина покупок");
        add(header);

        configureGrid();
        updateGrid();

        totalAmount = new Span();
        updateTotalAmount();

        Button checkoutButton = new Button("Оформить заказ", e -> checkout());
        Button clearButton = new Button("Очистить корзину", e -> clearCart());

        add(new HorizontalLayout(totalAmount, checkoutButton, clearButton));
    }

    private void configureGrid() {
        grid = new Grid<>(CartItem.class);
        grid.setSizeFull();
        grid.removeAllColumns();

        grid.addColumn(ci -> ci.getProduct().getName()).setHeader("Товар");
        grid.addColumn(ci -> ci.getProduct().getPrice()).setHeader("Цена");
        grid.addColumn(CartItem::getQuantity).setHeader("Количество");
        grid.addColumn(ci -> ci.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(ci.getQuantity()))).setHeader("Сумма");

        add(grid);
    }

    private void updateGrid() {
        User currentUser = VaadinSession.getCurrent().getAttribute(User.class);
        List<CartItem> cartItems = dbService.getCartItems(currentUser);
        grid.setItems(cartItems);
    }

    private void updateTotalAmount() {
        User currentUser = VaadinSession.getCurrent().getAttribute(User.class);
        List<CartItem> cartItems = dbService.getCartItems(currentUser);

        BigDecimal total = cartItems.stream()
                .map(ci -> ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalAmount.setText("Общая сумма: " + total + " руб.");
    }

    private void checkout() {
        UI.getCurrent().navigate(CheckoutView.class);
    }

    private void clearCart() {
        // Реализация очистки корзины
        updateGrid();
        updateTotalAmount();
    }
}
