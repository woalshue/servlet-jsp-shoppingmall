package com.nhnacademy.shoppingmall.common.listener;

import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.address.repository.impl.AddressRepositoryImpl;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.address.service.impl.AddressServiceImpl;
import com.nhnacademy.shoppingmall.cart.repository.CartItemRepository;
import com.nhnacademy.shoppingmall.cart.repository.CartRepository;
import com.nhnacademy.shoppingmall.cart.repository.impl.CartItemRepositoryImpl;
import com.nhnacademy.shoppingmall.cart.repository.impl.CartRepositoryImpl;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.cart.service.impl.CartServiceImpl;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderItemRepositoryImpl;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderRepositoryImpl;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.order.service.impl.OrderServiceImpl;
import com.nhnacademy.shoppingmall.point.repository.PointPolicyRepository;
import com.nhnacademy.shoppingmall.point.repository.PointRepository;
import com.nhnacademy.shoppingmall.point.repository.impl.PointPolicyRepositoryImpl;
import com.nhnacademy.shoppingmall.point.repository.impl.PointRepositoryImpl;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.point.service.impl.PointServiceImpl;
import com.nhnacademy.shoppingmall.product.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductCategoryRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductImageRepository;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductCategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductImageRepositoryImpl;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * //todo#12 application 시작시 테스트 계정인 admin,user 등록합니다. 만약 존재하면 등록하지 않습니다.
 *
 */

@Slf4j
@WebListener
public class ApplicationListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        UserRepository userRepository = new UserRepositoryImpl();
        CategoryRepository categoryRepository = new CategoryRepositoryImpl();
        ProductRepository productRepository = new ProductRepositoryImpl();
        ProductImageRepository productImageRepository = new ProductImageRepositoryImpl();
        ProductCategoryRepository productCategoryRepository = new ProductCategoryRepositoryImpl();
        OrderRepository orderRepository = new OrderRepositoryImpl();
        OrderItemRepository orderItemRepository = new OrderItemRepositoryImpl();
        CartRepository cartRepository = new CartRepositoryImpl();
        CartItemRepository cartItemRepository = new CartItemRepositoryImpl();
        PointRepository pointRepository = new PointRepositoryImpl();
        PointPolicyRepository pointPolicyRepository = new PointPolicyRepositoryImpl();
        AddressRepository addressRepository = new AddressRepositoryImpl();

        UserService userService = new UserServiceImpl(userRepository);
        ProductService productService = new ProductServiceImpl(categoryRepository, productCategoryRepository, productImageRepository, productRepository);
        PointService pointService = new PointServiceImpl(pointRepository, userRepository, pointPolicyRepository);
        CartService cartService = new CartServiceImpl(cartRepository, cartItemRepository);
        OrderService orderService = new OrderServiceImpl(orderRepository, orderItemRepository, userService, productService, pointService);
        AddressService addressService = new AddressServiceImpl(addressRepository);

        context.setAttribute(ApplicationConst.USER_SERVICE, userService);
        context.setAttribute(ApplicationConst.PRODUCT_SERVICE, productService);
        context.setAttribute(ApplicationConst.POINT_SERVICE, pointService);
        context.setAttribute(ApplicationConst.CART_SERVICE, cartService);
        context.setAttribute(ApplicationConst.ORDER_SERVICE, orderService);
        context.setAttribute(ApplicationConst.ADDRESS_SERVICE, addressService);

        DbConnectionThreadLocal.initialize();

        try {
            Double rate = pointPolicyRepository.findRecent();

            if (Objects.isNull(rate)) {
                pointPolicyRepository.save(10.0);
                log.debug("default point policy: 10%");
            }

            try {
                userService.getUser("admin");
            } catch (UserNotFoundException e) {
                userService.saveUser(new User(
                        "admin",
                        "관리자",
                        "12345",
                        "20010101",
                        User.Auth.ROLE_ADMIN,
                        1000000,
                        LocalDateTime.now(),
                        null,
                        false
                ));
                log.debug("admin 계정 등록");
            }

            try {
                userService.getUser("user");
            } catch (UserNotFoundException e) {
                userService.saveUser(new User(
                        "user",
                        "사용자",
                        "12345",
                        "20010101",
                        User.Auth.ROLE_USER,
                        1000000,
                        LocalDateTime.now(),
                        null,
                        false
                ));
                log.debug("user 계정 등록");
            }

        } catch (Exception e) {
            DbConnectionThreadLocal.setSqlError(true);
            log.error("ApplicationListener error: ", e);
        } finally {
            DbConnectionThreadLocal.reset();
        }
    }
}

