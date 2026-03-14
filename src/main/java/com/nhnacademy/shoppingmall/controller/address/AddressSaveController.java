package com.nhnacademy.shoppingmall.controller.address;

import com.nhnacademy.shoppingmall.address.domain.Address;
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
@RequestMapping(method = RequestMapping.Method.POST, value = "/mypage/address/save.do")
@Transactional
public class AddressSaveController implements BaseController {


    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String addressName = req.getParameter("addressName");
        if(Objects.isNull(addressName) || addressName.isBlank()) {
            throw new AddressInvalidException("addressName cannot be null OR blank");
        }

        AddressService addressService = (AddressService) req.getServletContext().getAttribute(ApplicationConst.ADDRESS_SERVICE);
        Address address = new Address(userSession.getUserId(), addressName);
        int addressId = addressService.registerAddress(address);
        Address registeringAddress = addressService.getAddress(addressId);

        req.setAttribute("registeringAddress", registeringAddress);

        return "redirect:/mypage/address.do";
    }
}
