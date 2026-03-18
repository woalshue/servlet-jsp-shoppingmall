package com.nhnacademy.shoppingmall.controller.address;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.excpetion.AddressInvalidException;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.user.domain.SessionConst;
import com.nhnacademy.shoppingmall.user.domain.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping
    public String get(HttpServletRequest req) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        List<Address> addressList = addressService.getUserAddresses(userSession.getUserId());

        req.setAttribute("addressList", addressList);

        return "shop/mypage/address";
    }

    @PostMapping("/delete")
    public String delete(HttpServletRequest req) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String addressIdParam = req.getParameter("addressId");

        if (Objects.isNull(addressIdParam) || addressIdParam.isBlank()) {
            throw new AddressInvalidException("addressIdParam cannot be null OR blank");
        }

        int addressId;
        try {
            addressId = Integer.parseInt(addressIdParam);
        } catch (NumberFormatException e) {
            log.error("Invalid parameter - addressId: {}", addressIdParam);
            throw new AddressInvalidException("addressId is invalid number format");
        }
        addressService.removeAddress(addressId, userSession.getUserId());

        return "redirect:/address";
    }

    @PostMapping("/save")
    public String save(HttpServletRequest req) {

        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

        String addressName = req.getParameter("addressName");

        if(Objects.isNull(addressName) || addressName.isBlank()) {
            throw new AddressInvalidException("addressName cannot be null OR blank");
        }

        Address address = new Address(userSession.getUserId(), addressName);
        int addressId = addressService.registerAddress(address);
        Address registeringAddress = addressService.getAddress(addressId);

        req.setAttribute("registeringAddress", registeringAddress);

        return "redirect:/address";
    }

    @PostMapping("/update")
    public String update(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        UserSession userSession = (UserSession) session.getAttribute(SessionConst.LOGIN_USER);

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

        return "redirect:/address";
    }
}
