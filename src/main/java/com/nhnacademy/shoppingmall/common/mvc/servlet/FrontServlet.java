package com.nhnacademy.shoppingmall.common.mvc.servlet;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.mvc.view.ViewResolver;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.mvc.controller.ControllerFactory;

import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Objects;

/**
 * //todo#7-1 controllerFactory를 초기화 합니다.
 * //todo#7-2 viewResolver를 초기화 합니다.
 * //todo#7-3 Connection pool로 부터 connection 할당 받습니다. connection은 Thread 내에서 공유됩니다.
 * //todo#7-4 connection을 반납합니다.
 * //todo#7-5 예외가 발생하면 해당 예외에 대해서 적절한 처리를 합니다.
 * //todo#7-6 redirect: 로 시작하면  해당 url로 redirect 합니다.
 */
//todo#7-1 controllerFactory를 초기화 합니다.
//todo#7-2 viewResolver를 초기화 합니다.
//todo#7-3 Connection pool로 부터 connection 할당 받습니다. connection은 Thread 내에서 공유됩니다.
//todo#7-6 redirect: 로 시작하면  해당 url로 redirect 합니다.

@Slf4j
@WebServlet(name = "frontServlet", urlPatterns = {"*.do"})
public class FrontServlet extends HttpServlet {

    private transient ControllerFactory controllerFactory;
    private transient ViewResolver viewResolver;

    @Override
    public void init() throws ServletException {
        this.controllerFactory = (ControllerFactory) getServletContext().getAttribute(ControllerFactory.CONTEXT_CONTROLLER_FACTORY_NAME);

        this.viewResolver = new ViewResolver();
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) {
        try {
//            DbConnectionThreadLocal.initialize();

            BaseController baseController = (BaseController) controllerFactory.getController(req);
            String viewName = baseController.execute(req, resp);
            if (Objects.isNull(viewName)) {
                return;
            }

            if (viewResolver.isRedirect(viewName)) {
                String redirectUrl = viewResolver.getRedirectUrl(viewName);
                log.debug("redirectUrl:{}", redirectUrl);
                resp.sendRedirect(redirectUrl);
            } else {
                // 일반 포워드 및 레이아웃 처리
                String layout = viewResolver.getLayOut(viewName);
                log.debug("viewName:{}", viewResolver.getPath(viewName));

                // LAYOUT_CONTENT_HOLDER에 실제 컨텐츠 JSP 경로를 담음
                req.setAttribute(ViewResolver.LAYOUT_CONTENT_HOLDER, viewResolver.getPath(viewName));

                RequestDispatcher rd = req.getRequestDispatcher(layout);
                rd.include(req, resp); // forward를 써 줘도 됨 (리뷰)
            }
        } catch (Exception e) {
            log.error("error:", e);
            log.error("error: {}", e.getMessage());
//            DbConnectionThreadLocal.setSqlError(true); // rollback을 위한 true
//            req.setAttribute("exception", e);
            try {
                req.getRequestDispatcher("/WEB-INF/views/error/error.jsp").forward(req, resp);
            } catch (Exception ex) {
                log.error("error:", ex);
                log.error("error: {}", ex.getMessage());
            }
        } finally {
            DbConnectionThreadLocal.reset();  // 명시적
        }
    }

}