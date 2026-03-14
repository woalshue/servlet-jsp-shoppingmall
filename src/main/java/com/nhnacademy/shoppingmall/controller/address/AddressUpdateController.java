package com.nhnacademy.shoppingmall.controller.address;

import com.nhnacademy.shoppingmall.address.excpetion.AddressInvalidException;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/mypage/address/update.do")
@Transactional
public class AddressUpdateController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        AddressService addressService = (AddressService) req.getServletContext().getAttribute(ApplicationConst.ADDRESS_SERVICE);

        String addressIdParam = req.getParameter("addressId");
        String addressNameParam = req.getParameter("addressName");

        if (Objects.isNull(addressIdParam) || addressIdParam.isBlank()) {
            throw new AddressInvalidException("addressIdParam cannot be null OR blank");
        }

        if (Objects.isNull(addressNameParam) || addressNameParam.isBlank()) {
            throw new AddressInvalidException("addressNameParam cannot be null or blank");
        }

        int addressId;
        try {
            addressId = Integer.parseInt(addressIdParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter - addressId: {}", addressIdParam);
            throw new AddressInvalidException("addressId is invalid number format");
        }

        addressService.modifyAddress(addressId, userSession.getUserId(), addressNameParam);

        return "redirect:/mypage/address.do";
    }
}
