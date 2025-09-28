package ru.clothingshop.views;

import com.vaadin.flow.component.html.H2;
import ru.clothingshop.MainApp;
import ru.clothingshop.entities.Product;
import ru.clothingshop.entities.User;
import ru.clothingshop.services.DatabaseService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.util.List;

@Route(value = "products", layout = MainApp.class)
@PageTitle("Товары - Магазин одежды")
public class ProductsView extends VerticalLayout {
    private final DatabaseService dbService;
    private Grid<Product> grid;

    public ProductsView() {
        dbService = DatabaseService.getInstance();
        setSizeFull();

        H2 header = new H2("Каталог товаров");
        add(header);

        configureGrid();
        updateGrid();
    }

    private void configureGrid() {
        grid = new Grid<>(Product.class);
        grid.setSizeFull();
        grid.removeAllColumns();

        grid.addColumn(new ComponentRenderer<>(product -> {
            Image image = new Image();
            image.setSrc(product.getImageUrl() != null ? product.getImageUrl() : "/images/no-image.jpg");
            image.setWidth("50px");
            image.setHeight("50px");
            return image;
        })).setHeader("Изображение");

        grid.addColumn(Product::getName).setHeader("Название");
        grid.addColumn(Product::getDescription).setHeader("Описание");
        grid.addColumn(Product::getPrice).setHeader("Цена");
        grid.addColumn(Product::getSize).setHeader("Размер");
        grid.addColumn(Product::getColor).setHeader("Цвет");
        grid.addColumn(Product::getStockQuantity).setHeader("В наличии");

        grid.addColumn(new ComponentRenderer<>(product -> {
            User currentUser = VaadinSession.getCurrent().getAttribute(User.class);
            if (currentUser == null) {
                return new Button("Войдите чтобы добавить", e ->
                        UI.getCurrent().navigate(LoginView.class));
            }

            HorizontalLayout layout = new HorizontalLayout();
            NumberField quantityField = new NumberField();
            quantityField.setValue(1.0);
            quantityField.setMin(1);
            quantityField.setMax(product.getStockQuantity());
            quantityField.setWidth("80px");

            Button addButton = new Button("В корзину", e -> {
                dbService.addToCart(currentUser, product, quantityField.getValue().intValue());
                UI.getCurrent().getPage().executeJs("showNotification('Товар добавлен в корзину')");
            });

            layout.add(quantityField, addButton);
            return layout;
        })).setHeader("Действия");

        add(grid);
    }

    private void updateGrid() {
        List<Product> products = dbService.getAllProducts();
        grid.setItems(products);
    }
}
