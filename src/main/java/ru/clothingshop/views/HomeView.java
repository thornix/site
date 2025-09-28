package ru.clothingshop.views;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import ru.clothingshop.MainApp;


@Route(value = "", layout = MainApp.class)
@PageTitle("Главная - Магазин одежды")
public class HomeView extends VerticalLayout {

    public HomeView() {
        setSpacing(false);

        Image img = new Image("images/header.jpg", "Магазин одежды");
        img.setWidth("100%");
        img.setHeight("300px");
        add(img);

        H2 header = new H2("Добро пожаловать в наш магазин одежды!");
        header.getStyle().set("text-align", "center");

        Paragraph description = new Paragraph(
                "Мы предлагаем широкий ассортимент качественной одежды по доступным ценам. " +
                        "Футболки, джинсы, платья, куртки и многое другое!"
        );
        description.getStyle().set("text-align", "center");

        add(header, description);
        setSizeFull();
        setJustifyContentMode(JustifyContentMode.CENTER);
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);
        getStyle().set("text-align", "center");
    }
}
