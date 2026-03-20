package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.point.exception.PointInvalidException;
import com.nhnacademy.shoppingmall.point.exception.PointPolicyException;
import com.nhnacademy.shoppingmall.point.service.PointService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Objects;

@Slf4j
@RequestMapping("/admin/point")
@Controller
public class AdminPointPolicyController {

    @Autowired
    private PointService pointService;

    @PostMapping("/policy")
    public String post(HttpServletRequest req) {

        String rateParam = req.getParameter("rate");
        if (Objects.isNull(rateParam) || rateParam.isBlank()) {
            throw new PointPolicyException("rateParam cannot be null OR blank");
        }

        double rate;
        try {
            rate = Double.parseDouble(rateParam);
        } catch (NumberFormatException e) {
            log.error("error while formating rate");
            throw new PointPolicyException("Invalid number format");
        }

        if (rate < 0 || rate > 100) {
            throw new PointInvalidException("rate must be between 0 and 100");
        }

        pointService.updatePolicy(rate);

        return "redirect:/admin/index";
    }
}