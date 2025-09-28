package ru.clothingshop.services;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import ru.clothingshop.entities.CartItem;
import ru.clothingshop.entities.Product;
import ru.clothingshop.entities.User;
import ru.clothingshop.views.Order;
import ru.clothingshop.entities.OrderItem;
import ru.clothingshop.entities.Category;
import ru.clothingshop.repo.UserCrudRepository;

import java.util.List;

@Service
public class DatabaseService {
    private static DatabaseService instance;
    private SessionFactory sessionFactory;
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private UserCrudRepository userCrudRepository;

    private DatabaseService() {
        try {
            sessionFactory = new Configuration()
                    .configure()
                    .addAnnotatedClass(User.class)
                    .addAnnotatedClass(Product.class)
                    .addAnnotatedClass(Category.class)
                    .addAnnotatedClass(CartItem.class)
                    .addAnnotatedClass(Order.class)
                    .addAnnotatedClass(OrderItem.class)
                    .buildSessionFactory();

            passwordEncoder = new BCryptPasswordEncoder();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    // Методы для работы с пользователями
    public User registerUser(String username, String email, String password) {
        Session session = sessionFactory.openSession();
        try {
            session.beginTransaction();

            if (getUserByUsername(username) != null) {
                throw new RuntimeException("Username already exists");
            }

            if (userCrudRepository.getUserByEmail(email) != null) {
                throw new RuntimeException("Email already exists");
            }

            User user = new User(username, email, passwordEncoder.encode(password));
            session.save(user);
            session.getTransaction().commit();
            return user;
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public User authenticateUser(String username, String password) {
        User user = getUserByUsername(username);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public User getUserByUsername(String username) {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("FROM User WHERE username = :username", User.class)
                    .setParameter("username", username)
                    .uniqueResult();
        } finally {
            session.close();
        }
    }

    // Методы для работы с товарами
    public List<Product> getAllProducts() {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("FROM Product", Product.class).list();
        } finally {
            session.close();
        }
    }

    // Методы для работы с корзиной
    public void addToCart(User user, Product product, int quantity) {
        Session session = sessionFactory.openSession();
        try {
            session.beginTransaction();

            CartItem cartItem = session.createQuery(
                            "FROM CartItem WHERE user = :user AND product = :product", CartItem.class)
                    .setParameter("user", user)
                    .setParameter("product", product)
                    .uniqueResult();

            if (cartItem != null) {
                cartItem.setQuantity(cartItem.getQuantity() + quantity);
            } else {
                cartItem = new CartItem();
                cartItem.setUser(user);
                cartItem.setProduct(product);
                cartItem.setQuantity(quantity);
                session.save(cartItem);
            }

            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public List<CartItem> getCartItems(User user) {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery(
                            "FROM CartItem WHERE user = :user", CartItem.class)
                    .setParameter("user", user)
                    .list();
        } finally {
            session.close();
        }
    }

    // В класс DatabaseService добавляем методы:

    public void updateUser(User user) {
        Session session = sessionFactory.openSession();
        try {
            session.beginTransaction();
            session.update(user);
            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public boolean changePassword(User user, String currentPassword, String newPassword) {
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false;
        }

        Session session = sessionFactory.openSession();
        try {
            session.beginTransaction();
            user.setPassword(passwordEncoder.encode(newPassword));
            session.update(user);
            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public void deleteUser(User user) {
        Session session = sessionFactory.openSession();
        try {
            session.beginTransaction();

            // Сначала удаляем связанные записи (корзина, заказы)
            session.createQuery("DELETE FROM CartItem WHERE user = :user")
                    .setParameter("user", user)
                    .executeUpdate();

            // Затем удаляем пользователя
            session.delete(user);
            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public User getUserByEmail(String email) {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("FROM User WHERE email = :email", User.class)
                    .setParameter("email", email)
                    .uniqueResult();
        } finally {
            session.close();
        }
    }

    public void saveOrder(Order order) {
        Session session = sessionFactory.openSession();
        try {
            session.beginTransaction();
            session.save(order);
            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public void clearCart(User user) {
        Session session = sessionFactory.openSession();
        try {
            session.beginTransaction();
            session.createQuery("DELETE FROM CartItem WHERE user = :user")
                    .setParameter("user", user)
                    .executeUpdate();
            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public List<Order> getUserOrders(User user) {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("FROM Order WHERE user = :user ORDER BY orderDate DESC", Order.class)
                    .setParameter("user", user)
                    .list();
        } finally {
            session.close();
        }
    }


}
